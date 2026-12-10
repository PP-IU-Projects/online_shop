package at.iu.onlineshop.service;

import org.springframework.stereotype.Service;

import at.iu.onlineshop.repository.WarenkorbRepository;
import at.iu.onlineshop.repository.WarenkorbpositionRepository;
import at.iu.onlineshop.repository.ProduktRepository;
import at.iu.onlineshop.repository.BenutzerRepository;

import at.iu.onlineshop.entity.Benutzer;
import at.iu.onlineshop.entity.Warenkorb;
import at.iu.onlineshop.entity.Produkt;
import at.iu.onlineshop.entity.Warenkorbposition;
import at.iu.onlineshop.exception.LagerbestandException;
import at.iu.onlineshop.dto.WarenkorbAntwortDTO;
import at.iu.onlineshop.dto.WarenkorbpositionAntwortDTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class WarenkorbService {

    private final WarenkorbRepository warenkorbRepository;
    private final WarenkorbpositionRepository warenkorbpositionRepository;
    private final ProduktRepository produktRepository;
    private final BenutzerRepository benutzerRepository;

    public WarenkorbService(
            WarenkorbRepository warenkorbRepository,
            WarenkorbpositionRepository warenkorbpositionRepository,
            ProduktRepository produktRepository,
            BenutzerRepository benutzerRepository) {

        this.warenkorbRepository = warenkorbRepository;
        this.warenkorbpositionRepository = warenkorbpositionRepository;
        this.produktRepository = produktRepository;
        this.benutzerRepository = benutzerRepository;
    }

    // Warenkorb eines Benutzers finden oder neu erstellen
    public Warenkorb warenkorbFindenOderErstellen(Long benutzerId) {

        return warenkorbRepository.findByBenutzer_BenutzerId(benutzerId)
                .orElseGet(() -> {

                    // Benutzer anhand der ID laden
                    Benutzer benutzer = benutzerRepository.findById(benutzerId)
                            .orElseThrow(() -> new NoSuchElementException(
                                    "Benutzer nicht gefunden."));

                    // Neuen Warenkorb erstellen
                    Warenkorb warenkorb = new Warenkorb();
                    warenkorb.setBenutzer(benutzer);

                    // Warenkorb in der Datenbank speichern
                    return warenkorbRepository.save(warenkorb);
                });
    }

    // Benutzer anhand seiner E-Mail-Adresse finden
    public Benutzer benutzerAnhandEmailFinden(String email) {

        return benutzerRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException(
                        "Benutzer nicht gefunden."));
    }

    // Produkt zum Warenkorb hinzufügen
    public Warenkorbposition produktHinzufuegen(
            String email, Long produktId, Integer menge) {

        // Eingabemenge prüfen
        if (menge == null || menge <= 0) {
            throw new IllegalArgumentException(
                    "Die Produktmenge muss mindestens 1 betragen.");
        }

        // Warenkorb des Benutzers ermitteln
        Benutzer benutzer = benutzerAnhandEmailFinden(email);
        Warenkorb warenkorb = warenkorbFindenOderErstellen(
                benutzer.getBenutzerId());

        // Produkt anhand der ID suchen
        Produkt produkt = produktRepository.findById(produktId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Produkt nicht gefunden."));

        // Prüfen, ob genügend Produkte auf Lager sind
        if (produkt.getLagerbestand() < menge) {
        	throw new LagerbestandException(
        	        "Nicht genügend Produkte auf Lager.");
        }

        // Prüfen, ob das Produkt aktiv ist
        if (!produkt.getAktiv()) {
            throw new IllegalArgumentException(
                    "Dieses Produkt ist derzeit nicht verfügbar.");
        }

        // Prüfen, ob das Produkt bereits im Warenkorb liegt
        var vorhandenePosition = warenkorbpositionRepository
                .findByWarenkorb_WarenkorbIdAndProdukt_ProduktId(
                        warenkorb.getWarenkorbId(), produktId);

        if (vorhandenePosition.isPresent()) {

            // Vorhandene Warenkorbposition abrufen
            Warenkorbposition position = vorhandenePosition.get();

            // Neue Gesamtmenge berechnen
            int neueMenge = position.getMenge() + menge;

            // Lagerbestand prüfen
            if (neueMenge > produkt.getLagerbestand()) {
                throw new IllegalArgumentException(
                        "Nicht genügend Produkte auf Lager.");
            }

            // Menge aktualisieren
            position.setMenge(neueMenge);

            return warenkorbpositionRepository.save(position);
        }

        // Neue Warenkorbposition erstellen
        Warenkorbposition position = new Warenkorbposition();
        position.setWarenkorb(warenkorb);
        position.setProdukt(produkt);
        position.setMenge(menge);

        return warenkorbpositionRepository.save(position);
    }

    // Warenkorb mit allen Positionen und Preisen abrufen
    public WarenkorbAntwortDTO warenkorbAbrufen(String email) {

        // Benutzer anhand der E-Mail-Adresse finden
        Benutzer benutzer = benutzerAnhandEmailFinden(email);

        // Warenkorb des Benutzers ermitteln
        Warenkorb warenkorb = warenkorbFindenOderErstellen(
                benutzer.getBenutzerId());

        // Alle Warenkorbpositionen laden
        List<Warenkorbposition> positionen =
                warenkorbpositionRepository.findAll().stream()
                        .filter(position -> position.getWarenkorb()
                                .getWarenkorbId()
                                .equals(warenkorb.getWarenkorbId()))
                        .collect(Collectors.toList());

        // Warenkorbpositionen in DTOs umwandeln
        List<WarenkorbpositionAntwortDTO> positionenDTO =
                positionen.stream().map(position -> {

                    WarenkorbpositionAntwortDTO dto =
                            new WarenkorbpositionAntwortDTO();

                    // Produktdaten übernehmen
                    dto.setProduktId(
                            position.getProdukt().getProduktId());

                    dto.setProduktname(
                            position.getProdukt().getName());

                    dto.setEinzelpreis(
                            position.getProdukt().getPreis());

                    dto.setMenge(position.getMenge());

                    // Gesamtpreis der Position berechnen
                    BigDecimal positionspreis =
                            position.getProdukt().getPreis()
                                    .multiply(BigDecimal.valueOf(
                                            position.getMenge()));

                    dto.setGesamtpreis(positionspreis);

                    return dto;

                }).collect(Collectors.toList());

        // Gesamtpreis des Warenkorbs berechnen
        BigDecimal gesamtpreis = positionenDTO.stream()
                .map(WarenkorbpositionAntwortDTO::getGesamtpreis)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Warenkorb-Antwort erstellen
        WarenkorbAntwortDTO antwort = new WarenkorbAntwortDTO();

        antwort.setWarenkorbId(warenkorb.getWarenkorbId());
        antwort.setPositionen(positionenDTO);
        antwort.setGesamtpreis(gesamtpreis);

        return antwort;
    }

    // Produkt aus dem Warenkorb entfernen
    public void produktEntfernen(String email, Long produktId) {

        // Benutzer anhand der E-Mail-Adresse finden
        Benutzer benutzer = benutzerAnhandEmailFinden(email);

        // Warenkorb des Benutzers ermitteln
        Warenkorb warenkorb = warenkorbFindenOderErstellen(
                benutzer.getBenutzerId());

        // Warenkorbposition suchen
        Warenkorbposition position = warenkorbpositionRepository
                .findByWarenkorb_WarenkorbIdAndProdukt_ProduktId(
                        warenkorb.getWarenkorbId(), produktId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Produkt befindet sich nicht im Warenkorb."));

        // Warenkorbposition löschen
        warenkorbpositionRepository.delete(position);
    }

    // Menge eines Produkts im Warenkorb ändern
    public void mengeAendern(
            String email, Long produktId, Integer menge) {

        // Prüfen, ob die Menge gültig ist
        if (menge == null || menge <= 0) {
            throw new IllegalArgumentException(
                    "Die Menge muss größer als 0 sein.");
        }

        // Benutzer anhand der E-Mail-Adresse finden
        Benutzer benutzer = benutzerAnhandEmailFinden(email);

        // Warenkorb des Benutzers ermitteln
        Warenkorb warenkorb = warenkorbFindenOderErstellen(
                benutzer.getBenutzerId());

        // Warenkorbposition suchen
        Warenkorbposition position = warenkorbpositionRepository
                .findByWarenkorb_WarenkorbIdAndProdukt_ProduktId(
                        warenkorb.getWarenkorbId(), produktId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Produkt befindet sich nicht im Warenkorb."));

        // Lagerbestand des Produkts prüfen
        if (menge > position.getProdukt().getLagerbestand()) {
        	throw new LagerbestandException(
        	        "Die gewünschte Menge überschreitet den Lagerbestand.");
        }

        // Neue Menge setzen und speichern
        position.setMenge(menge);
        warenkorbpositionRepository.save(position);
    }
}
