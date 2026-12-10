package com.example.marketing.adapter.in.web;

import com.example.marketing.adapter.out.messaging.RabattEventPublisher;
import com.example.marketing.application.service.MarketingService;
import com.example.marketing.domain.model.Produkt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/marketing")
public class MarketingController {

    private final MarketingService marketingService;
    private final RabattEventPublisher rabattEventPublisher;

    // NUR DIESER KONSTRUKTOR DARF EXISTIEREN
    public MarketingController(MarketingService marketingService, RabattEventPublisher rabattEventPublisher) {
        this.marketingService = marketingService;
        this.rabattEventPublisher = rabattEventPublisher;
    }

    @GetMapping("/produkte")
    public List<Produkt> getProdukteMitRabatt() {
        return marketingService.getProduktMitRabatt();
    }

    @GetMapping("/test-event")
    public String testEvent() {
        rabattEventPublisher.sendeNeueAktion("Sommer-Sale");
        return "Event gesendet!";
    }
}