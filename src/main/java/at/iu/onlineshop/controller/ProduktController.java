package at.iu.onlineshop.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import at.iu.onlineshop.entity.Produkt;
import at.iu.onlineshop.repository.ProduktRepository;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.HttpStatus;

import at.iu.onlineshop.entity.Kategorie;
import at.iu.onlineshop.repository.KategorieRepository;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.MediaType;

import at.iu.onlineshop.service.ProduktBildService;
import java.io.IOException;

@RestController
@RequestMapping("/api/produkte")
public class ProduktController {

    private final ProduktRepository produktRepository;
    private final KategorieRepository kategorieRepository;
    private final ProduktBildService produktBildService;
    
    // Repository über den Konstruktor einbinden
    public ProduktController(
            ProduktRepository produktRepository,
            KategorieRepository kategorieRepository,
            ProduktBildService produktBildService) {

        this.produktRepository = produktRepository;
        this.kategorieRepository = kategorieRepository;
        this.produktBildService = produktBildService;
    }

    // Alle Produkte aus der Datenbank abrufen
    @GetMapping
    public List<Produkt> alleProdukteAbrufen() {
        return produktRepository.findAll();
    }
    
 // Neues Produkt erstellen
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Produkt produktErstellen(@RequestBody Produkt produkt) {

        // Kategorie-ID aus dem Produkt auslesen
        Long kategorieId = produkt.getKategorie().getKategorieId();

        // Vorhandene Kategorie aus der Datenbank laden
        Kategorie kategorie = kategorieRepository.findById(kategorieId)
                .orElseThrow(() ->
                    new RuntimeException("Kategorie nicht gefunden.")
                );

        // Kategorie dem Produkt zuordnen
        produkt.setKategorie(kategorie);

        // Produkt speichern
        return produktRepository.save(produkt);
    }
    
 // Bestehendes Produkt bearbeiten
    @PutMapping("/{id}")
    public Produkt produktBearbeiten(
            @PathVariable Long id,
            @RequestBody Produkt neueProduktdaten) {

        // Produkt anhand der ID suchen
        Produkt produkt = produktRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Produkt nicht gefunden.")
                );

        // Neue Kategorie anhand ihrer ID laden
        Long kategorieId = neueProduktdaten.getKategorie().getKategorieId();

        Kategorie kategorie = kategorieRepository.findById(kategorieId)
                .orElseThrow(() ->
                    new RuntimeException("Kategorie nicht gefunden.")
                );

        // Produktdaten aktualisieren
        produkt.setName(neueProduktdaten.getName());
        produkt.setBeschreibung(neueProduktdaten.getBeschreibung());
        produkt.setPreis(neueProduktdaten.getPreis());
        produkt.setLagerbestand(neueProduktdaten.getLagerbestand());
        produkt.setAktiv(neueProduktdaten.getAktiv());
        produkt.setKategorie(kategorie);

        // Änderungen speichern
        return produktRepository.save(produkt);
    }
    
 // Produkt loeschen
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void produktLoeschen(@PathVariable Long id) {

        // Pruefen, ob das Produkt existiert
        if (!produktRepository.existsById(id)) {
            throw new RuntimeException("Produkt nicht gefunden.");
        }

        // Produkt aus der Datenbank loeschen
        produktRepository.deleteById(id);
    }

 // Produktbild hochladen
    @PostMapping(
            value = "/{id}/bild",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public Produkt produktBildHochladen(
            @PathVariable Long id,
            @RequestParam("datei") MultipartFile datei)
            throws IOException {

        // Produkt anhand der ID suchen
        Produkt produkt = produktRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Produkt nicht gefunden."));

        String altesBildUrl = produkt.getBildUrl();
        
        // Bild speichern und Speicherpfad erhalten
        String bildUrl = produktBildService.bildSpeichern(datei);

     // Neuen Bildpfad beim Produkt hinterlegen
        produkt.setBildUrl(bildUrl);

        // Produkt mit neuem Bildpfad speichern
        Produkt gespeichertesProdukt = produktRepository.save(produkt);

        // Altes Bild nach erfolgreichem Speichern löschen
        if (altesBildUrl != null && !altesBildUrl.equals(bildUrl)) {
            produktBildService.bildLoeschen(altesBildUrl);
        }

        return gespeichertesProdukt;
    }
}