package com.example.marketing.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Produkt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private double preis;

    // Leerer Konstruktor für JPA (Pflicht!)
    public Produkt() {}

    public Produkt(Long id, String name, double preis) {
        this.id = id;
        this.name = name;
        this.preis = preis;
    }

    // Getter und Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPreis() { return preis; }
    public void setPreis(double preis) { this.preis = preis; }
}