package at.iu.onlineshop.service;

import org.springframework.stereotype.Service;

import at.iu.onlineshop.repository.BestellungRepository;
import at.iu.onlineshop.repository.BestellpositionRepository;
import at.iu.onlineshop.repository.WarenkorbRepository;
import at.iu.onlineshop.repository.WarenkorbpositionRepository;
import at.iu.onlineshop.repository.BenutzerRepository;
import at.iu.onlineshop.repository.ProduktRepository;
import org.springframework.transaction.annotation.Transactional;

import at.iu.onlineshop.entity.Benutzer;
import at.iu.onlineshop.entity.Warenkorb;
import at.iu.onlineshop.entity.Warenkorbposition;
import at.iu.onlineshop.entity.Bestellung;
import at.iu.onlineshop.entity.Bestellposition;
import at.iu.onlineshop.entity.Produkt;

import at.iu.onlineshop.exception.LagerbestandException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

import at.iu.onlineshop.dto.BestellungAntwortDTO;
import at.iu.onlineshop.dto.BestellpositionAntwortDTO;
import at.iu.onlineshop.dto.AdminBestellungAntwortDTO;

@Service
public class BestellungService {

    private final BestellungRepository bestellungRepository;
    private final BestellpositionRepository bestellpositionRepository;
    private final WarenkorbRepository warenkorbRepository;
    private final WarenkorbpositionRepository warenkorbpositionRepository;
    private final BenutzerRepository benutzerRepository;
    private final ProduktRepository produktRepository;

    
    public BestellungService(
            BestellungRepository bestellungRepository,
            BestellpositionRepository bestellpositionRepository,
            WarenkorbRepository warenkorbRepository,
            WarenkorbpositionRepository warenkorbpositionRepository,
            BenutzerRepository benutzerRepository,
            ProduktRepository produktRepository) {

        this.bestellungRepository = bestellungRepository;
        this.bestellpositionRepository = bestellpositionRepository;
        this.warenkorbRepository = warenkorbRepository;
        this.warenkorbpositionRepository = warenkorbpositionRepository;
        this.benutzerRepository = benutzerRepository;
        this.produktRepository = produktRepository;
    }
    

    // Bestellung aus dem Warenkorb erstellen
    @Transactional
    public Long bestellungErstellen(String email) {

        // Benutzer anhand der E-Mail-Adresse finden
        Benutzer benutzer = benutzerRepository.findByEmail(email)
                .orElseThrow(() ->
                        new NoSuchElementException("Benutzer nicht gefunden."));

     // Prüfen, ob das Benutzerkonto aktiv ist.
        if (!benutzer.isAktiv()) {
            throw new IllegalArgumentException(
                "Dein Benutzerkonto ist deaktiviert. Eine Bestellung ist nicht möglich."
            );
        }
        
        // Warenkorb des Benutzers finden
        Warenkorb warenkorb = warenkorbRepository
                .findByBenutzer_BenutzerId(benutzer.getBenutzerId())
                .orElseThrow(() ->
                        new NoSuchElementException("Warenkorb nicht gefunden."));

     // Nur die Positionen des aktuellen Warenkorbs aus der Datenbank abrufen.
        List<Warenkorbposition> positionen =
            warenkorbpositionRepository.findByWarenkorb_WarenkorbId(
                warenkorb.getWarenkorbId()
            );
        // Prüfen, ob der Warenkorb leer ist
        if (positionen.isEmpty()) {
            throw new IllegalArgumentException("Der Warenkorb ist leer.");
        }

        // Gesamtbetrag berechnen
        BigDecimal gesamtbetrag = BigDecimal.ZERO;

        for (Warenkorbposition position : positionen) {

            Produkt produkt = position.getProdukt();

            // Prüfen, ob das Produkt verfügbar ist
            if (!produkt.getAktiv()) {
                throw new IllegalArgumentException(
                        "Ein Produkt ist nicht mehr verfügbar.");
            }

            // Lagerbestand prüfen
            if (position.getMenge() > produkt.getLagerbestand()) {
                throw new LagerbestandException(
                        "Nicht genügend Produkte auf Lager: "
                                + produkt.getName());
            }

            // Positionspreis berechnen
            BigDecimal positionspreis = produkt.getPreis()
                    .multiply(BigDecimal.valueOf(position.getMenge()));

            gesamtbetrag = gesamtbetrag.add(positionspreis);
        }

        // Neue Bestellung erstellen
        Bestellung bestellung = new Bestellung();
        bestellung.setBenutzer(benutzer);
        bestellung.setBestelldatum(LocalDateTime.now().toString());
        bestellung.setGesamtbetrag(gesamtbetrag);
        bestellung.setStatus("OFFEN");

        // Bestellung speichern
        Bestellung gespeicherteBestellung =
                bestellungRepository.save(bestellung);

        // Bestellpositionen erstellen
        for (Warenkorbposition position : positionen) {

            Produkt produkt = position.getProdukt();

            Bestellposition bestellposition = new Bestellposition();
            bestellposition.setBestellung(gespeicherteBestellung);
            bestellposition.setProdukt(produkt);
            bestellposition.setMenge(position.getMenge());
            bestellposition.setEinzelpreis(produkt.getPreis());

            bestellpositionRepository.save(bestellposition);

         // Lagerbestand sicher reduzieren
            int aktualisierteZeilen =
                    produktRepository.lagerbestandReduzierenWennVerfuegbar(
                            produkt.getProduktId(),
                            position.getMenge()
                    );

            // Prüfen, ob die Reduzierung erfolgreich war
            if (aktualisierteZeilen == 0) {
                throw new LagerbestandException(
                        "Nicht genügend Produkte auf Lager: " + produkt.getName()
                );
            }

            // Warenkorbposition entfernen
            warenkorbpositionRepository.delete(position);
        }

        // Bestell-ID zurückgeben
        return gespeicherteBestellung.getBestellungId();
    }


    // Alle Bestellungen eines Benutzers abrufen
    public List<BestellungAntwortDTO> bestellungenAbrufen(String email) {

        // Benutzer anhand der E-Mail-Adresse finden
        Benutzer benutzer = benutzerRepository.findByEmail(email)
                .orElseThrow(() ->
                        new NoSuchElementException("Benutzer nicht gefunden."));

     // Prüfen, ob das Benutzerkonto aktiv ist.
        if (!benutzer.isAktiv()) {
            throw new IllegalArgumentException(
                    "Dein Benutzerkonto ist deaktiviert. Deine Bestellungen können nicht angezeigt werden."
            );
        }
        
        // Alle Bestellungen des Benutzers laden
        List<Bestellung> bestellungen =
                bestellungRepository.findByBenutzer_BenutzerId(
                        benutzer.getBenutzerId());

        // Bestellungen in DTOs umwandeln
        return bestellungen.stream().map(bestellung -> {

            BestellungAntwortDTO dto = new BestellungAntwortDTO();

            dto.setBestellungId(bestellung.getBestellungId());
            dto.setBestelldatum(bestellung.getBestelldatum());
            dto.setGesamtbetrag(bestellung.getGesamtbetrag());
            dto.setStatus(bestellung.getStatus());

            // Positionen der Bestellung laden
            List<BestellpositionAntwortDTO> positionenDTO =
                    bestellpositionRepository
                            .findByBestellung_BestellungId(
                                    bestellung.getBestellungId())
                            .stream()
                            .map(position -> {

                                BestellpositionAntwortDTO positionDTO =
                                        new BestellpositionAntwortDTO();

                                positionDTO.setProduktId(
                                        position.getProdukt().getProduktId());

                                positionDTO.setProduktname(
                                        position.getProdukt().getName());

                                positionDTO.setMenge(position.getMenge());

                                positionDTO.setEinzelpreis(
                                        position.getEinzelpreis());

                                // Gesamtpreis anhand des gespeicherten Einzelpreises berechnen
                                positionDTO.setGesamtpreis(
                                        position.getEinzelpreis().multiply(
                                                BigDecimal.valueOf(
                                                        position.getMenge())));

                                return positionDTO;

                            }).toList();

            dto.setPositionen(positionenDTO);

            return dto;

        }).toList();
    }
    // Alle Bestellungen für die administrative Bestellverwaltung abrufen.
    // Dabei werden zusätzlich die Kundendaten und Bestellpositionen geladen.
    public List<AdminBestellungAntwortDTO> alleBestellungenAbrufen() {

        // Alle Bestellungen aus der Datenbank laden.
        List<Bestellung> bestellungen = bestellungRepository.findAll();

        // Bestellungen in administrative DTOs umwandeln.
        return bestellungen.stream().map(bestellung -> {

            // Neues DTO für die aktuelle Bestellung erstellen.
            AdminBestellungAntwortDTO dto = new AdminBestellungAntwortDTO();

            // Allgemeine Bestelldaten übernehmen.
            dto.setBestellungId(bestellung.getBestellungId());
            dto.setBestelldatum(bestellung.getBestelldatum());
            dto.setGesamtbetrag(bestellung.getGesamtbetrag());
            dto.setStatus(bestellung.getStatus());

            // Kundendaten aus der zugehörigen Bestellung auslesen.
            Benutzer benutzer = bestellung.getBenutzer();

            dto.setBenutzerId(benutzer.getBenutzerId());
            dto.setKundenVorname(benutzer.getVorname());
            dto.setKundenNachname(benutzer.getNachname());
            dto.setKundenEmail(benutzer.getEmail());

            // Alle Positionen der aktuellen Bestellung laden.
            List<BestellpositionAntwortDTO> positionenDTO =
                    bestellpositionRepository
                            .findByBestellung_BestellungId(
                                    bestellung.getBestellungId())
                            .stream()
                            .map(position -> {

                                // DTO für eine einzelne Bestellposition erstellen.
                                BestellpositionAntwortDTO positionDTO =
                                        new BestellpositionAntwortDTO();

                                // Produktinformationen übernehmen.
                                positionDTO.setProduktId(
                                        position.getProdukt().getProduktId());

                                positionDTO.setProduktname(
                                        position.getProdukt().getName());

                                // Bestellte Menge übernehmen.
                                positionDTO.setMenge(position.getMenge());

                                // Gespeicherten Einzelpreis übernehmen.
                                positionDTO.setEinzelpreis(
                                        position.getEinzelpreis());

                                // Gesamtpreis der Position berechnen.
                                positionDTO.setGesamtpreis(
                                        position.getEinzelpreis().multiply(
                                                BigDecimal.valueOf(
                                                        position.getMenge())));

                                return positionDTO;

                            }).toList();

            // Bestellpositionen dem DTO zuweisen.
            dto.setPositionen(positionenDTO);

            return dto;

        }).toList();
    }


    // Bestellstatus einer Bestellung durch einen Administrator ändern.
    @Transactional
    public void bestellstatusAktualisieren(Long bestellungId, String neuerStatus) {

        // Erlaubte Statuswerte für die Bestellverwaltung definieren.
        List<String> erlaubteStatuswerte = List.of(
                "OFFEN",
                "IN_BEARBEITUNG",
                "VERSENDET",
                "STORNIERT"
        );

        // Prüfen, ob der angegebene Status zulässig ist.
        if (!erlaubteStatuswerte.contains(neuerStatus)) {
            throw new IllegalArgumentException(
                    "Ungültiger Bestellstatus: " + neuerStatus);
        }

        // Bestellung anhand ihrer ID aus der Datenbank laden.
        Bestellung bestellung = bestellungRepository.findById(bestellungId)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Bestellung mit ID " + bestellungId
                                        + " wurde nicht gefunden."));

        // Neuen Status setzen.
        bestellung.setStatus(neuerStatus);

        // Aktualisierte Bestellung speichern.
        bestellungRepository.save(bestellung);
    }
}
