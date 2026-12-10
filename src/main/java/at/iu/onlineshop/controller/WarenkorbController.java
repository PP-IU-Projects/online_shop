package at.iu.onlineshop.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import at.iu.onlineshop.service.WarenkorbService;
import at.iu.onlineshop.dto.WarenkorbpositionHinzufuegenDTO;
import at.iu.onlineshop.entity.Warenkorbposition;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import at.iu.onlineshop.dto.WarenkorbAntwortDTO;

/*
 * @PostMapping("/positionen") definiert den Endpunkt.
   @RequestBody übernimmt die JSON-Daten und wandelt sie in dein DTO um.
    authentication.getName() ermittelt den angemeldeten Benutzer.
    Der Service übernimmt die eigentliche Warenkorb-Logik.
 * 
 */

@RestController
@RequestMapping("/api/warenkorb")
public class WarenkorbController {

    private final WarenkorbService warenkorbService;

    public WarenkorbController(WarenkorbService warenkorbService) {
        this.warenkorbService = warenkorbService;
    }

 // Eigenen Warenkorb des angemeldeten Benutzers abrufen
    @GetMapping
    public WarenkorbAntwortDTO warenkorbAbrufen(
            Authentication authentication) {

        // E-Mail-Adresse aus dem JWT auslesen
        String email = authentication.getName();

        // Warenkorb mit Produkten und Preisen abrufen
        return warenkorbService.warenkorbAbrufen(email);
    }
    
 // Produkt zum eigenen Warenkorb hinzufügen
    @PostMapping("/positionen")
    @ResponseStatus(HttpStatus.CREATED)
    public Warenkorbposition produktHinzufuegen(
            @RequestBody WarenkorbpositionHinzufuegenDTO daten,
            Authentication authentication) {

        // E-Mail-Adresse aus dem JWT auslesen
        String email = authentication.getName();

        // Produkt zum Warenkorb hinzufügen
        return warenkorbService.produktHinzufuegen(
                email,
                daten.getProduktId(),
                daten.getMenge()
        );
    }
    
 // Produkt aus dem eigenen Warenkorb entfernen
    @DeleteMapping("/positionen/{produktId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void produktEntfernen(
            @PathVariable Long produktId,
            Authentication authentication) {

        // E-Mail-Adresse aus dem JWT auslesen
        String email = authentication.getName();

        // Produkt aus dem eigenen Warenkorb entfernen
        warenkorbService.produktEntfernen(email, produktId);
    }
    
 // Menge eines Produkts im eigenen Warenkorb ändern
    @PutMapping("/positionen/{produktId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void mengeAendern(
            @PathVariable Long produktId,
            @RequestBody WarenkorbpositionHinzufuegenDTO daten,
            Authentication authentication) {

        // E-Mail-Adresse aus dem JWT auslesen
        String email = authentication.getName();

        // Menge im Warenkorb aktualisieren
        warenkorbService.mengeAendern(
                email, produktId, daten.getMenge());
    }
}
