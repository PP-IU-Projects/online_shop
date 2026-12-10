package at.iu.onlineshop.dto;

import java.math.BigDecimal;

//DTO Klassen legen die Übertragenden Daten fest, Ziel ist es nur die benötigten Daten zu übertragen.

public class BestellpositionAntwortDTO {

    private Long produktId;
    private String produktname;
    private Integer menge;
    private BigDecimal einzelpreis;
    private BigDecimal gesamtpreis;

    public BestellpositionAntwortDTO() {
    }

    public Long getProduktId() {
        return produktId;
    }

    public void setProduktId(Long produktId) {
        this.produktId = produktId;
    }

    public String getProduktname() {
        return produktname;
    }

    public void setProduktname(String produktname) {
        this.produktname = produktname;
    }

    public Integer getMenge() {
        return menge;
    }

    public void setMenge(Integer menge) {
        this.menge = menge;
    }

    public BigDecimal getEinzelpreis() {
        return einzelpreis;
    }

    public void setEinzelpreis(BigDecimal einzelpreis) {
        this.einzelpreis = einzelpreis;
    }

    public BigDecimal getGesamtpreis() {
        return gesamtpreis;
    }

    public void setGesamtpreis(BigDecimal gesamtpreis) {
        this.gesamtpreis = gesamtpreis;
    }
}
