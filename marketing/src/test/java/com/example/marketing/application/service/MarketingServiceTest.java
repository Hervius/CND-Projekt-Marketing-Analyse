package com.example.marketing.application.service;

import com.example.marketing.application.port.out.LagerDatenPort;
import com.example.marketing.domain.model.Produkt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class) // Verhindert, dass Spring Boot startet!
public class MarketingServiceTest {

    @Mock
    private LagerDatenPort lagerDatenPort; // Das ist der Mock (Attrappe)

    @InjectMocks
    private MarketingService marketingService; // Der Service, der getestet wird

    @Test
    void testGetProduktMitRabatt() {
        // GIVEN: Wir sagen dem Mock, was er zurückgeben soll
        Produkt p1 = new Produkt(1L, "Test A", 10.0);
        Produkt p2 = new Produkt(2L, "Test B", 20.0);

        // Der Mock gibt diese Liste zurück, egal ob DB oder nicht
        when(lagerDatenPort.holeAlleProdukte()).thenReturn(Arrays.asList(p1, p2));

        // WHEN: Wir rufen die echte Methode im Service auf
        List<Produkt> ergebnis = marketingService.getProduktMitRabatt();

        // THEN: Wir prüfen, ob die Preise korrekt berechnet wurden
        assertEquals(9.0, ergebnis.get(0).getPreis(), 0.001);
        assertEquals(18.0, ergebnis.get(1).getPreis(), 0.001);
    }
}