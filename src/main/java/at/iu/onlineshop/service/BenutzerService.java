
package at.iu.onlineshop.service;

import org.springframework.stereotype.Service;

import at.iu.onlineshop.entity.Benutzer;
import at.iu.onlineshop.repository.BenutzerRepository;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.UUID;

import at.iu.onlineshop.dto.BenutzerAdminDTO;
import at.iu.onlineshop.dto.EigeneDatenDTO;

@Service
public class BenutzerService {

    private final BenutzerRepository benutzerRepository;

    // PasswordEncoder für das sichere Hashen der Passwörter
    private final PasswordEncoder passwordEncoder;

    // Repository und PasswordEncoder über den Konstruktor einbinden
    public BenutzerService(
            BenutzerRepository benutzerRepository,
            PasswordEncoder passwordEncoder) {

        this.benutzerRepository = benutzerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Alle Kunden für die administrative Kundenverwaltung abrufen
    public List<BenutzerAdminDTO> kundenAbrufen() {

        // Alle Benutzer mit der Rolle KUNDE aus der Datenbank laden
        List<Benutzer> kunden = benutzerRepository.findByRolle("KUNDE");

        // Kundendaten in DTOs umwandeln
        return kunden.stream().map(benutzer -> {

            BenutzerAdminDTO dto = new BenutzerAdminDTO();

            // Kundendaten für die Anzeige übernehmen
            dto.setBenutzerId(benutzer.getBenutzerId());
            dto.setVorname(benutzer.getVorname());
            dto.setNachname(benutzer.getNachname());
            dto.setEmail(benutzer.getEmail());
            dto.setAktiv(benutzer.isAktiv());

            return dto;

        }).toList();
    }

    // Kundendaten bearbeiten
    public Benutzer kundenDatenAendern(
            Long benutzerId,
            BenutzerAdminDTO daten) {

        // Kunden anhand der ID aus der Datenbank laden
        Benutzer benutzer = benutzerRepository.findById(benutzerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Kunde wurde nicht gefunden."
                ));

        // Sicherstellen, dass nur Kunden bearbeitet werden
        if (!"KUNDE".equals(benutzer.getRolle())) {
            throw new IllegalArgumentException(
                    "Dieses Benutzerkonto kann nicht bearbeitet werden."
            );
        }

        // Prüfen, ob die neue E-Mail bereits von einem anderen Benutzer verwendet wird
        Benutzer vorhandenerBenutzer = benutzerRepository
                .findByEmail(daten.getEmail())
                .orElse(null);

        if (vorhandenerBenutzer != null
                && !vorhandenerBenutzer.getBenutzerId().equals(benutzerId)) {

            throw new IllegalArgumentException(
                    "Diese E-Mail-Adresse ist bereits vergeben."
            );
        }

        // Kundendaten aktualisieren
        benutzer.setVorname(daten.getVorname());
        benutzer.setNachname(daten.getNachname());
        benutzer.setEmail(daten.getEmail());

        // Änderungen in der Datenbank speichern
        return benutzerRepository.save(benutzer);
    }

    // Kundenkonto aktivieren oder deaktivieren
    public Benutzer kundenStatusAendern(
            Long benutzerId,
            boolean aktiv) {

        // Kunden anhand der ID laden
        Benutzer benutzer = benutzerRepository.findById(benutzerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Kunde wurde nicht gefunden."
                ));

        // Sicherstellen, dass nur Kundenkonten geändert werden
        if (!"KUNDE".equals(benutzer.getRolle())) {
            throw new IllegalArgumentException(
                    "Dieses Benutzerkonto kann nicht geändert werden."
            );
        }

        // Den neuen Kontostatus festlegen
        benutzer.setAktiv(aktiv);

        // Änderung in der Datenbank speichern
        return benutzerRepository.save(benutzer);
    }

    // Kundenkonto im Rahmen einer Löschanfrage anonymisieren
    public Benutzer kundenLoeschen(Long benutzerId) {

        // Benutzer anhand der ID laden
        Benutzer benutzer = benutzerRepository.findById(benutzerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Kunde wurde nicht gefunden."
                ));

        // Sicherstellen, dass ausschließlich Kunden anonymisiert werden
        if (!"KUNDE".equals(benutzer.getRolle())) {
            throw new IllegalArgumentException(
                    "Dieses Benutzerkonto kann nicht gelöscht werden."
            );
        }

        // Benutzerkonto deaktivieren
        benutzer.setAktiv(false);

        // Personenbezogene Daten anonymisieren
        benutzer.setVorname("Gelöscht");
        benutzer.setNachname("Gelöscht");
        benutzer.setEmail("geloescht_" + benutzerId + "@example.invalid");

        // Passwort unbrauchbar machen
        benutzer.setPasswortHash(
                passwordEncoder.encode(UUID.randomUUID().toString())
        );

        // Änderungen speichern
        return benutzerRepository.save(benutzer);
    }

    // Eigene Kundendaten durch den angemeldeten Kunden ändern
    public Benutzer eigeneDatenAendern(
            String email,
            EigeneDatenDTO daten) {

        // Angemeldeten Benutzer anhand der E-Mail-Adresse laden
        Benutzer benutzer = benutzerRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Benutzer wurde nicht gefunden."
                ));

        // Nur Kunden dürfen ihre eigenen Daten ändern
        if (!"KUNDE".equals(benutzer.getRolle())) {
            throw new IllegalArgumentException(
                    "Nur Kunden können ihre eigenen Daten ändern."
            );
        }

        // Prüfen, ob die neue E-Mail bereits vergeben ist
        Benutzer vorhandenerBenutzer = benutzerRepository
                .findByEmail(daten.getEmail())
                .orElse(null);

        if (vorhandenerBenutzer != null
                && !vorhandenerBenutzer.getBenutzerId()
                        .equals(benutzer.getBenutzerId())) {

            throw new IllegalArgumentException(
                    "Diese E-Mail-Adresse ist bereits vergeben."
            );
        }

        // Eigene Kundendaten aktualisieren
        benutzer.setVorname(daten.getVorname());
        benutzer.setNachname(daten.getNachname());
        benutzer.setEmail(daten.getEmail());

        // Änderungen in der Datenbank speichern
        return benutzerRepository.save(benutzer);
    }

    // Benutzer registrieren und speichern
    public Benutzer benutzerRegistrieren(Benutzer benutzer) {

        // Prüfen, ob die E-Mail bereits vergeben ist
        if (benutzerRepository.existsByEmail(benutzer.getEmail())) {
            throw new IllegalArgumentException(
                    "Diese E-Mail-Adresse ist bereits vergeben."
            );
        }

        // Passwort mit BCrypt hashen
        String passwortHash = passwordEncoder.encode(
                benutzer.getPasswortHash()
        );

        // Den Hash statt des Klartextpassworts speichern
        benutzer.setPasswortHash(passwortHash);

        // Benutzer in der Datenbank speichern
        return benutzerRepository.save(benutzer);
    }

    // Benutzer anhand der E-Mail-Adresse anmelden
    public Benutzer benutzerAnmelden(
            String email,
            String passwort) {

        // Benutzer anhand der E-Mail-Adresse suchen
        Benutzer benutzer = benutzerRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "E-Mail-Adresse oder Passwort ist falsch."
                ));

        // Eingegebenes Passwort mit dem gespeicherten Hash vergleichen
        boolean passwortKorrekt = passwordEncoder.matches(
                passwort,
                benutzer.getPasswortHash()
        );

        // Anmeldung abbrechen, wenn das Passwort falsch ist
        if (!passwortKorrekt) {
            throw new IllegalArgumentException(
                    "E-Mail-Adresse oder Passwort ist falsch."
            );
        }

        // Anmeldung verhindern, wenn das Benutzerkonto deaktiviert wurde
        if (!benutzer.isAktiv()) {
            throw new IllegalArgumentException(
                    "Dieses Benutzerkonto wurde deaktiviert."
            );
        }

        // Benutzer zurückgeben, wenn die Anmeldung erfolgreich war
        return benutzer;
    }
}
