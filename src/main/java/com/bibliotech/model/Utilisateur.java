package com.bibliotech.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "utilisateur")
public class Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String login;

    @Column(name = "password", nullable = false, length = 255)
    private String passwordHash;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etudiant_id", unique = true)
    private Etudiant etudiant;

    @Column(nullable = false)
    private boolean actif = true;

    @ElementCollection
    @CollectionTable(name = "utilisateur_role", joinColumns = @JoinColumn(name = "utilisateur_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private Set<Role> roles = new HashSet<>();

    protected Utilisateur() {}

    public Utilisateur(String login, String passwordHash, Etudiant etudiant, Set<Role> roles) {
        this.login = login;
        this.passwordHash = passwordHash;
        this.etudiant = etudiant;
        this.roles.addAll(roles);
    }

    public Long getId() { return id; }
    public String getLogin() { return login; }
    public String getPasswordHash() { return passwordHash; }
    public Etudiant getEtudiant() { return etudiant; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
    public Set<Role> getRoles() { return Set.copyOf(roles); }
}

