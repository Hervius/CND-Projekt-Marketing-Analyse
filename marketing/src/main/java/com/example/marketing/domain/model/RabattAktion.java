package com.example.marketing.domain.model;

// Zukünftiges Business-Objekt
public class RabattAktion {

    private Long id;
    private String name;
    private double rabattProzent;

    public RabattAktion(Long id, String name, double rabattProzent) {
        this.id = id;
        this.name = name;
        this.rabattProzent = rabattProzent;
    }

}
