
	package at.iu.onlineshop.controller;

	import org.junit.jupiter.api.Test;
	import org.springframework.beans.factory.annotation.Autowired;
	import org.springframework.boot.test.context.SpringBootTest;
	import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
	import org.springframework.http.MediaType;
	import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
	import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
	import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
	import at.iu.onlineshop.entity.Benutzer;
import at.iu.onlineshop.entity.Bestellposition;
import at.iu.onlineshop.entity.Bestellung;
import at.iu.onlineshop.entity.Kategorie;
import at.iu.onlineshop.entity.Produkt;
import at.iu.onlineshop.entity.Warenkorbposition;
import at.iu.onlineshop.repository.BenutzerRepository;

	import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
	import static org.junit.jupiter.api.Assertions.assertNotEquals;
	import at.iu.onlineshop.repository.KategorieRepository;
	import at.iu.onlineshop.repository.ProduktRepository;
import at.iu.onlineshop.repository.WarenkorbpositionRepository;
import at.iu.onlineshop.service.JwtService;
	import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
	import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
	import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
	import at.iu.onlineshop.service.JwtService;
	import at.iu.onlineshop.repository.BestellungRepository;
	import at.iu.onlineshop.repository.BestellpositionRepository;
	import at.iu.onlineshop.entity.Bestellung;
	import at.iu.onlineshop.entity.Bestellposition;
	import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.util.Base64;
	import static org.junit.jupiter.api.Assertions.assertNotNull;
	import static org.junit.jupiter.api.Assertions.assertTrue;
	import static org.hamcrest.Matchers.containsString;
	@SpringBootTest
	@AutoConfigureMockMvc
	class BenutzerControllerIntegrationTest {

		@Autowired
		private BenutzerRepository benutzerRepository;
	    // MockMvc ermöglicht HTTP-Anfragen innerhalb des Integrationstests.
	    @Autowired
	    private MockMvc mockMvc;
	    @Autowired
	    private ProduktRepository produktRepository;
	    @Autowired
	    private KategorieRepository kategorieRepository;
	    @Autowired
	    private JwtService jwtService;
	    @Autowired
	    private WarenkorbpositionRepository warenkorbpositionRepository;
	    @Autowired
	    private BestellungRepository bestellungRepository;
@Autowired
private BestellpositionRepository bestellpositionRepository;
	    
	    // I-001: Login mit gültigen Zugangsdaten
	    @Test
	    void loginMitGueltigenZugangsdatenIstErfolgreich() throws Exception {

	        // Eindeutige E-Mail-Adresse für diesen Test erzeugen.
	        String email = "integration-" + java.util.UUID.randomUUID() + "@example.at";

	        // Passwort für den Testbenutzer festlegen.
	        String passwort = "TestPasswort123!";

	        // ---------------------------------------------------------
	        // 1. Testbenutzer über die REST-Schnittstelle registrieren
	        // ---------------------------------------------------------

	        mockMvc.perform(post("/api/benutzer/registrieren")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "vorname": "Integration",
	                            "nachname": "Test",
	                            "email": "%s",
	                            "passwort": "%s"
	                        }
	                        """.formatted(email, passwort)))
	                .andExpect(status().isOk());

	        // ---------------------------------------------------------
	        // 2. Login mit den gültigen Zugangsdaten durchführen
	        // ---------------------------------------------------------

	        mockMvc.perform(post("/api/benutzer/login")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "email": "%s",
	                            "passwort": "%s"
	                        }
	                        """.formatted(email, passwort)))

	                // HTTP 200 OK wird erwartet.
	                .andExpect(status().isOk())

	                // Die zurückgegebene E-Mail muss korrekt sein.
	                .andExpect(jsonPath("$.email").value(email))

	                // Der Benutzer muss die Rolle KUNDE besitzen.
	                .andExpect(jsonPath("$.rolle").value("KUNDE"))

	                // Es muss ein JWT-Token zurückgegeben werden.
	                .andExpect(jsonPath("$.token").isNotEmpty())

	                // Passwort darf nicht in der Antwort enthalten sein.
	                .andExpect(jsonPath("$.passwort").doesNotExist())

	                // Passwort-Hash darf ebenfalls nicht zurückgegeben werden.
	                .andExpect(jsonPath("$.passwortHash").doesNotExist());
	    }
	
	 // I-002: Login mit falschem Passwort
	    @Test
	    void loginMitFalschemPasswortWirdAbgelehnt() throws Exception {

	        // Eindeutige E-Mail-Adresse für den Test erzeugen.
	        String email = "integration-" + java.util.UUID.randomUUID() + "@example.at";

	        // Korrektes Passwort für die Registrierung.
	        String korrektesPasswort = "TestPasswort123!";

	        // ---------------------------------------------------------
	        // 1. Testbenutzer registrieren
	        // ---------------------------------------------------------

	        mockMvc.perform(post("/api/benutzer/registrieren")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "vorname": "Integration",
	                            "nachname": "Test",
	                            "email": "%s",
	                            "passwort": "%s"
	                        }
	                        """.formatted(email, korrektesPasswort)))
	                .andExpect(status().isOk());

	        // ---------------------------------------------------------
	        // 2. Login mit falschem Passwort durchführen
	        // ---------------------------------------------------------

	        mockMvc.perform(post("/api/benutzer/login")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "email": "%s",
	                            "passwort": "FalschesPasswort123!"
	                        }
	                        """.formatted(email)))

	                // Die Anmeldung muss abgelehnt werden.
	                .andExpect(status().isBadRequest())

	                // Es darf kein JWT-Token zurückgegeben werden.
	                .andExpect(jsonPath("$.token").doesNotExist());
	    }

	 // I-003: Login mit unbekannter E-Mail
	    @Test
	    void loginMitUnbekannterEmailWirdAbgelehnt() throws Exception {

	        // Eine E-Mail-Adresse erzeugen, die nicht in der Datenbank existiert.
	        String email = "unbekannt-" + java.util.UUID.randomUUID() + "@example.at";

	        // Login mit einer nicht registrierten E-Mail durchführen.
	        mockMvc.perform(post("/api/benutzer/login")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "email": "%s",
	                            "passwort": "TestPasswort123!"
	                        }
	                        """.formatted(email)))

	                // Die Anmeldung muss abgelehnt werden.
	                .andExpect(status().isBadRequest())

	                // Es darf kein JWT-Token zurückgegeben werden.
	                .andExpect(jsonPath("$.token").doesNotExist());
	    }
	 // I-004: Zugriff auf geschützten Endpunkt ohne JWT
	    @Test
	    void zugriffOhneJwtWirdAbgelehnt() throws Exception {

	        mockMvc.perform(get("/api/benutzer/me"))
	                .andExpect(status().isUnauthorized());
	    }
	
	 // I-005: Zugriff auf geschützten Endpunkt mit gültigem JWT
	    @Test
	    void zugriffMitGueltigemJwtIstErfolgreich() throws Exception {

	        String email = "integration-" + java.util.UUID.randomUUID() + "@example.at";
	        String passwort = "TestPasswort123!";

	        // Benutzer registrieren
	        mockMvc.perform(post("/api/benutzer/registrieren")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "vorname": "Integration",
	                            "nachname": "Test",
	                            "email": "%s",
	                            "passwort": "%s"
	                        }
	                        """.formatted(email, passwort)))
	                .andExpect(status().isOk());

	        // Login durchführen und Token aus Antwort extrahieren
	        String antwort = mockMvc.perform(post("/api/benutzer/login")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "email": "%s",
	                            "passwort": "%s"
	                        }
	                        """.formatted(email, passwort)))
	                .andExpect(status().isOk())
	                .andReturn()
	                .getResponse()
	                .getContentAsString();

	        // JWT-Token aus JSON extrahieren (ohne Jackson)
	        String token = antwort.split("\"token\":\"")[1].split("\"")[0];

	     // Geschützten Endpunkt mit JWT aufrufen
	        mockMvc.perform(get("/api/benutzer/test")
	                .header("Authorization", "Bearer " + token))
	                .andExpect(status().isOk());
	    }
	    
	 // I-006: Zugriff mit ungültigem JWT
	    @Test
	    void zugriffMitUngueltigemJwtWirdAbgelehnt() throws Exception {

	        mockMvc.perform(get("/api/benutzer/test")
	                .header("Authorization", "Bearer ungültiger-token"))
	                .andExpect(status().isUnauthorized());
	    }
	
	 // I-007: Benutzerregistrierung und Datenbankprüfung
	    @Test
	    void benutzerRegistrierungSpeichertKundeMitGehashtemPasswort() throws Exception {

	        String email = "integration-" + java.util.UUID.randomUUID() + "@example.at";
	        String passwort = "TestPasswort123!";

	        // Benutzer registrieren
	        mockMvc.perform(post("/api/benutzer/registrieren")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "vorname": "Integration",
	                            "nachname": "Test",
	                            "email": "%s",
	                            "passwort": "%s"
	                        }
	                        """.formatted(email, passwort)))
	                .andExpect(status().isOk());

	        // Benutzer aus der Datenbank laden
	        Benutzer gespeicherterBenutzer = benutzerRepository.findByEmail(email)
	                .orElse(null);

	        // Prüfen, ob der Benutzer gespeichert wurde
	        assertNotNull(gespeicherterBenutzer);

	        // Prüfen, ob die Rolle KUNDE vergeben wurde
	        assertEquals("KUNDE", gespeicherterBenutzer.getRolle());

	        // Prüfen, ob das Passwort gehasht gespeichert wurde
	        assertNotEquals(passwort, gespeicherterBenutzer.getPasswortHash());
	    }
	
	 // I-008: Registrierung mit bereits vorhandener E-Mail
	    @Test
	    void registrierungMitBereitsVorhandenerEmailWirdAbgelehnt() throws Exception {

	    	String email = "duplicate-" + java.util.UUID.randomUUID() + "@example.at";
	        String passwort = "TestPasswort123!";

	        // Ersten Benutzer registrieren
	        mockMvc.perform(post("/api/benutzer/registrieren")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "vorname": "Test",
	                            "nachname": "Benutzer",
	                            "email": "%s",
	                            "passwort": "%s"
	                        }
	                        """.formatted(email, passwort)))
	                .andExpect(status().isOk());

	        // Zweite Registrierung mit derselben E-Mail
	        mockMvc.perform(post("/api/benutzer/registrieren")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "vorname": "Zweiter",
	                            "nachname": "Benutzer",
	                            "email": "%s",
	                            "passwort": "%s"
	                        }
	                        """.formatted(email, passwort)))
	                .andExpect(status().isBadRequest());
	    }
	
	 // I-009: Registrierung mit ungültigen Pflichtfeldern
	    @Test
	    void registrierungMitFehlendenPflichtfeldernWirdAbgelehnt() throws Exception {

	        mockMvc.perform(post("/api/benutzer/registrieren")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "vorname": "",
	                            "nachname": "",
	                            "email": "",
	                            "passwort": ""
	                        }
	                        """))
	                .andExpect(status().isBadRequest());
	    }
	
	 // I-010: Öffentliche Produktliste
	    @Test
	    void produktlisteIstOeffentlichZugaenglich() throws Exception {

	        mockMvc.perform(get("/api/produkte"))
	                .andExpect(status().isOk());
	    }
	 
	    
	 // I-011: Produkt durch Admin erstellen
	    @Test
	    void produktDurchAdminErstellenIstErfolgreich() throws Exception {

	        // Admin-JWT erzeugen
	        String token = jwtService.generateToken(
	                "admin@example.at",
	                "ADMIN"
	        );

	        // Vorhandene Kategorie aus der Datenbank laden
	        Long kategorieId = kategorieRepository.findAll()
	                .get(0)
	                .getKategorieId();

	        String produktName = "Integrationstest-Produkt-" + java.util.UUID.randomUUID();

	        // Produkt mit Admin-Token erstellen
	        mockMvc.perform(post("/api/produkte")
	                .header("Authorization", "Bearer " + token)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "name": "%s",
	                            "beschreibung": "Integrationstest",
	                            "preis": 19.99,
	                            "lagerbestand": 10,
	                            "aktiv": true,
	                            "kategorie": {
	                                "kategorieId": %d
	                            }
	                        }
	                        """.formatted(produktName, kategorieId)))
	                .andExpect(status().isCreated())
	                .andExpect(jsonPath("$.name").value(produktName));

	        // Prüfen, ob das Produkt in der Datenbank gespeichert wurde
	        org.junit.jupiter.api.Assertions.assertTrue(
	                produktRepository.findAll().stream()
	                        .anyMatch(produkt -> produkt.getName().equals(produktName))
	        );
	    }

	 // I-012: Kunde darf kein Produkt erstellen
	    @Test
	    void produktErstellenDurchKundenWirdAbgelehnt() throws Exception {

	        // Kunden-JWT erzeugen
	        String token = jwtService.generateToken(
	                "kunde@example.at",
	                "KUNDE"
	        );

	        // Vorhandene Kategorie laden
	        Long kategorieId = kategorieRepository.findAll()
	                .get(0)
	                .getKategorieId();

	        String produktName = "NichtErlaubtesProdukt-" + java.util.UUID.randomUUID();

	        // Versuch, als Kunde ein Produkt zu erstellen
	        mockMvc.perform(post("/api/produkte")
	                .header("Authorization", "Bearer " + token)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "name": "%s",
	                            "beschreibung": "Testprodukt",
	                            "preis": 19.99,
	                            "lagerbestand": 10,
	                            "aktiv": true,
	                            "kategorie": {
	                                "kategorieId": %d
	                            }
	                        }
	                        """.formatted(produktName, kategorieId)))
	                .andExpect(status().isForbidden());
	    }
	    
	 // I-013: Produkt bearbeiten und löschen
	    @Test
	    void produktBearbeitenUndLoeschenIstErfolgreich() throws Exception {

	        // Admin-JWT erzeugen
	        String token = jwtService.generateToken(
	                "admin@example.at",
	                "ADMIN"
	        );

	        // Vorhandene Kategorie laden
	        Long kategorieId = kategorieRepository.findAll()
	                .get(0)
	                .getKategorieId();

	        String produktName = "I013-Test-" + java.util.UUID.randomUUID();

	        // Testprodukt erstellen
	        mockMvc.perform(post("/api/produkte")
	                .header("Authorization", "Bearer " + token)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "name": "%s",
	                            "beschreibung": "Originalbeschreibung",
	                            "preis": 19.99,
	                            "lagerbestand": 10,
	                            "aktiv": true,
	                            "kategorie": {
	                                "kategorieId": %d
	                            }
	                        }
	                        """.formatted(produktName, kategorieId)))
	                .andExpect(status().isCreated());

	        // Produkt aus Datenbank laden
	        Produkt produkt = produktRepository.findAll().stream()
	                .filter(p -> p.getName().equals(produktName))
	                .findFirst()
	                .orElseThrow();

	        Long produktId = produkt.getProduktId();

	        // Produkt bearbeiten
	        mockMvc.perform(put("/api/produkte/" + produktId)
	                .header("Authorization", "Bearer " + token)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "name": "%s",
	                            "beschreibung": "Geänderte Beschreibung",
	                            "preis": 29.99,
	                            "lagerbestand": 20,
	                            "aktiv": true,
	                            "kategorie": {
	                                "kategorieId": %d
	                            }
	                        }
	                        """.formatted(produktName, kategorieId)))
	                .andExpect(status().isOk());

	        // Änderungen in Datenbank prüfen
	        Produkt bearbeitetesProdukt = produktRepository.findById(produktId)
	                .orElseThrow();

	        org.junit.jupiter.api.Assertions.assertEquals(
	                "Geänderte Beschreibung",
	                bearbeitetesProdukt.getBeschreibung()
	        );

	        org.junit.jupiter.api.Assertions.assertEquals(
	                new java.math.BigDecimal("29.99"),
	                bearbeitetesProdukt.getPreis()
	        );
	        

	        // Produkt löschen
	        mockMvc.perform(delete("/api/produkte/" + produktId)
	                .header("Authorization", "Bearer " + token))
	                .andExpect(status().isNoContent());

	        // Prüfen, ob Produkt gelöscht wurde
	        org.junit.jupiter.api.Assertions.assertFalse(
	                produktRepository.existsById(produktId)
	        );
	    }
	    
	 // I-014: Kategorien öffentlich abrufen
	    @Test
	    void kategorienSindOeffentlichAbrufbar() throws Exception {

	        mockMvc.perform(get("/api/kategorien"))
	                .andExpect(status().isOk())
	                .andExpect(jsonPath("$").isArray());
	    }
	    
	 // I-015: Kategorie durch Admin erstellen, bearbeiten und löschen
	    @Test
	    void kategorieDurchAdminErstellenBearbeitenUndLoeschen() throws Exception {

	        // Admin-JWT erzeugen
	        String token = jwtService.generateToken(
	                "admin@example.at",
	                "ADMIN"
	        );

	        String kategoriename = "I015-Test-" + java.util.UUID.randomUUID();

	        // Kategorie erstellen
	        mockMvc.perform(post("/api/kategorien")
	                .header("Authorization", "Bearer " + token)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "bezeichnung": "%s",
	                            "beschreibung": "Testbeschreibung"
	                        }
	                        """.formatted(kategoriename)))
	                .andExpect(status().isCreated());

	        // Kategorie aus Datenbank laden
	        Kategorie kategorie = kategorieRepository.findAll().stream()
	                .filter(k -> k.getBezeichnung().equals(kategoriename))
	                .findFirst()
	                .orElseThrow();

	        Long kategorieId = kategorie.getKategorieId();

	        // Kategorie bearbeiten
	        mockMvc.perform(put("/api/kategorien/" + kategorieId)
	                .header("Authorization", "Bearer " + token)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "bezeichnung": "%s",
	                            "beschreibung": "Geänderte Beschreibung"
	                        }
	                        """.formatted(kategoriename)))
	                .andExpect(status().isOk());

	        // Änderungen in Datenbank prüfen
	        Kategorie bearbeiteteKategorie = kategorieRepository.findById(kategorieId)
	                .orElseThrow();

	        org.junit.jupiter.api.Assertions.assertEquals(
	                "Geänderte Beschreibung",
	                bearbeiteteKategorie.getBeschreibung()
	        );

	        // Kategorie löschen
	        mockMvc.perform(delete("/api/kategorien/" + kategorieId)
	                .header("Authorization", "Bearer " + token))
	                .andExpect(status().isNoContent());

	        // Prüfen, ob Kategorie gelöscht wurde
	        org.junit.jupiter.api.Assertions.assertFalse(
	                kategorieRepository.existsById(kategorieId)
	        );
	    }
	    
	 // I-016: Kategorie durch Kunden bearbeiten wird verweigert
	    @Test
	    void kategorieBearbeitenDurchKundenWirdAbgelehnt() throws Exception {

	        // Kunden-JWT erzeugen
	        String token = jwtService.generateToken(
	                "kunde@example.at",
	                "KUNDE"
	        );

	        // Vorhandene Kategorie laden
	        Kategorie kategorie = kategorieRepository.findAll()
	                .get(0);

	        Long kategorieId = kategorie.getKategorieId();

	        // Versuch, Kategorie als Kunde zu bearbeiten
	        mockMvc.perform(put("/api/kategorien/" + kategorieId)
	                .header("Authorization", "Bearer " + token)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "bezeichnung": "Unberechtigt geändert",
	                            "beschreibung": "Änderung durch Kunden"
	                        }
	                        """))
	                .andExpect(status().isForbidden());
	    }
	    
	 // I-017: Produkt zum Warenkorb hinzufügen
	    @Test
	    void produktZumWarenkorbHinzufuegenIstErfolgreich() throws Exception {

	        // Eindeutige Test-E-Mail erstellen
	        String email = "warenkorb-" + java.util.UUID.randomUUID() + "@example.at";

	        // Testkunden registrieren
	        mockMvc.perform(post("/api/benutzer/registrieren")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "vorname": "Warenkorb",
	                            "nachname": "Test",
	                            "email": "%s",
	                            "passwort": "Test123!"
	                        }
	                        """.formatted(email)))
	                .andExpect(status().isOk());

	        // JWT für den registrierten Kunden erzeugen
	        String token = jwtService.generateToken(email, "KUNDE");

	        // Vorhandene Kategorie laden
	        Kategorie kategorie = kategorieRepository.findAll()
	                .get(0);

	        // Testprodukt erstellen
	        Produkt produkt = new Produkt();

	        produkt.setName("I017-Testprodukt-" + java.util.UUID.randomUUID());
	        produkt.setBeschreibung("Integrationstest Warenkorb");
	        produkt.setPreis(new java.math.BigDecimal("19.99"));
	        produkt.setLagerbestand(10);
	        produkt.setAktiv(true);
	        produkt.setKategorie(kategorie);

	        produkt = produktRepository.save(produkt);

	        Long produktId = produkt.getProduktId();

	        // Produkt zum Warenkorb hinzufügen
	        mockMvc.perform(post("/api/warenkorb/positionen")
	                .header("Authorization", "Bearer " + token)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "produktId": %d,
	                            "menge": 2
	                        }
	                        """.formatted(produktId)))
	                .andExpect(status().isCreated());

	        // Warenkorbposition in der Datenbank überprüfen
	        org.junit.jupiter.api.Assertions.assertTrue(
	                warenkorbpositionRepository.findAll().stream()
	                        .anyMatch(position ->
	                                position.getProdukt().getProduktId().equals(produktId)
	                                && position.getMenge() == 2)
	        );
	    }
	    
	 // I-018: Warenkorbmenge ändern und Produkt entfernen
	    @Test
	    void warenkorbMengeAendernUndProduktEntfernenIstErfolgreich() throws Exception {

	        // Testkunde registrieren
	        String email = "i018-" + java.util.UUID.randomUUID() + "@example.at";

	        mockMvc.perform(post("/api/benutzer/registrieren")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "vorname": "Warenkorb",
	                            "nachname": "Test",
	                            "email": "%s",
	                            "passwort": "Test123!"
	                        }
	                        """.formatted(email)))
	                .andExpect(status().isOk());

	        // JWT erzeugen
	        String token = jwtService.generateToken(email, "KUNDE");

	        // Kategorie laden
	        Kategorie kategorie = kategorieRepository.findAll().get(0);

	        // Testprodukt erstellen
	        Produkt produkt = new Produkt();
	        produkt.setName("I018-Testprodukt-" + java.util.UUID.randomUUID());
	        produkt.setBeschreibung("Integrationstest");
	        produkt.setPreis(new java.math.BigDecimal("19.99"));
	        produkt.setLagerbestand(10);
	        produkt.setAktiv(true);
	        produkt.setKategorie(kategorie);

	        produkt = produktRepository.save(produkt);

	        Long produktId = produkt.getProduktId();

	        // Produkt in den Warenkorb legen
	        mockMvc.perform(post("/api/warenkorb/positionen")
	                .header("Authorization", "Bearer " + token)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "produktId": %d,
	                            "menge": 2
	                        }
	                        """.formatted(produktId)))
	                .andExpect(status().isCreated());

	        // Menge auf 5 ändern
	        mockMvc.perform(put("/api/warenkorb/positionen/" + produktId)
	                .header("Authorization", "Bearer " + token)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "produktId": %d,
	                            "menge": 5
	                        }
	                        """.formatted(produktId)))
	                .andExpect(status().isNoContent());

	        // Geänderte Menge in der Datenbank prüfen
	        Warenkorbposition position = warenkorbpositionRepository.findAll().stream()
	                .filter(p -> p.getProdukt().getProduktId().equals(produktId))
	                .findFirst()
	                .orElseThrow();

	        org.junit.jupiter.api.Assertions.assertEquals(
	                5,
	                position.getMenge()
	        );

	        // Produkt aus dem Warenkorb entfernen
	        mockMvc.perform(delete("/api/warenkorb/positionen/" + produktId)
	                .header("Authorization", "Bearer " + token))
	                .andExpect(status().isNoContent());

	        // Prüfen, dass die Warenkorbposition gelöscht wurde
	        org.junit.jupiter.api.Assertions.assertFalse(
	                warenkorbpositionRepository.findAll().stream()
	                        .anyMatch(p -> p.getProdukt().getProduktId().equals(produktId))
	        );
	    }
	    
	 // I-019: Zugriff auf fremden Warenkorb verhindern
	    @Test
	    void zugriffAufFremdenWarenkorbWirdVerhindert() throws Exception {

	        // ---------------------------------------------------------
	        // 1. Zwei unterschiedliche Kunden registrieren
	        // ---------------------------------------------------------

	        String emailA = "i019-a-" + java.util.UUID.randomUUID() + "@example.at";
	        String emailB = "i019-b-" + java.util.UUID.randomUUID() + "@example.at";

	        mockMvc.perform(post("/api/benutzer/registrieren")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "vorname": "KundeA",
	                            "nachname": "Test",
	                            "email": "%s",
	                            "passwort": "Test123!"
	                        }
	                        """.formatted(emailA)))
	                .andExpect(status().isOk());

	        mockMvc.perform(post("/api/benutzer/registrieren")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "vorname": "KundeB",
	                            "nachname": "Test",
	                            "email": "%s",
	                            "passwort": "Test123!"
	                        }
	                        """.formatted(emailB)))
	                .andExpect(status().isOk());

	        // ---------------------------------------------------------
	        // 2. JWT-Tokens für beide Kunden erstellen
	        // ---------------------------------------------------------

	        String tokenA = jwtService.generateToken(emailA, "KUNDE");
	        String tokenB = jwtService.generateToken(emailB, "KUNDE");

	        // ---------------------------------------------------------
	        // 3. Testprodukt erstellen
	        // ---------------------------------------------------------

	        Kategorie kategorie = kategorieRepository.findAll().get(0);

	        Produkt produkt = new Produkt();

	        produkt.setName("I019-Testprodukt-" + java.util.UUID.randomUUID());
	        produkt.setBeschreibung("Test fremder Warenkorb");
	        produkt.setPreis(new java.math.BigDecimal("19.99"));
	        produkt.setLagerbestand(10);
	        produkt.setAktiv(true);
	        produkt.setKategorie(kategorie);

	        produkt = produktRepository.save(produkt);

	        Long produktId = produkt.getProduktId();

	        // ---------------------------------------------------------
	        // 4. Kunde A legt das Produkt in seinen Warenkorb
	        // ---------------------------------------------------------

	        mockMvc.perform(post("/api/warenkorb/positionen")
	                .header("Authorization", "Bearer " + tokenA)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "produktId": %d,
	                            "menge": 2
	                        }
	                        """.formatted(produktId)))
	                .andExpect(status().isCreated());

	        // ---------------------------------------------------------
	        // 5. Kunde B ruft seinen Warenkorb ab
	        // ---------------------------------------------------------

	        mockMvc.perform(get("/api/warenkorb")
	                .header("Authorization", "Bearer " + tokenB))
	                .andExpect(status().isOk())
	                .andExpect(jsonPath("$.positionen").isArray())
	                .andExpect(jsonPath("$.positionen.length()").value(0));

	        // ---------------------------------------------------------
	        // 6. Prüfen, dass Kunde B die Position von Kunde A
	        //    nicht verändern kann
	        // ---------------------------------------------------------

	        mockMvc.perform(put("/api/warenkorb/positionen/" + produktId)
	                .header("Authorization", "Bearer " + tokenB)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "produktId": %d,
	                            "menge": 5
	                        }
	                        """.formatted(produktId)))
	                .andExpect(status().isNotFound());

	        // ---------------------------------------------------------
	        // 7. Prüfen, dass Kunde B die Position von Kunde A
	        //    nicht löschen kann
	        // ---------------------------------------------------------

	        mockMvc.perform(delete("/api/warenkorb/positionen/" + produktId)
	                .header("Authorization", "Bearer " + tokenB))
	                .andExpect(status().isNotFound());

	        // ---------------------------------------------------------
	        // 8. Datenbankprüfung: Warenkorbposition von Kunde A
	        //    muss weiterhin vorhanden und unverändert sein
	        // ---------------------------------------------------------

	        Warenkorbposition position = warenkorbpositionRepository.findAll().stream()
	                .filter(p -> p.getProdukt().getProduktId().equals(produktId))
	                .findFirst()
	                .orElseThrow();

	        org.junit.jupiter.api.Assertions.assertEquals(
	                2,
	                position.getMenge()
	        );
	    }
	    
	 // I-020: Bestellung aus dem Warenkorb erstellen
	    @Test
	    void bestellungAusWarenkorbErstellenIstErfolgreich() throws Exception {

	        // Testkunde registrieren
	        String email = "i020-" + java.util.UUID.randomUUID() + "@example.at";

	        mockMvc.perform(post("/api/benutzer/registrieren")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "vorname": "Bestellung",
	                            "nachname": "Test",
	                            "email": "%s",
	                            "passwort": "Test123!"
	                        }
	                        """.formatted(email)))
	                .andExpect(status().isOk());

	        // JWT erzeugen
	        String token = jwtService.generateToken(email, "KUNDE");

	        // Kategorie laden
	        Kategorie kategorie = kategorieRepository.findAll().get(0);

	        // Testprodukt erstellen
	        Produkt produkt = new Produkt();

	        produkt.setName("I020-Testprodukt-" + java.util.UUID.randomUUID());
	        produkt.setBeschreibung("Integrationstest Bestellung");
	        produkt.setPreis(new java.math.BigDecimal("19.99"));
	        produkt.setLagerbestand(10);
	        produkt.setAktiv(true);
	        produkt.setKategorie(kategorie);

	        produkt = produktRepository.save(produkt);

	        Long produktId = produkt.getProduktId();

	        // Produkt in den Warenkorb legen
	        mockMvc.perform(post("/api/warenkorb/positionen")
	                .header("Authorization", "Bearer " + token)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "produktId": %d,
	                            "menge": 2
	                        }
	                        """.formatted(produktId)))
	                .andExpect(status().isCreated());

	        // Bestellung erstellen
	        mockMvc.perform(post("/api/bestellungen")
	                .header("Authorization", "Bearer " + token))
	                .andExpect(status().isCreated());

	        // Bestellung aus der Datenbank laden
	        Bestellung bestellung = bestellungRepository.findAll().stream()
	                .filter(b -> b.getBenutzer().getEmail().equals(email))
	                .findFirst()
	                .orElseThrow();

	        // Bestellbetrag prüfen
	        org.junit.jupiter.api.Assertions.assertEquals(
	                new java.math.BigDecimal("39.98"),
	                bestellung.getGesamtbetrag()
	        );

	        // Bestellstatus prüfen
	        org.junit.jupiter.api.Assertions.assertEquals(
	                "OFFEN",
	                bestellung.getStatus()
	        );

	        // Bestellposition prüfen
	        Bestellposition bestellposition = bestellpositionRepository.findAll().stream()
	                .filter(p -> p.getBestellung().getBestellungId()
	                        .equals(bestellung.getBestellungId()))
	                .findFirst()
	                .orElseThrow();

	        org.junit.jupiter.api.Assertions.assertEquals(
	                2,
	                bestellposition.getMenge()
	        );

	        org.junit.jupiter.api.Assertions.assertEquals(
	                new java.math.BigDecimal("19.99"),
	                bestellposition.getEinzelpreis()
	        );

	        // Lagerbestand prüfen: 10 - 2 = 8
	        Produkt aktualisiertesProdukt = produktRepository.findById(produktId)
	                .orElseThrow();

	        org.junit.jupiter.api.Assertions.assertEquals(
	                8,
	                aktualisiertesProdukt.getLagerbestand()
	        );

	        // Warenkorbposition muss nach der Bestellung entfernt sein
	        org.junit.jupiter.api.Assertions.assertFalse(
	                warenkorbpositionRepository.findAll().stream()
	                        .anyMatch(p -> p.getProdukt().getProduktId().equals(produktId))
	        );
	    }
	    
	 // I-021: Kunde kann keine Bestellung eines anderen Kunden abrufen
	    @Test
	    void bestellungenAndererKundenSindNichtAbrufbar() throws Exception {

	        // Kunde A registrieren
	        String emailA = "i021-a-" + java.util.UUID.randomUUID() + "@example.at";

	        mockMvc.perform(post("/api/benutzer/registrieren")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "vorname": "Kunde",
	                            "nachname": "A",
	                            "email": "%s",
	                            "passwort": "Test123!"
	                        }
	                        """.formatted(emailA)))
	                .andExpect(status().isOk());

	        // Kunde B registrieren
	        String emailB = "i021-b-" + java.util.UUID.randomUUID() + "@example.at";

	        mockMvc.perform(post("/api/benutzer/registrieren")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "vorname": "Kunde",
	                            "nachname": "B",
	                            "email": "%s",
	                            "passwort": "Test123!"
	                        }
	                        """.formatted(emailB)))
	                .andExpect(status().isOk());

	        // JWTs erzeugen
	        String tokenA = jwtService.generateToken(emailA, "KUNDE");
	        String tokenB = jwtService.generateToken(emailB, "KUNDE");

	        // Kategorie laden
	        Kategorie kategorie = kategorieRepository.findAll().get(0);

	        // Testprodukt erstellen
	        Produkt produkt = new Produkt();

	        produkt.setName("I021-Testprodukt-" + java.util.UUID.randomUUID());
	        produkt.setBeschreibung("Integrationstest Bestellung");
	        produkt.setPreis(new java.math.BigDecimal("19.99"));
	        produkt.setLagerbestand(10);
	        produkt.setAktiv(true);
	        produkt.setKategorie(kategorie);

	        produkt = produktRepository.save(produkt);

	        Long produktId = produkt.getProduktId();

	        // Kunde A legt Produkt in den Warenkorb
	        mockMvc.perform(post("/api/warenkorb/positionen")
	                .header("Authorization", "Bearer " + tokenA)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "produktId": %d,
	                            "menge": 2
	                        }
	                        """.formatted(produktId)))
	                .andExpect(status().isCreated());

	        // Kunde A erstellt Bestellung
	        mockMvc.perform(post("/api/bestellungen")
	                .header("Authorization", "Bearer " + tokenA))
	                .andExpect(status().isCreated());

	        // Prüfen, dass Kunde A seine Bestellung abrufen kann
	        mockMvc.perform(get("/api/bestellungen")
	                .header("Authorization", "Bearer " + tokenA))
	                .andExpect(status().isOk())
	                .andExpect(jsonPath("$").isArray())
	                .andExpect(jsonPath("$.length()").value(1));

	        // Kunde B ruft seine Bestellungen ab
	        mockMvc.perform(get("/api/bestellungen")
	                .header("Authorization", "Bearer " + tokenB))
	                .andExpect(status().isOk())
	                .andExpect(jsonPath("$").isArray())
	                .andExpect(jsonPath("$.length()").value(0));
	    }
	    
	    @Test
	    void I022_produktbildErfolgreichHochladen() throws Exception {

	        // Admin-Token erstellen
	        String token = jwtService.generateToken("admin@test.at", "ADMIN");

	        // Testkategorie erstellen
	        Kategorie kategorie = new Kategorie();
	        kategorie.setBezeichnung("Testkategorie");
	        kategorie = kategorieRepository.save(kategorie);

	        // Testprodukt erstellen
	        Produkt produkt = new Produkt();
	        produkt.setName("Testprodukt");
	        produkt.setBeschreibung("Testbeschreibung");
	        produkt.setPreis(new BigDecimal("19.99"));
	        produkt.setLagerbestand(10);
	        produkt.setAktiv(true);
	        produkt.setKategorie(kategorie);
	        produkt = produktRepository.save(produkt);

	        // Gültiges PNG-Testbild erstellen
	        byte[] bildBytes = Base64.getDecoder().decode(
	            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+a2r8AAAAASUVORK5CYII="
	        );

	        MockMultipartFile bild = new MockMultipartFile(
	            "datei",
	            "testbild.png",
	            "image/png",
	            bildBytes
	        );

	        // Bild hochladen
	        mockMvc.perform(multipart("/api/produkte/" + produkt.getProduktId() + "/bild")
	                .file(bild)
	                .header("Authorization", "Bearer " + token))
	            .andExpect(status().isOk())
	            .andExpect(jsonPath("$.bildUrl").exists())
	            .andExpect(jsonPath("$.bildUrl").value(
	                org.hamcrest.Matchers.containsString("/uploads/produkte/")
	            ));

	        // Produkt aus Datenbank laden
	        Produkt gespeichertesProdukt =
	            produktRepository.findById(produkt.getProduktId()).orElseThrow();

	        // Bild-URL in Datenbank überprüfen
	        assertNotNull(gespeichertesProdukt.getBildUrl());
	        assertTrue(gespeichertesProdukt.getBildUrl().contains("/uploads/produkte/"));
	    }
	    
	    
	 // I-023: Ungültige Bilddatei wird abgelehnt
	    @Test
	    void I023_ungueltigeBilddateiWirdAbgelehnt() throws Exception {

	        // Admin-JWT erzeugen
	        String token = jwtService.generateToken(
	                "admin@example.at",
	                "ADMIN"
	        );

	        // Testkategorie erstellen
	        Kategorie kategorie = new Kategorie();
	        kategorie.setBezeichnung("I023-Testkategorie");
	        kategorie.setBeschreibung("Testbeschreibung");
	        kategorie = kategorieRepository.save(kategorie);

	        // Testprodukt erstellen
	        Produkt produkt = new Produkt();
	        produkt.setName("I023-Testprodukt");
	        produkt.setBeschreibung("Testbeschreibung");
	        produkt.setPreis(new BigDecimal("19.99"));
	        produkt.setLagerbestand(10);
	        produkt.setAktiv(true);
	        produkt.setKategorie(kategorie);
	        produkt = produktRepository.save(produkt);

	        Long produktId = produkt.getProduktId();

	        // Ungültige Datei mit falschem PNG-Inhalt erstellen
	        MockMultipartFile ungültigesBild = new MockMultipartFile(
	                "datei",
	                "ungueltig.png",
	                "image/png",
	                "Das ist kein gültiges PNG-Bild".getBytes()
	        );

	        // Ungültigen Bild-Upload durchführen
	        mockMvc.perform(multipart("/api/produkte/" + produktId + "/bild")
	                .file(ungültigesBild)
	                .header("Authorization", "Bearer " + token))
	                .andExpect(status().isBadRequest());

	        // Produkt erneut aus der Datenbank laden
	        Produkt gespeichertesProdukt =
	                produktRepository.findById(produktId).orElseThrow();

	        // Prüfen, dass kein Bildpfad gespeichert wurde
	        assertNull(gespeichertesProdukt.getBildUrl());
	    }
	

	 // ---------------------------------------------------------
	 // I-024: Bild über 5 MB hochladen
	 // ---------------------------------------------------------

	 @Test
	 void I024_bildUeber5MBWirdAbgelehnt() throws Exception {

	     // ---------------------------------------------------------
	     // 1. Admin-Token erzeugen
	     // ---------------------------------------------------------

	     String token = jwtService.generateToken("admin@example.at", "ADMIN");

	     // ---------------------------------------------------------
	     // 2. Kategorie laden
	     // ---------------------------------------------------------

	     Kategorie kategorie = kategorieRepository.findAll().get(0);

	     // ---------------------------------------------------------
	     // 3. Testprodukt erstellen
	     // ---------------------------------------------------------

	     Produkt produkt = new Produkt();

	     produkt.setName("I024-Testprodukt-" + java.util.UUID.randomUUID());
	     produkt.setBeschreibung("Test für Bildgrößenlimit");
	     produkt.setPreis(new BigDecimal("19.99"));
	     produkt.setLagerbestand(10);
	     produkt.setAktiv(true);
	     produkt.setKategorie(kategorie);

	     produkt = produktRepository.save(produkt);

	     Long produktId = produkt.getProduktId();

	     // ---------------------------------------------------------
	     // 4. Bilddatei mit mehr als 5 MB erzeugen
	     // ---------------------------------------------------------

	     byte[] bildDaten = new byte[5 * 1024 * 1024 + 1];

	     MockMultipartFile bild = new MockMultipartFile(
	             "datei",
	             "zu_gross.png",
	             "image/png",
	             bildDaten
	     );

	     // ---------------------------------------------------------
	     // 5. Upload versuchen
	     // ---------------------------------------------------------

	     mockMvc.perform(multipart("/api/produkte/{id}/bild", produktId)
	             .file(bild)
	             .header("Authorization", "Bearer " + token))
	             .andExpect(status().isBadRequest());

	     // ---------------------------------------------------------
	     // 6. Prüfen, dass das Bild nicht gespeichert wurde
	     // ---------------------------------------------------------

	     Produkt gespeichertesProdukt = produktRepository.findById(produktId)
	             .orElseThrow();

	     org.junit.jupiter.api.Assertions.assertNull(
	             gespeichertesProdukt.getBildUrl()
	     );

	 
	 }
	
	 // I-025: Bestellung bei unzureichendem Lagerbestand wird abgelehnt
	    @Test
	    void I024_bestellungBeiUnzureichendemLagerbestandWirdAbgelehnt() throws Exception {

	        // ---------------------------------------------------------
	        // 1. Testkunden registrieren
	        // ---------------------------------------------------------

	        String email = "i024-" + java.util.UUID.randomUUID() + "@example.at";

	        mockMvc.perform(post("/api/benutzer/registrieren")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content("""
	                        {
	                            "vorname": "Bestellung",
	                            "nachname": "Test",
	                            "email": "%s",
	                            "passwort": "Test123!"
	                        }
	                        """.formatted(email)))
	                .andExpect(status().isOk());

	        // JWT für den Kunden erzeugen
	        String token = jwtService.generateToken(email, "KUNDE");

	        // ---------------------------------------------------------
	        // 2. Kategorie laden
	        // ---------------------------------------------------------

	        Kategorie kategorie = kategorieRepository.findAll().get(0);

	        // ---------------------------------------------------------
	        // 3. Testprodukt mit Lagerbestand 1 erstellen
	        // ---------------------------------------------------------

	        Produkt produkt = new Produkt();

	        produkt.setName("I024-Testprodukt-" + java.util.UUID.randomUUID());
	        produkt.setBeschreibung("Test unzureichender Lagerbestand");
	        produkt.setPreis(new BigDecimal("19.99"));
	        produkt.setLagerbestand(1);
	        produkt.setAktiv(true);
	        produkt.setKategorie(kategorie);

	        produkt = produktRepository.save(produkt);

	        Long produktId = produkt.getProduktId();

	     // ---------------------------------------------------------
	     // 4. Ein Stück in den Warenkorb legen
	     // ---------------------------------------------------------

	     mockMvc.perform(post("/api/warenkorb/positionen")
	             .header("Authorization", "Bearer " + token)
	             .contentType(MediaType.APPLICATION_JSON)
	             .content("""
	                     {
	                         "produktId": %d,
	                         "menge": 1
	                     }
	                     """.formatted(produktId)))
	             .andExpect(status().isCreated());

	     // ---------------------------------------------------------
	     // 5. Lagerbestand zwischen Warenkorb und Checkout reduzieren
	     // ---------------------------------------------------------

	     Produkt produktMitReduziertemLagerbestand =
	             produktRepository.findById(produktId).orElseThrow();

	     produktMitReduziertemLagerbestand.setLagerbestand(0);

	     produktRepository.save(produktMitReduziertemLagerbestand);

	     // ---------------------------------------------------------
	     // 6. Bestellung versuchen
	     // ---------------------------------------------------------

	     mockMvc.perform(post("/api/bestellungen")
	             .header("Authorization", "Bearer " + token))
	             .andExpect(status().isConflict());

	        // ---------------------------------------------------------
	        // 7. Prüfen, dass keine Bestellung gespeichert wurde
	        // ---------------------------------------------------------

	        org.junit.jupiter.api.Assertions.assertFalse(
	                bestellungRepository.findAll().stream()
	                        .anyMatch(b -> b.getBenutzer().getEmail().equals(email))
	        );

	        // ---------------------------------------------------------
	        // 8. Lagerbestand muss unverändert 0 bleiben
	        // ---------------------------------------------------------

	        Produkt aktualisiertesProdukt = produktRepository.findById(produktId)
	                .orElseThrow();

	        org.junit.jupiter.api.Assertions.assertEquals(
	                0,
	                aktualisiertesProdukt.getLagerbestand()
	        );

	        // ---------------------------------------------------------
	        // 9. Warenkorbposition muss weiterhin vorhanden sein
	        // ---------------------------------------------------------

	        org.junit.jupiter.api.Assertions.assertTrue(
	                warenkorbpositionRepository.findAll().stream()
	                        .anyMatch(p ->
	                                p.getProdukt().getProduktId().equals(produktId)
	                                && p.getMenge() == 1)
	        );

	    }
	}