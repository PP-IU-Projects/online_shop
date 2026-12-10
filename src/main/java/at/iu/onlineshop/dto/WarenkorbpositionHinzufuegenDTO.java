package at.iu.onlineshop.dto;

//DTO Klassen legen die Übertragenden Daten fest, Ziel ist es nur die benötigten Daten zu übertragen.

// DTO für das Hinzufügen eines Produkts zum Warenkorb
public class WarenkorbpositionHinzufuegenDTO {

    // ID des gewünschten Produkts
    private Long produktId;

    // Gewünschte Produktmenge
    private Integer menge;

    public WarenkorbpositionHinzufuegenDTO() {
    }

    public Long getProduktId() {
        return produktId;
    }

    public void setProduktId(Long produktId) {
        this.produktId = produktId;
    }

    public Integer getMenge() {
        return menge;
    }

    public void setMenge(Integer menge) {
        this.menge = menge;
    }
}