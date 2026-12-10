package at.iu.onlineshop.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import at.iu.onlineshop.entity.Kategorie;
import at.iu.onlineshop.repository.KategorieRepository;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
@RequestMapping("/api/kategorien")
public class KategorieController {

    private final KategorieRepository kategorieRepository;

    // Repository ueber den Konstruktor einbinden
    public KategorieController(KategorieRepository kategorieRepository) {
        this.kategorieRepository = kategorieRepository;
    }

    // Alle Kategorien aus der Datenbank abrufen
    @GetMapping
    public List<Kategorie> alleKategorienAbrufen() {
        return kategorieRepository.findAll();
    }
    
 // Neue Kategorie erstellen
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Kategorie kategorieErstellen(@RequestBody Kategorie kategorie) {

        return kategorieRepository.save(kategorie);
    }
    
 // Bestehende Kategorie bearbeiten
    @PutMapping("/{id}")
    public Kategorie kategorieBearbeiten(
            @PathVariable Long id,
            @RequestBody Kategorie neueKategorie) {

        Kategorie kategorie = kategorieRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Kategorie nicht gefunden.")
                );

        kategorie.setBezeichnung(neueKategorie.getBezeichnung());
        kategorie.setBeschreibung(neueKategorie.getBeschreibung());

        return kategorieRepository.save(kategorie);
    }
    
 // Kategorie anhand der ID loeschen
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void kategorieLoeschen(@PathVariable Long id) {

        if (!kategorieRepository.existsById(id)) {
            throw new RuntimeException("Kategorie nicht gefunden.");
        }

        kategorieRepository.deleteById(id);
    }
    
    
}

