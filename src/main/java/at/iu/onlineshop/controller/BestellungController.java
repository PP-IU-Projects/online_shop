package at.iu.onlineshop.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;

import at.iu.onlineshop.service.BestellungService;
import java.util.List;
import at.iu.onlineshop.dto.BestellungAntwortDTO;

@RestController
@RequestMapping("/api/bestellungen")
public class BestellungController {

    private final BestellungService bestellungService;

    public BestellungController(BestellungService bestellungService) {
        this.bestellungService = bestellungService;
    }

    // Bestellung aus dem eigenen Warenkorb erstellen
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Long bestellungErstellen(Authentication authentication) {

        // E-Mail-Adresse aus dem JWT auslesen
        String email = authentication.getName();

        // Bestellung erstellen
        return bestellungService.bestellungErstellen(email);
    }

 // Eigene Bestellungen des angemeldeten Benutzers abrufen
    @GetMapping
    public List<BestellungAntwortDTO> bestellungenAbrufen(
            Authentication authentication) {

        // E-Mail-Adresse aus dem JWT auslesen
        String email = authentication.getName();

        // Bestellungen des Benutzers abrufen
        return bestellungService.bestellungenAbrufen(email);
    }
    
}
