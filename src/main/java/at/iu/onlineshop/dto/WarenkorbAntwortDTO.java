package at.iu.onlineshop.dto;

import java.math.BigDecimal;
import java.util.List;

//DTO Klassen legen die Übertragenden Daten fest, Ziel ist es nur die benötigten Daten zu übertragen.
//Das DTO bündelt alle Warenkorbpositionen und den Gesamtpreis.

// DTO für die gesamte Warenkorb-Antwort
public class WarenkorbAntwortDTO {

    private Long warenkorbId;
    private List<WarenkorbpositionAntwortDTO> positionen;
    private BigDecimal gesamtpreis;

    public WarenkorbAntwortDTO() {
    }

    public Long getWarenkorbId() {
        return warenkorbId;
    }

    public void setWarenkorbId(Long warenkorbId) {
        this.warenkorbId = warenkorbId;
    }

    public List<WarenkorbpositionAntwortDTO> getPositionen() {
        return positionen;
    }

    public void setPositionen(List<WarenkorbpositionAntwortDTO> positionen) {
        this.positionen = positionen;
    }

    public BigDecimal getGesamtpreis() {
        return gesamtpreis;
    }

    public void setGesamtpreis(BigDecimal gesamtpreis) {
        this.gesamtpreis = gesamtpreis;
    }
}