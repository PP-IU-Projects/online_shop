package at.iu.onlineshop.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;


// @Entity kennzeichnet die Klasse als Datenbank-Entity.
@Entity

// Verknüpft die Java-Klasse mit der Tabelle BESTELLUNG.
@Table(name = "BESTELLUNG")
public class Bestellung {

    // Primärschlüssel der Tabelle BESTELLUNG.
    @Id

    // Die Bestell-ID wird automatisch von der Datenbank generiert.
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    // Zuordnung zur Datenbankspalte bestellung_id.
    @Column(name = "bestellung_id")
    private Long bestellungId;


    // Ein Benutzer kann mehrere Bestellungen aufgeben.
    // Jede Bestellung gehört jedoch genau einem Benutzer.
    //
    // @ManyToOne bildet diese n:1-Beziehung ab.
    // @JoinColumn definiert den Fremdschlüssel benutzer_id.
    @ManyToOne(optional = false)
    @JoinColumn(name = "benutzer_id", nullable = false)
    private Benutzer benutzer;


    // Datum und Uhrzeit, an denen die Bestellung aufgegeben wurde.
    // Das Datum wird entsprechend deinem SQL-Schema als TEXT gespeichert.
    @Column(name = "bestelldatum", nullable = false)
    private String bestelldatum;


    // Gesamtbetrag der Bestellung.
    // BigDecimal wird für Geldbeträge verwendet,
    // um Rundungsungenauigkeiten zu vermeiden.
    @Column(name = "gesamtbetrag", nullable = false, precision = 10, scale = 2)
    private BigDecimal gesamtbetrag;


    // Status der Bestellung, beispielsweise OFFEN,
    // BEZAHLT, VERSENDET oder STORNIERT.
    @Column(name = "status", nullable = false)
    private String status;


    // Leerer Konstruktor, der von JPA benötigt wird.
    public Bestellung() {
    }


    // Getter und Setter

    // Gibt die Bestell-ID zurück.
    public Long getBestellungId() {
        return bestellungId;
    }

    // Setzt die Bestell-ID.
    public void setBestellungId(Long bestellungId) {
        this.bestellungId = bestellungId;
    }

    // Gibt den Benutzer zurück, der die Bestellung aufgegeben hat.
    public Benutzer getBenutzer() {
        return benutzer;
    }

    // Setzt den Benutzer der Bestellung.
    public void setBenutzer(Benutzer benutzer) {
        this.benutzer = benutzer;
    }

    // Gibt das Bestelldatum zurück.
    public String getBestelldatum() {
        return bestelldatum;
    }

    // Setzt das Bestelldatum.
    public void setBestelldatum(String bestelldatum) {
        this.bestelldatum = bestelldatum;
    }

    // Gibt den Gesamtbetrag der Bestellung zurück.
    public BigDecimal getGesamtbetrag() {
        return gesamtbetrag;
    }

    // Setzt den Gesamtbetrag der Bestellung.
    public void setGesamtbetrag(BigDecimal gesamtbetrag) {
        this.gesamtbetrag = gesamtbetrag;
    }

    // Gibt den Bestellstatus zurück.
    public String getStatus() {
        return status;
    }

    // Setzt den Bestellstatus.
    public void setStatus(String status) {
        this.status = status;
    }
}