package at.iu.onlineshop.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;


// @Entity kennzeichnet die Klasse als Datenbank-Entity.
@Entity

// Verknüpft die Java-Klasse mit der Tabelle BESTELLPOSITION.
@Table(name = "BESTELLPOSITION")
public class Bestellposition {

    // Primärschlüssel der Tabelle BESTELLPOSITION.
    @Id

    // Die Positions-ID wird automatisch generiert.
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    // Zuordnung zur Datenbankspalte position_id.
    @Column(name = "position_id")
    private Long positionId;


    // Viele Bestellpositionen können zu einer Bestellung gehören.
    //
    // @ManyToOne bildet die n:1-Beziehung ab.
    // @JoinColumn definiert den Fremdschlüssel bestellung_id.
    @ManyToOne(optional = false)
    @JoinColumn(name = "bestellung_id", nullable = false)
    private Bestellung bestellung;


    // Viele Bestellpositionen können dasselbe Produkt enthalten.
    //
    // @ManyToOne bildet die n:1-Beziehung zum Produkt ab.
    // @JoinColumn definiert den Fremdschlüssel produkt_id.
    @ManyToOne(optional = false)
    @JoinColumn(name = "produkt_id", nullable = false)
    private Produkt produkt;


    // Anzahl des bestellten Produkts.
    // Das Feld darf nicht NULL sein.
    @Column(name = "menge", nullable = false)
    private Integer menge;


    // Einzelpreis des Produkts zum Zeitpunkt der Bestellung.
    //
    // BigDecimal eignet sich für Geldbeträge,
    // da es Rundungsungenauigkeiten vermeidet.
    //
    // Der Preis wird hier gespeichert, damit spätere
    // Preisänderungen am Produkt alte Bestellungen nicht verändern.
    @Column(name = "einzelpreis", nullable = false, precision = 10, scale = 2)
    private BigDecimal einzelpreis;


    // Leerer Konstruktor, der von JPA benötigt wird.
    public Bestellposition() {
    }


    // Getter und Setter

    // Gibt die Positions-ID zurück.
    public Long getPositionId() {
        return positionId;
    }

    // Setzt die Positions-ID.
    public void setPositionId(Long positionId) {
        this.positionId = positionId;
    }

    // Gibt die zugehörige Bestellung zurück.
    public Bestellung getBestellung() {
        return bestellung;
    }

    // Setzt die zugehörige Bestellung.
    public void setBestellung(Bestellung bestellung) {
        this.bestellung = bestellung;
    }

    // Gibt das bestellte Produkt zurück.
    public Produkt getProdukt() {
        return produkt;
    }

    // Setzt das bestellte Produkt.
    public void setProdukt(Produkt produkt) {
        this.produkt = produkt;
    }

    // Gibt die bestellte Menge zurück.
    public Integer getMenge() {
        return menge;
    }

    // Setzt die bestellte Menge.
    public void setMenge(Integer menge) {
        this.menge = menge;
    }

    // Gibt den gespeicherten Einzelpreis zurück.
    public BigDecimal getEinzelpreis() {
        return einzelpreis;
    }

    // Setzt den Einzelpreis.
    public void setEinzelpreis(BigDecimal einzelpreis) {
        this.einzelpreis = einzelpreis;
    }
}