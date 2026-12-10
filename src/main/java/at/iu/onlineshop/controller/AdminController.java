package at.iu.onlineshop.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

import at.iu.onlineshop.dto.BenutzerAdminDTO;
import at.iu.onlineshop.entity.Benutzer;
import at.iu.onlineshop.service.BenutzerService;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PatchMapping;

@RestController
public class AdminController {

    private final BenutzerService benutzerService;

    // BenutzerService über den Konstruktor einbinden.
    public AdminController(BenutzerService benutzerService) {
        this.benutzerService = benutzerService;
    }

    // Alle Kunden für die administrative Verwaltung abrufen.
    @GetMapping("/api/admin/kunden")
    public List<BenutzerAdminDTO> kundenAbrufen() {
        return benutzerService.kundenAbrufen();
    }

 // Kundendaten durch den Administrator bearbeiten.
    @PutMapping("/api/admin/kunden/{benutzerId}")
    public BenutzerAdminDTO kundenDatenAendern(
            @PathVariable Long benutzerId,
            @RequestBody BenutzerAdminDTO daten) {

        // Kundendaten aktualisieren.
        Benutzer benutzer = benutzerService.kundenDatenAendern(
                benutzerId,
                daten
        );

        // Antwort-DTO erstellen.
        BenutzerAdminDTO antwort = new BenutzerAdminDTO();

        antwort.setBenutzerId(benutzer.getBenutzerId());
        antwort.setVorname(benutzer.getVorname());
        antwort.setNachname(benutzer.getNachname());
        antwort.setEmail(benutzer.getEmail());
        antwort.setAktiv(benutzer.isAktiv());

        return antwort;
    }
    
 // Kundenkonto durch den Administrator aktivieren oder deaktivieren.
    @PatchMapping("/api/admin/kunden/{benutzerId}/status")
    public BenutzerAdminDTO kundenStatusAendern(
            @PathVariable Long benutzerId,
            @RequestBody BenutzerAdminDTO daten) {

        // Kundenstatus aktualisieren.
        Benutzer benutzer = benutzerService.kundenStatusAendern(
                benutzerId,
                daten.isAktiv()
        );

        // Antwort-DTO erstellen.
        BenutzerAdminDTO antwort = new BenutzerAdminDTO();

        antwort.setBenutzerId(benutzer.getBenutzerId());
        antwort.setVorname(benutzer.getVorname());
        antwort.setNachname(benutzer.getNachname());
        antwort.setEmail(benutzer.getEmail());
        antwort.setAktiv(benutzer.isAktiv());

        return antwort;
    }
    
    // Test-Endpunkt für Administratoren.
    @GetMapping("/api/admin/test")
    public String adminTest() {
        return "Admin-Zugriff erfolgreich!";
    }
}