package at.iu.onlineshop;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import at.iu.onlineshop.entity.Benutzer;
import at.iu.onlineshop.repository.BenutzerRepository;

import at.iu.onlineshop.service.BenutzerService;

@SpringBootTest
@Transactional
public class DatenbankTest {

    @Autowired
    private BenutzerRepository benutzerRepository;
    @Autowired
    private BenutzerService benutzerService;
    
    @Test
    public void testBenutzerSpeichernUndLesen() {

        // Neuen Benutzer erstellen
        Benutzer benutzer = new Benutzer();
        benutzer.setVorname("Max");
        benutzer.setNachname("Mustermann");
        benutzer.setEmail("max.test@example.at");
        benutzer.setPasswortHash("test-hash");
        benutzer.setRolle("KUNDE");

        // Benutzer in der Datenbank speichern
        Benutzer gespeichert = benutzerRepository.save(benutzer);

        // Pr�fen, ob eine ID vergeben wurde
        assertNotNull(gespeichert.getBenutzerId());

        // Benutzer anhand seiner ID wieder auslesen
        var gefunden = benutzerRepository.findById(gespeichert.getBenutzerId());

        // Pr�fen, ob der Benutzer gefunden wurde
        assertTrue(gefunden.isPresent());
        assertEquals("max.test@example.at", gefunden.get().getEmail());
    }
    
    @Test
    public void testBenutzerService() {

        // Neuen Benutzer erstellen
        Benutzer benutzer = new Benutzer();
        benutzer.setVorname("Anna");
        benutzer.setNachname("Musterfrau");
        benutzer.setEmail("anna.service@example.at");
        benutzer.setPasswortHash("test-hash");
        benutzer.setRolle("KUNDE");

        // Benutzer �ber den Service registrieren
        Benutzer gespeichert = benutzerService.benutzerRegistrieren(benutzer);

        // Pr�fen, ob der Benutzer gespeichert wurde
        assertNotNull(gespeichert.getBenutzerId());
        assertEquals("Anna", gespeichert.getVorname());
    }
    

@Test
public void testDoppelteEmailVerhindern() {

    // Ersten Benutzer erstellen
    Benutzer benutzer1 = new Benutzer();
    benutzer1.setVorname("Max");
    benutzer1.setNachname("Mustermann");
    benutzer1.setEmail("max.doppelt@example.at");
    benutzer1.setPasswortHash("test-hash");
    benutzer1.setRolle("KUNDE");

    // Ersten Benutzer registrieren
    benutzerService.benutzerRegistrieren(benutzer1);

    // Zweiten Benutzer mit derselben E-Mail erstellen
    Benutzer benutzer2 = new Benutzer();
    benutzer2.setVorname("Anna");
    benutzer2.setNachname("Musterfrau");
    benutzer2.setEmail("max.doppelt@example.at");
    benutzer2.setPasswortHash("test-hash");
    benutzer2.setRolle("KUNDE");

    // Prüfen, ob die Registrierung abgelehnt wird
    assertThrows(IllegalArgumentException.class, () -> {
        benutzerService.benutzerRegistrieren(benutzer2);
    });
}

}
