
package at.iu.onlineshop.controller;

// Spring REST-Controller
import org.springframework.web.bind.annotation.RestController;

// Eigene Services und Entity
import at.iu.onlineshop.service.BenutzerService;
import at.iu.onlineshop.entity.Benutzer;

// REST-Annotations
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;

// DTOs für die Datenübertragung
import at.iu.onlineshop.dto.BenutzerAntwortDTO;
import at.iu.onlineshop.dto.BenutzerRegistrierungDTO;
import at.iu.onlineshop.dto.BenutzerLoginDTO;
import at.iu.onlineshop.dto.BenutzerLoginAntwortDTO;
import at.iu.onlineshop.dto.EigeneDatenDTO;

// Validierung der Eingabedaten
import jakarta.validation.Valid;

// JWT-Service
import at.iu.onlineshop.service.JwtService;

// HTTP-Antworten
import org.springframework.http.ResponseEntity;

// Authentifizierung
import org.springframework.security.core.Authentication;

@RestController
public class BenutzerController {

    // BenutzerService für die Geschäftslogik
    private final BenutzerService benutzerService;

    // JwtService für die Erstellung von JWT-Tokens
    private final JwtService jwtService;

    // BenutzerService und JwtService über den Konstruktor einbinden
    public BenutzerController(
            BenutzerService benutzerService,
            JwtService jwtService) {

        this.benutzerService = benutzerService;
        this.jwtService = jwtService;
    }

    // REST-Endpunkt für die Benutzerregistrierung
    @PostMapping("/api/benutzer/registrieren")
    public BenutzerAntwortDTO benutzerRegistrieren(
            @Valid @RequestBody BenutzerRegistrierungDTO registrierungDTO) {

        // DTO-Daten in ein Benutzer-Objekt übertragen
        Benutzer benutzer = new Benutzer();

        benutzer.setVorname(registrierungDTO.getVorname());
        benutzer.setNachname(registrierungDTO.getNachname());
        benutzer.setEmail(registrierungDTO.getEmail());

        // Passwort wird an den Service übergeben
        // und dort sicher mit BCrypt gehasht
        benutzer.setPasswortHash(registrierungDTO.getPasswort());

        // Rolle wird serverseitig festgelegt
        benutzer.setRolle("KUNDE");

        // Benutzer registrieren und in der Datenbank speichern
        Benutzer gespeichert = benutzerService.benutzerRegistrieren(benutzer);

        // Antwort-DTO mit den erlaubten Daten erstellen
        BenutzerAntwortDTO antwort = new BenutzerAntwortDTO();

        antwort.setBenutzerId(gespeichert.getBenutzerId());
        antwort.setVorname(gespeichert.getVorname());
        antwort.setNachname(gespeichert.getNachname());
        antwort.setEmail(gespeichert.getEmail());
        antwort.setRolle(gespeichert.getRolle());

        // Nur das Antwort-DTO an den Client zurückgeben
        return antwort;
    }

    // REST-Endpunkt für die Benutzeranmeldung
    @PostMapping("/api/benutzer/login")
    public BenutzerLoginAntwortDTO benutzerAnmelden(
            @Valid @RequestBody BenutzerLoginDTO loginDTO) {

        // Benutzer anhand der Zugangsdaten anmelden
        Benutzer benutzer = benutzerService.benutzerAnmelden(
                loginDTO.getEmail(),
                loginDTO.getPasswort()
        );

        // Antwort-DTO erstellen
        BenutzerLoginAntwortDTO antwort = new BenutzerLoginAntwortDTO();

        antwort.setBenutzerId(benutzer.getBenutzerId());
        antwort.setVorname(benutzer.getVorname());
        antwort.setNachname(benutzer.getNachname());
        antwort.setEmail(benutzer.getEmail());
        antwort.setRolle(benutzer.getRolle());

        // JWT mit E-Mail-Adresse und Benutzerrolle erstellen
        String token = jwtService.generateToken(
                benutzer.getEmail(),
                benutzer.getRolle()
        );

        // Token in die Login-Antwort übernehmen
        antwort.setToken(token);

        // Login-Antwort zurückgeben
        return antwort;
    }

    // Geschützten Test-Endpunkt bereitstellen
    @GetMapping("/api/benutzer/test")
    public String benutzerTest() {

        // Meldung bei erfolgreicher JWT-Authentifizierung zurückgeben
        return "JWT-Authentifizierung erfolgreich!";
    }

    // REST-Endpunkt zum Ändern der eigenen Kundendaten
    @PutMapping("/api/benutzer/meine-daten")
    public ResponseEntity<?> eigeneDatenAendern(
            Authentication authentication,
            @Valid @RequestBody EigeneDatenDTO daten) {

        try {

            // Angemeldeten Benutzer anhand der JWT-Authentifizierung identifizieren
            // authentication.getName() enthält die E-Mail-Adresse des Benutzers
            Benutzer benutzer = benutzerService.eigeneDatenAendern(
                    authentication.getName(),
                    daten
            );

            // Antwort-DTO mit den erlaubten Benutzerdaten erstellen
            BenutzerAntwortDTO antwort = new BenutzerAntwortDTO();

            // Nur die erforderlichen Daten in das Antwort-DTO übernehmen
            antwort.setBenutzerId(benutzer.getBenutzerId());
            antwort.setVorname(benutzer.getVorname());
            antwort.setNachname(benutzer.getNachname());
            antwort.setEmail(benutzer.getEmail());
            antwort.setRolle(benutzer.getRolle());

            // Erfolgreiche Änderung mit HTTP 200 zurückgeben
            // Das Antwort-DTO enthält keinen Passwort-Hash
            return ResponseEntity.ok(antwort);

        } catch (IllegalArgumentException e) {

            // Fehler bei ungültigen Eingaben oder nicht erlaubten Änderungen
            // mit HTTP 400 Bad Request zurückgeben
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // REST-Endpunkt zum Anonymisieren eines Kundenkontos
    @DeleteMapping("/api/benutzer/admin/kunden/{benutzerId}")
    public ResponseEntity<?> kundenLoeschen(
            @PathVariable Long benutzerId) {

        try {

            // Kundenkonto anonymisieren
            benutzerService.kundenLoeschen(benutzerId);

            // Erfolgreiche Anonymisierung zurückmelden
            return ResponseEntity.ok(
                    "Das Kundenkonto wurde anonymisiert."
            );

        } catch (IllegalArgumentException e) {

            // Fehler zurückgeben
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
