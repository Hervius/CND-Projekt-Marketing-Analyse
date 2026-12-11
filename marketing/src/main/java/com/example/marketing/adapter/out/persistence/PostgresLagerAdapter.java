package com.example.marketing.adapter.out.persistence;

import com.example.marketing.application.port.out.LagerDatenPort;
import com.example.marketing.domain.model.Produkt;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class PostgresLagerAdapter implements LagerDatenPort {

    private final ProduktRepository produktRepository;

    // Spring injiziert das Repository automatisch
    public PostgresLagerAdapter(ProduktRepository produktRepository) {
        this.produktRepository = produktRepository;
    }

    @Override
    public List<Produkt> holeAlleProdukte() {
        // Wenn die Datenbank noch leer ist (z.B. beim allerersten Start),
        // legen wir zwei Testprodukte an, damit die Tabelle nicht leer ist.
        if (produktRepository.count() == 0) {
            produktRepository.save(new Produkt(null, "Testprodukt A", 10.0));
            produktRepository.save(new Produkt(null, "Testprodukt B", 20.0));
        }

        // Lese alle Produkte aus der PostgreSQL-Datenbank
        return produktRepository.findAll();
    }
}