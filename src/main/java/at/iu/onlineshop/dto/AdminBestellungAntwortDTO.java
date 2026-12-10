
package at.iu.onlineshop.dto;

import java.math.BigDecimal;
import java.util.List;

// DTO-Klasse für die administrative Bestellübersicht.
// Sie legt fest, welche Informationen einer Bestellung
// an das React-Frontend übertragen werden.
public class AdminBestellungAntwortDTO {

    // Eindeutige ID der Bestellung.
    private Long bestellungId;

    // Datum und Uhrzeit der Bestellung.
    private String bestelldatum;

    // Gesamtbetrag der Bestellung.
    // BigDecimal wird für Geldbeträge verwendet,
    // um Rundungsungenauigkeiten zu vermeiden.
    private BigDecimal gesamtbetrag;

    // Aktueller Bearbeitungsstatus der Bestellung,
    // beispielsweise OFFEN, BEZAHLT oder VERSENDET.
    private String status;

    // ID des Kunden, der die Bestellung aufgegeben hat.
    private Long benutzerId;

    // Vorname des Kunden.
    private String kundenVorname;

    // Nachname des Kunden.
    private String kundenNachname;

    // E-Mail-Adresse des Kunden.
    private String kundenEmail;

    // Liste aller Produkte und Mengen innerhalb der Bestellung.
    // Dafür wird das bereits vorhandene DTO
    // BestellpositionAntwortDTO wiederverwendet.
    private List<BestellpositionAntwortDTO> positionen;


    // Leerer Konstruktor für die Erstellung des DTOs.
    public AdminBestellungAntwortDTO() {
    }


    // Getter und Setter
    // Sie ermöglichen den Zugriff auf die privaten Attribute.


    // Gibt die Bestell-ID zurück.
    public Long getBestellungId() {
        return bestellungId;
    }

    // Setzt die Bestell-ID.
    public void setBestellungId(Long bestellungId) {
        this.bestellungId = bestellungId;
    }

    // Gibt das Bestelldatum zurück.
    public String getBestelldatum() {
        return bestelldatum;
    }

    // Setzt das Bestelldatum.
    public void setBestelldatum(String bestelldatum) {
        this.bestelldatum = bestelldatum;
    }

    // Gibt den Gesamtbetrag zurück.
    public BigDecimal getGesamtbetrag() {
        return gesamtbetrag;
    }

    // Setzt den Gesamtbetrag.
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

    // Gibt die Kunden-ID zurück.
    public Long getBenutzerId() {
        return benutzerId;
    }

    // Setzt die Kunden-ID.
    public void setBenutzerId(Long benutzerId) {
        this.benutzerId = benutzerId;
    }

    // Gibt den Vornamen des Kunden zurück.
    public String getKundenVorname() {
        return kundenVorname;
    }

    // Setzt den Vornamen des Kunden.
    public void setKundenVorname(String kundenVorname) {
        this.kundenVorname = kundenVorname;
    }

    // Gibt den Nachnamen des Kunden zurück.
    public String getKundenNachname() {
        return kundenNachname;
    }

    // Setzt den Nachnamen des Kunden.
    public void setKundenNachname(String kundenNachname) {
        this.kundenNachname = kundenNachname;
    }

    // Gibt die E-Mail-Adresse des Kunden zurück.
    public String getKundenEmail() {
        return kundenEmail;
    }

    // Setzt die E-Mail-Adresse des Kunden.
    public void setKundenEmail(String kundenEmail) {
        this.kundenEmail = kundenEmail;
    }

    // Gibt die Bestellpositionen zurück.
    public List<BestellpositionAntwortDTO> getPositionen() {
        return positionen;
    }

    // Setzt die Bestellpositionen.
    public void setPositionen(List<BestellpositionAntwortDTO> positionen) {
        this.positionen = positionen;
    }
}
