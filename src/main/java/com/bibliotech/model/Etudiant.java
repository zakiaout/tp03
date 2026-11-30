package com.bibliotech.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "etudiant")
public class Etudiant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank @Pattern(regexp = "[A-Z]{2}\\d{6}")
    @Column(name = "numero_etudiant", unique = true, nullable = false, length = 8)
    private String numeroEtudiant;

    @NotBlank @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String nom;

    @NotBlank @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String prenom;

    @Email @NotBlank @Size(max = 180)
    @Column(unique = true, nullable = false, length = 180)
    private String email;

    @OneToMany(mappedBy = "etudiant", fetch = FetchType.LAZY)
    private List<Emprunt> emprunts = new ArrayList<>();

    protected Etudiant() {
    }

    public Etudiant(String numeroEtudiant, String nom, String prenom, String email) {
        this.numeroEtudiant = numeroEtudiant;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumeroEtudiant() { return numeroEtudiant; }
    public void setNumeroEtudiant(String numeroEtudiant) { this.numeroEtudiant = numeroEtudiant; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public List<Emprunt> getEmprunts() { return emprunts; }
}
