package com.example.marketing.adapter.out.persistence;

import com.example.marketing.domain.model.Produkt;
import org.springframework.data.jpa.repository.JpaRepository;

// Das Interface erbt von JpaRepository. Dadurch bekommt es automatisch
// Methoden wie findAll(), save(), delete(), etc. für die Entität "Produkt".
public interface ProduktRepository extends JpaRepository<Produkt, Long> {
}