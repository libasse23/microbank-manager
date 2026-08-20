package com.microbank.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Bonus 4 - Gestion des agences.
 * Une agence regroupe plusieurs comptes.
 */
@Entity
@Table(name = "agences")
public class Agence implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(length = 255)
    private String adresse;

    @Column(length = 30)
    private String telephone;

    @OneToMany(mappedBy = "agence")
    private List<Account> comptes = new ArrayList<>();

    public Agence() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public List<Account> getComptes() { return comptes; }
    public void setComptes(List<Account> comptes) { this.comptes = comptes; }
}
