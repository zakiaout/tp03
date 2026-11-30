package com.bibliotech.integration;

import com.bibliotech.api.JerseyConfig;
import com.bibliotech.model.*;
import com.bibliotech.persistence.JpaUtil;
import com.bibliotech.persistence.Tx;
import com.bibliotech.security.PasswordHasher;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.net.URI;
import java.util.Map;
import java.util.Set;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.grizzly.threadpool.ThreadPoolConfig;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

class BiblioTechApiIT {
    private static HttpServer serveur;
    private static RequestSpecification http;
    private static long aliceId, bobId, disponible, indisponible;

    @BeforeAll
    static void demarrer() throws Exception {
        JpaUtil.initialiser("bibliotechTestPU", Map.of());
        Tx.inTransaction(em -> {
            var alice = new Etudiant("ET123456", "Dupont", "Alice", "alice@example.test");
            var bob = new Etudiant("ET654321", "Martin", "Bob", "bob@example.test");
            var livre = new Livre("Java pratique", "Auteur Test", 2020, 3);
            var epuis = new Livre("Épuisé", "Auteur Test", 2020, 0);
            em.persist(livre);
            em.persist(epuis);
            em.persist(new Livre("Autre livre", "Autre auteur", 2020, 2));
            em.persist(alice);
            em.persist(bob);
            String hash = PasswordHasher.hash("local-secret");
            em.persist(new Utilisateur("alice", hash, alice, Set.of(Role.USER)));
            em.persist(new Utilisateur("admin", hash, null, Set.of(Role.ADMIN)));
            aliceId = alice.getId();
            bobId = bob.getId();
            disponible = livre.getId();
            indisponible = epuis.getId();
            return null;
        });
        var config = new JerseyConfig().register(PanneTestResource.class);
        serveur = GrizzlyHttpServerFactory.createHttpServer(URI.create("http://127.0.0.1:0/"), config, false);
        var transport = serveur.getListeners().iterator().next().getTransport();
        transport.setSelectorRunnersCount(2);
        transport.setWorkerThreadPoolConfig(ThreadPoolConfig.defaultConfig().setCorePoolSize(2).setMaxPoolSize(8));
        serveur.start();
        int port = serveur.getListeners().iterator().next().getPort();
        http = new RequestSpecBuilder().setBaseUri("http://127.0.0.1").setPort(port).setBasePath("/api").build();
    }

    @AfterAll
    static void terminer() {
        if (serveur != null) {
            serveur.shutdownNow();
        }
        JpaUtil.close();
    }

    @Test
    void authentificationEtDiagnostic() {
        given().spec(http).get("/livres").then().statusCode(401).contentType(ContentType.JSON)
                .header("WWW-Authenticate", startsWith("Bearer"));
        given().spec(http).header("Authorization", "Bearer jeton-invalide").get("/livres").then().statusCode(401);
        given().spec(http).get("/login-test").then().statusCode(401);
        given().spec(http).contentType(ContentType.JSON)
                .body("""
                        {"login":"alice","password":"incorrect"}
                        """).post("/login").then().statusCode(401);
        var token = login("alice");
        auth(token).get("/helloWorld").then().statusCode(200).body("message", is("Hello REST World !"));
        auth(token).queryParam("q", "java").get("/params/query").then().statusCode(200).body("limit", is(10));
        auth(token).get("/params/path/42").then().statusCode(200).body("id", is(42));
    }

    @Test
    void adminCreeModifieConsulteEtSupprimeLivre() {
        String admin = login("admin");
        var response = auth(admin).body(livre("Effective Java", 5)).post("/livres").then()
                .statusCode(201).header("Location", containsString("/api/livres/")).extract().response();
        long id = response.jsonPath().getLong("id");
        String chemin = "/livres/" + id;
        auth(admin).get(chemin).then().statusCode(200).body("titre", is("Effective Java"))
                .body("version", nullValue()).body("emprunts", nullValue());
        auth(admin).body(livre("Java — édition révisée", 4)).put(chemin).then().statusCode(200)
                .body("exemplairesTotal", is(4));
        auth(admin).body("""
                {"exemplairesTotal":2}
                """).patch(chemin).then().statusCode(200).body("titre", is("Java — édition révisée"))
                .body("exemplairesDisponibles", is(2));
        auth(admin).delete(chemin).then().statusCode(204);
        auth(admin).get(chemin).then().statusCode(404).body("status", is(404));
    }

    @Test
    void interdictionsEtValidation() {
        String alice = login("alice");
        auth(alice).body(livre("Livre refusé", 1)).post("/livres").then().statusCode(403).body("status", is(403));
        auth(alice).body(emprunt(disponible, bobId)).post("/emprunts").then().statusCode(403);
        auth(alice).body(emprunt(indisponible, aliceId)).post("/emprunts").then().statusCode(409);
        auth(alice).body(emprunt(Long.MAX_VALUE, aliceId)).post("/emprunts").then().statusCode(404);
        auth(alice).queryParam("size", 0).get("/livres").then().statusCode(400);
        String admin = login("admin");
        auth(admin).body(livre("", -1)).post("/livres").then().statusCode(400)
                .body("violations.field", hasItems("titre", "exemplairesTotal"));
        auth(admin).body("{").post("/livres").then().statusCode(400).contentType(ContentType.JSON);
        auth(admin).body("{\"titre\":\"Incomplet\"}").put("/livres/" + disponible).then().statusCode(400);
    }

    @Test
    void empruntPourSoiEtDoubleRetour() {
        String alice = login("alice");
        String location = auth(alice).body(emprunt(disponible, aliceId)).post("/emprunts").then()
                .statusCode(201).extract().header("Location");
        auth(alice).get(location).then().statusCode(200)
                .body("etudiantNumero", is("ET123456")).body("statut", is("EN_COURS"))
                .body("dateRetourPrevue", matchesPattern("\\d{4}-\\d{2}-\\d{2}"));
        auth(login("admin")).body("{\"exemplairesTotal\":0}").patch("/livres/" + disponible)
                .then().statusCode(422).body("status", is(422));
        auth(alice).post(location + "/retour").then().statusCode(200).body("statut", is("RENDU"));
        auth(alice).post(location + "/retour").then().statusCode(409);
    }

    @Test
    void controleProprietaireEtProfil() {
        String admin = login("admin");
        String alice = login("alice");
        var location = auth(admin).body(emprunt(disponible, bobId)).post("/emprunts").then()
                .statusCode(201).extract().header("Location");
        auth(alice).get(location).then().statusCode(403);
        auth(alice).post(location + "/retour").then().statusCode(403);
        auth(admin).get(location).then().statusCode(200).body("etudiantNumero", is("ET654321"));
        auth(admin).post(location + "/retour").then().statusCode(200);
        auth(alice).get("/etudiants/" + aliceId).then().statusCode(200).body("numeroEtudiant", is("ET123456"));
        auth(alice).get("/etudiants/" + bobId).then().statusCode(403);
        auth(admin).body("""
                {"numeroEtudiant":"ET111111","nom":"Démo","prenom":"Compte","email":"demo@example.test"}
                """).post("/etudiants").then().statusCode(201).header("Location", containsString("/api/etudiants/"));
    }

    @Test
    void erreurInterneNormaliseeEtOpenApi() {
        String alice = login("alice");
        auth(alice).get("/_panne-test").then().statusCode(500).contentType(ContentType.JSON)
                .body("status", is(500)).body(not(containsString("NullPointerException")));
        auth(alice).get("/openapi.json").then().statusCode(200)
                .body("openapi", startsWith("3.")).body("paths", hasKey("/api/livres"));
    }

    @Path("/_panne-test")
    @Produces(MediaType.APPLICATION_JSON)
    public static class PanneTestResource {
        @GET
        public String panne() {
            throw new NullPointerException("Panne synthétique de vérification.");
        }
    }

    private static String login(String utilisateur) {
        return given().spec(http).contentType(ContentType.JSON)
                .body("""
                        {"login":"%s","password":"local-secret"}
                        """.formatted(utilisateur)).post("/login").then().statusCode(200)
                .extract().path("token");
    }

    private static RequestSpecification auth(String token) {
        return given().spec(http).contentType(ContentType.JSON).header("Authorization", "Bearer " + token);
    }

    private static String livre(String titre, int total) {
        return """
                {"titre":"%s","auteur":"Auteur Test","anneePublication":2020,"exemplairesTotal":%d}
                """.formatted(titre, total);
    }

    private static String emprunt(long livreId, long etudiantId) {
        return """
                {"livreId":%d,"etudiantId":%d,"dureeJours":14}
                """.formatted(livreId, etudiantId);
    }
}

