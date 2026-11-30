package com.bibliotech.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "livre")
public class Livre {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    @Column(nullable = false)
    private long version;

    @NotBlank @Size(max = 255)
    @Column(nullable = false)
    private String titre;

    @NotBlank @Size(max = 255)
    @Column(nullable = false)
    private String auteur;

    @Min(1500) @Max(2100)
    @Column(name = "annee_publication", nullable = false)
    private int anneePublication;

    @Min(0)
    @Column(name = "exemplaires_total", nullable = false)
    private int exemplairesTotal;

    @Min(0)
    @Column(name = "exemplaires_disponibles", nullable = false)
    private int exemplairesDisponibles;

    @OneToMany(mappedBy = "livre", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Emprunt> emprunts = new ArrayList<>();

    protected Livre() {
    }

    public Livre(String titre, String auteur, int anneePublication, int total) {
        this.titre = titre;
        this.auteur = auteur;
        this.anneePublication = anneePublication;
        this.exemplairesTotal = total;
        this.exemplairesDisponibles = total;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getAuteur() { return auteur; }
    public void setAuteur(String auteur) { this.auteur = auteur; }
    public int getAnneePublication() { return anneePublication; }
    public void setAnneePublication(int anneePublication) { this.anneePublication = anneePublication; }
    public int getExemplairesTotal() { return exemplairesTotal; }
    public void setExemplairesTotal(int exemplairesTotal) { this.exemplairesTotal = exemplairesTotal; }
    public int getExemplairesDisponibles() { return exemplairesDisponibles; }
    public void setExemplairesDisponibles(int exemplairesDisponibles) {
        this.exemplairesDisponibles = exemplairesDisponibles;
    }

    public List<Emprunt> getEmprunts() { return emprunts; }

    public static final class Builder {
        private String titre;
        private String auteur;
        private int anneePublication;
        private int exemplairesTotal;

        public Builder titre(String valeur) {
            titre = valeur;
            return this;
        }

        public Builder auteur(String valeur) {
            auteur = valeur;
            return this;
        }

        public Builder anneePublication(int valeur) {
            anneePublication = valeur;
            return this;
        }

        public Builder exemplairesTotal(int valeur) {
            exemplairesTotal = valeur;
            return this;
        }

        public Livre build() {
            return new Livre(titre, auteur, anneePublication, exemplairesTotal);
        }
    }
}
