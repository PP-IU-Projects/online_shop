package at.iu.onlineshop.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import at.iu.onlineshop.dto.AdminBestellungAntwortDTO;
import at.iu.onlineshop.service.BestellungService;

// Controller für die administrative Bestellverwaltung.
// Ermöglicht Administratoren den Zugriff auf alle Bestellungen
// sowie die Änderung des jeweiligen Bestellstatus.
@RestController
@RequestMapping("/api/admin/bestellungen")
public class AdminBestellungController {

    // Service für die Verarbeitung der Bestelldaten.
    private final BestellungService bestellungService;

    // Konstruktor zur Übergabe des BestellungService.
    public AdminBestellungController(BestellungService bestellungService) {
        this.bestellungService = bestellungService;
    }

    // Alle Bestellungen inklusive Kundeninformationen abrufen.
    @GetMapping
    public List<AdminBestellungAntwortDTO> alleBestellungenAbrufen() {

        // Alle Bestellungen über den Service laden.
        return bestellungService.alleBestellungenAbrufen();
    }

    // Einzelne Bestellung anhand ihrer ID abrufen.
    @GetMapping("/{bestellungId}")
    public AdminBestellungAntwortDTO bestellungAbrufen(
            @PathVariable Long bestellungId) {

        // Alle Bestellungen laden und die gewünschte Bestellung suchen.
        return bestellungService.alleBestellungenAbrufen()
                .stream()
                .filter(bestellung ->
                        bestellung.getBestellungId().equals(bestellungId))
                .findFirst()
                .orElseThrow(() ->
                        new java.util.NoSuchElementException(
                                "Bestellung nicht gefunden."));
    }

    // Status einer Bestellung aktualisieren.
    @PutMapping("/{bestellungId}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void bestellstatusAktualisieren(
            @PathVariable Long bestellungId,
            @RequestBody StatusAktualisierenDTO anfrage) {

        // Neuen Status an den Service übergeben.
        bestellungService.bestellstatusAktualisieren(
                bestellungId,
                anfrage.getStatus());
    }

    // DTO für die Übertragung des neuen Bestellstatus.
    public static class StatusAktualisierenDTO {

        // Gewünschter neuer Bestellstatus.
        private String status;

        // Gibt den neuen Status zurück.
        public String getStatus() {
            return status;
        }

        // Setzt den neuen Status.
        public void setStatus(String status) {
            this.status = status;
        }
    }
}