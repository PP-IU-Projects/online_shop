package at.iu.onlineshop.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;


// @Entity kennzeichnet die Klasse als Datenbank-Entity.
@Entity

// Verknüpft die Java-Klasse mit der Tabelle ZAHLUNGEN.
@Table(name = "ZAHLUNGEN")
public class Zahlungen {

    // Primärschlüssel der Tabelle ZAHLUNGEN.
    @Id

    // Die Zahlungs-ID wird automatisch generiert.
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    // Zuordnung zur Datenbankspalte zahlung_id.
    @Column(name = "zahlung_id")
    private Long zahlungId;


    // Jede Zahlung gehört genau zu einer Bestellung.
    // Jede Bestellung hat höchstens eine Zahlung.
    //
    // @OneToOne bildet die 1:1-Beziehung ab.
    // @JoinColumn definiert den Fremdschlüssel bestellung_id.
    // unique = true verhindert mehrere Zahlungen
    // für dieselbe Bestellung.
    @OneToOne(optional = false)
    @JoinColumn(name = "bestellung_id", nullable = false, unique = true)
    private Bestellung bestellung;


    // Betrag der Zahlung.
    // BigDecimal wird für Geldbeträge verwendet,
    // um Rundungsungenauigkeiten zu vermeiden.
    @Column(name = "betrag", nullable = false, precision = 10, scale = 2)
    private BigDecimal betrag;


    // Zahlungsart, beispielsweise Kreditkarte oder PayPal.
    @Column(name = "zahlungsart", nullable = false)
    private String zahlungsart;


    // Status der Zahlung, beispielsweise OFFEN,
    // ERFOLGREICH oder FEHLGESCHLAGEN.
    @Column(name = "zahlungsstatus", nullable = false)
    private String zahlungsstatus;


    // Externe Transaktions-ID des Zahlungsdienstleisters.
    // Dieses Feld ist optional.
    @Column(name = "transaktions_id")
    private String transaktionsId;


    // Leerer Konstruktor, der von JPA benötigt wird.
    public Zahlungen() {
    }


    // Getter und Setter

    // Gibt die Zahlungs-ID zurück.
    public Long getZahlungId() {
        return zahlungId;
    }

    // Setzt die Zahlungs-ID.
    public void setZahlungId(Long zahlungId) {
        this.zahlungId = zahlungId;
    }

    // Gibt die zugehörige Bestellung zurück.
    public Bestellung getBestellung() {
        return bestellung;
    }

    // Setzt die zugehörige Bestellung.
    public void setBestellung(Bestellung bestellung) {
        this.bestellung = bestellung;
    }

    // Gibt den Zahlungsbetrag zurück.
    public BigDecimal getBetrag() {
        return betrag;
    }

    // Setzt den Zahlungsbetrag.
    public void setBetrag(BigDecimal betrag) {
        this.betrag = betrag;
    }

    // Gibt die Zahlungsart zurück.
    public String getZahlungsart() {
        return zahlungsart;
    }

    // Setzt die Zahlungsart.
    public void setZahlungsart(String zahlungsart) {
        this.zahlungsart = zahlungsart;
    }

    // Gibt den Zahlungsstatus zurück.
    public String getZahlungsstatus() {
        return zahlungsstatus;
    }

    // Setzt den Zahlungsstatus.
    public void setZahlungsstatus(String zahlungsstatus) {
        this.zahlungsstatus = zahlungsstatus;
    }

    // Gibt die Transaktions-ID zurück.
    public String getTransaktionsId() {
        return transaktionsId;
    }

    // Setzt die Transaktions-ID.
    public void setTransaktionsId(String transaktionsId) {
        this.transaktionsId = transaktionsId;
    }
}