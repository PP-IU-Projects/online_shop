package at.iu.onlineshop.service;

import java.util.Optional;

// Statische Importe für die JUnit-Testprüfungen
import static org.junit.jupiter.api.Assertions.*;

// Statische Importe für Mockito-Funktionen
import static org.mockito.Mockito.*;

// JUnit 5: Annotation für Testmethoden
import org.junit.jupiter.api.Test;

// Aktiviert die Mockito-Unterstützung für JUnit 5
import org.junit.jupiter.api.extension.ExtendWith;

// Mockito: Erstellt simulierte Objekte
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

// Klassen aus unserem Online-Shop-Projekt
import at.iu.onlineshop.entity.Benutzer;
import at.iu.onlineshop.repository.BenutzerRepository;

// Spring Security: Schnittstelle zur Passwortverschlüsselung
import org.springframework.security.crypto.password.PasswordEncoder;
//Klasse Benutzer DTO 
import at.iu.onlineshop.dto.BenutzerAdminDTO;

// Aktiviert Mockito innerhalb dieser Testklasse
@ExtendWith(MockitoExtension.class)
class BenutzerServiceTest {

    // Simuliert das BenutzerRepository.
    // Dadurch benötigen wir für diesen Test keine echte Datenbank.
    @Mock
    private BenutzerRepository benutzerRepository;

    // Simuliert den PasswordEncoder.
    // Damit können wir das Verhalten der Passwortverschlüsselung kontrollieren.
    @Mock
    private PasswordEncoder passwordEncoder;

    // Erstellt den BenutzerService und übergibt ihm automatisch
    // die beiden simulierten Abhängigkeiten.
    @InjectMocks
    private BenutzerService benutzerService;


    // Testet die erfolgreiche Registrierung eines neuen Benutzers
    @Test
    void testBenutzerRegistrierenErfolgreich() {

        // Einen neuen Benutzer mit Testdaten erstellen
        Benutzer benutzer = new Benutzer();
        benutzer.setVorname("Max");
        benutzer.setNachname("Mustermann");
        benutzer.setEmail("max.test@example.at");

        // Ein zunächst unverschlüsseltes Testpasswort setzen
        benutzer.setPasswortHash("Passwort123!");

        // Simulieren, dass die E-Mail-Adresse noch nicht existiert
        when(benutzerRepository.existsByEmail("max.test@example.at"))
                .thenReturn(false);

        // Simulieren, dass der PasswordEncoder das Passwort hasht
        when(passwordEncoder.encode("Passwort123!"))
                .thenReturn("bcrypt-test-hash");

        // Simulieren, dass das Repository den Benutzer speichert
        when(benutzerRepository.save(benutzer))
                .thenReturn(benutzer);

        // Die eigentliche Registrierung über den BenutzerService aufrufen
        Benutzer gespeichert = benutzerService.benutzerRegistrieren(benutzer);

        // Prüfen, ob ein Benutzer zurückgegeben wurde
        assertNotNull(gespeichert);

        // Prüfen, ob das Passwort durch den Hash ersetzt wurde
        assertEquals("bcrypt-test-hash", gespeichert.getPasswortHash());

        // Prüfen, ob das Repository den Benutzer gespeichert hat
        verify(benutzerRepository).save(benutzer);

        // Prüfen, ob der PasswordEncoder verwendet wurde
        verify(passwordEncoder).encode("Passwort123!");
    }


    // Testet, ob eine Registrierung mit einer bereits vergebenen
    // E-Mail-Adresse verhindert wird
    @Test
    void testBenutzerRegistrierenMitDoppelterEmail() {

        // Einen neuen Benutzer mit einer bereits verwendeten E-Mail erstellen
        Benutzer benutzer = new Benutzer();
        benutzer.setVorname("Anna");
        benutzer.setNachname("Musterfrau");
        benutzer.setEmail("max.test@example.at");
        benutzer.setPasswortHash("Passwort123!");

        // Simulieren, dass die E-Mail-Adresse bereits existiert
        when(benutzerRepository.existsByEmail("max.test@example.at"))
                .thenReturn(true);

        // Prüfen, ob der Service eine IllegalArgumentException auslöst
        assertThrows(IllegalArgumentException.class, () -> {
            benutzerService.benutzerRegistrieren(benutzer);
        });

        // Prüfen, dass kein Benutzer gespeichert wurde
        verify(benutzerRepository, never()).save(any(Benutzer.class));

        // Prüfen, dass das Passwort nicht gehasht wurde
        verify(passwordEncoder, never()).encode(anyString());
    }


    // Testet, ob eine Anmeldung mit einem falschen Passwort abgelehnt wird
    @Test
    void testBenutzerAnmeldenMitFalschemPasswort() {

        // Einen Testbenutzer mit einem gespeicherten Passwort-Hash erstellen
        Benutzer benutzer = new Benutzer();
        benutzer.setEmail("max.test@example.at");
        benutzer.setPasswortHash("gespeicherter-bcrypt-hash");

        // Simulieren, dass der Benutzer anhand seiner E-Mail gefunden wird
        when(benutzerRepository.findByEmail("max.test@example.at"))
                .thenReturn(Optional.of(benutzer));

        // Simulieren, dass das eingegebene Passwort nicht zum Hash passt
        when(passwordEncoder.matches(
                "FalschesPasswort",
                "gespeicherter-bcrypt-hash"))
                .thenReturn(false);

        // Prüfen, ob der BenutzerService die Anmeldung ablehnt
        assertThrows(IllegalArgumentException.class, () -> {
            benutzerService.benutzerAnmelden(
                    "max.test@example.at",
                    "FalschesPasswort"
            );
        });

        // Prüfen, dass die Passwortüberprüfung durchgeführt wurde
        verify(passwordEncoder).matches(
                "FalschesPasswort",
                "gespeicherter-bcrypt-hash"
        );
    }


    // Testet, ob eine Anmeldung mit einer unbekannten E-Mail-Adresse
    // korrekt abgelehnt wird
    @Test
    void testBenutzerAnmeldenMitUnbekannterEmail() {

        // Simulieren, dass kein Benutzer mit dieser E-Mail existiert
        when(benutzerRepository.findByEmail("unbekannt@example.at"))
                .thenReturn(Optional.empty());

        // Prüfen, ob der BenutzerService eine Exception auslöst
        assertThrows(IllegalArgumentException.class, () -> {
            benutzerService.benutzerAnmelden(
                    "unbekannt@example.at",
                    "Passwort123!"
            );
        });

        // Prüfen, dass keine Passwortüberprüfung stattfindet,
        // weil der Benutzer bereits nicht gefunden wurde
        verify(passwordEncoder, never()).matches(
                anyString(),
                anyString()
        );
    }


    // Testet eine erfolgreiche Anmeldung eines aktiven Benutzers
    @Test
    void testBenutzerAnmeldenErfolgreich() {

        // Einen aktiven Testbenutzer erstellen
        Benutzer benutzer = new Benutzer();
        benutzer.setEmail("max.test@example.at");
        benutzer.setPasswortHash("gespeicherter-bcrypt-hash");
        benutzer.setAktiv(true);

        // Simulieren, dass der Benutzer gefunden wird
        when(benutzerRepository.findByEmail("max.test@example.at"))
                .thenReturn(Optional.of(benutzer));

        // Simulieren, dass das eingegebene Passwort korrekt ist
        when(passwordEncoder.matches(
                "Passwort123!",
                "gespeicherter-bcrypt-hash"))
                .thenReturn(true);

        // Anmeldung über den BenutzerService durchführen
        Benutzer angemeldet = benutzerService.benutzerAnmelden(
                "max.test@example.at",
                "Passwort123!"
        );

        // Prüfen, ob ein Benutzer zurückgegeben wird
        assertNotNull(angemeldet);

        // Prüfen, ob der richtige Benutzer zurückgegeben wurde
        assertEquals("max.test@example.at", angemeldet.getEmail());

        // Prüfen, ob das Passwort überprüft wurde
        verify(passwordEncoder).matches(
                "Passwort123!",
                "gespeicherter-bcrypt-hash"
        );
    }


    // Testet, ob ein deaktiviertes Benutzerkonto keine Anmeldung erlaubt
    @Test
    void testBenutzerAnmeldenMitDeaktiviertemKonto() {

        // Einen deaktivierten Testbenutzer erstellen
        Benutzer benutzer = new Benutzer();
        benutzer.setEmail("max.test@example.at");
        benutzer.setPasswortHash("gespeicherter-bcrypt-hash");
        benutzer.setAktiv(false);

        // Simulieren, dass der Benutzer gefunden wird
        when(benutzerRepository.findByEmail("max.test@example.at"))
                .thenReturn(Optional.of(benutzer));

        // Simulieren, dass das Passwort korrekt ist
        when(passwordEncoder.matches(
                "Passwort123!",
                "gespeicherter-bcrypt-hash"))
                .thenReturn(true);

        // Prüfen, ob die Anmeldung wegen des deaktivierten Kontos abgelehnt wird
        assertThrows(IllegalArgumentException.class, () -> {
            benutzerService.benutzerAnmelden(
                    "max.test@example.at",
                    "Passwort123!"
            );
        });

        // Prüfen, ob die Passwortüberprüfung stattgefunden hat
        verify(passwordEncoder).matches(
                "Passwort123!",
                "gespeicherter-bcrypt-hash"
        );
    }


    // Testet, ob die Kundendaten erfolgreich geändert werden
    @Test
    void testKundenDatenAendernErfolgreich() {

        // Einen bestehenden Kunden erstellen
        Benutzer benutzer = new Benutzer();
        benutzer.setBenutzerId(1L);
        benutzer.setVorname("Max");
        benutzer.setNachname("Mustermann");
        benutzer.setEmail("max.alt@example.at");
        benutzer.setRolle("KUNDE");

        // Neue Kundendaten für die Aktualisierung erstellen
        BenutzerAdminDTO daten = new BenutzerAdminDTO();
        daten.setVorname("Maximilian");
        daten.setNachname("Muster");
        daten.setEmail("max.neu@example.at");

        // Simulieren, dass der Kunde anhand seiner ID gefunden wird
        when(benutzerRepository.findById(1L))
                .thenReturn(Optional.of(benutzer));

        // Simulieren, dass die neue E-Mail-Adresse noch nicht vergeben ist
        when(benutzerRepository.findByEmail("max.neu@example.at"))
                .thenReturn(Optional.empty());

        // Simulieren, dass der aktualisierte Kunde gespeichert wird
        when(benutzerRepository.save(benutzer))
                .thenReturn(benutzer);

        // Kundendaten über den BenutzerService ändern
        Benutzer gespeichert = benutzerService.kundenDatenAendern(
                1L,
                daten
        );

        // Prüfen, ob der Vorname aktualisiert wurde
        assertEquals("Maximilian", gespeichert.getVorname());

        // Prüfen, ob der Nachname aktualisiert wurde
        assertEquals("Muster", gespeichert.getNachname());

        // Prüfen, ob die E-Mail-Adresse aktualisiert wurde
        assertEquals("max.neu@example.at", gespeichert.getEmail());

        // Prüfen, ob das Repository zum Speichern aufgerufen wurde
        verify(benutzerRepository).save(benutzer);
    }


    // Testet, ob eine Änderung mit einer bereits vergebenen
    // E-Mail-Adresse verhindert wird
    @Test
    void testKundenDatenAendernMitDoppelterEmail() {

        // Einen bestehenden Kunden erstellen
        Benutzer benutzer = new Benutzer();
        benutzer.setBenutzerId(1L);
        benutzer.setVorname("Max");
        benutzer.setNachname("Mustermann");
        benutzer.setEmail("max.alt@example.at");
        benutzer.setRolle("KUNDE");

        // Einen zweiten Kunden mit einer anderen ID erstellen
        Benutzer andererBenutzer = new Benutzer();
        andererBenutzer.setBenutzerId(2L);
        andererBenutzer.setEmail("anna@example.at");

        // Neue Kundendaten mit der bereits vergebenen E-Mail erstellen
        BenutzerAdminDTO daten = new BenutzerAdminDTO();
        daten.setVorname("Maximilian");
        daten.setNachname("Muster");
        daten.setEmail("anna@example.at");

        // Simulieren, dass der erste Kunde gefunden wird
        when(benutzerRepository.findById(1L))
                .thenReturn(Optional.of(benutzer));

        // Simulieren, dass die neue E-Mail bereits einem anderen
        // Benutzer gehört
        when(benutzerRepository.findByEmail("anna@example.at"))
                .thenReturn(Optional.of(andererBenutzer));

        // Prüfen, ob der Service die Änderung ablehnt
        assertThrows(IllegalArgumentException.class, () -> {
            benutzerService.kundenDatenAendern(1L, daten);
        });

        // Prüfen, dass der Benutzer nicht gespeichert wird
        verify(benutzerRepository, never()).save(any(Benutzer.class));
    }


    // Testet, ob ein Kundenkonto erfolgreich deaktiviert werden kann
    @Test
    void testKundenStatusAendernDeaktivieren() {

        // Einen aktiven Kunden erstellen
        Benutzer benutzer = new Benutzer();
        benutzer.setBenutzerId(1L);
        benutzer.setVorname("Max");
        benutzer.setNachname("Mustermann");
        benutzer.setEmail("max.test@example.at");
        benutzer.setRolle("KUNDE");
        benutzer.setAktiv(true);

        // Simulieren, dass der Kunde anhand seiner ID gefunden wird
        when(benutzerRepository.findById(1L))
                .thenReturn(Optional.of(benutzer));

        // Simulieren, dass der geänderte Kunde gespeichert wird
        when(benutzerRepository.save(benutzer))
                .thenReturn(benutzer);

        // Kundenkonto über den Service deaktivieren
        Benutzer gespeichert = benutzerService.kundenStatusAendern(
                1L,
                false
        );

        // Prüfen, ob das Kundenkonto deaktiviert wurde
        assertFalse(gespeichert.isAktiv());

        // Prüfen, ob das Repository den Kunden gespeichert hat
        verify(benutzerRepository).save(benutzer);
    }


    // Testet, ob ein deaktiviertes Kundenkonto wieder aktiviert werden kann
    @Test
    void testKundenStatusAendernAktivieren() {

        // Einen deaktivierten Kunden erstellen
        Benutzer benutzer = new Benutzer();
        benutzer.setBenutzerId(1L);
        benutzer.setVorname("Max");
        benutzer.setNachname("Mustermann");
        benutzer.setEmail("max.test@example.at");
        benutzer.setRolle("KUNDE");
        benutzer.setAktiv(false);

        // Simulieren, dass der Kunde anhand seiner ID gefunden wird
        when(benutzerRepository.findById(1L))
                .thenReturn(Optional.of(benutzer));

        // Simulieren, dass der aktivierte Kunde gespeichert wird
        when(benutzerRepository.save(benutzer))
                .thenReturn(benutzer);

        // Kundenkonto über den Service wieder aktivieren
        Benutzer gespeichert = benutzerService.kundenStatusAendern(
                1L,
                true
        );

        // Prüfen, ob das Kundenkonto wieder aktiv ist
        assertTrue(gespeichert.isAktiv());

        // Prüfen, ob das Repository den Kunden gespeichert hat
        verify(benutzerRepository).save(benutzer);
    }

}
