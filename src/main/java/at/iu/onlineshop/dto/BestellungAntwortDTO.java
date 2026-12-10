package at.iu.onlineshop.dto;

import java.math.BigDecimal;
import java.util.List;

//DTO Klassen legen die Übertragenden Daten fest, Ziel ist es nur die benötigten Daten zu übertragen.
// BestellpositionAntwortDTO beschreibt ein einzelnes Produkt innerhalb einer Bestellung.
//BestellungAntwortDTO beschreibt die gesamte Bestellung und enthält eine Liste ihrer Positionen.

public class BestellungAntwortDTO {

    private Long bestellungId;
    private String bestelldatum;
    private BigDecimal gesamtbetrag;
    private String status;
    private List<BestellpositionAntwortDTO> positionen;

    public BestellungAntwortDTO() {
    }

    public Long getBestellungId() {
        return bestellungId;
    }

    public void setBestellungId(Long bestellungId) {
        this.bestellungId = bestellungId;
    }

    public String getBestelldatum() {
        return bestelldatum;
    }

    public void setBestelldatum(String bestelldatum) {
        this.bestelldatum = bestelldatum;
    }

    public BigDecimal getGesamtbetrag() {
        return gesamtbetrag;
    }

    public void setGesamtbetrag(BigDecimal gesamtbetrag) {
        this.gesamtbetrag = gesamtbetrag;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<BestellpositionAntwortDTO> getPositionen() {
        return positionen;
    }

    public void setPositionen(List<BestellpositionAntwortDTO> positionen) {
        this.positionen = positionen;
    }
}
