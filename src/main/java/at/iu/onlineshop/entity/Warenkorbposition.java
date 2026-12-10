package at.iu.onlineshop.entity;

import jakarta.persistence.*;


// @Entity kennzeichnet die Klasse als Datenbank-Entity.
@Entity

// Verkn�pft die Java-Klasse mit der Tabelle WARENKORBPOSITIONEN.
//
// Die Kombination aus warenkorb_id und produkt_id
// muss eindeutig sein. Dadurch kann ein Produkt nicht
// mehrfach als separate Position im selben Warenkorb vorkommen.
@Table(
    name = "WARENKORBPOSITIONEN",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"warenkorb_id", "produkt_id"}
        )
    }
)
public class Warenkorbposition {

    // Primärschlüssel der Tabelle.
    @Id

    // Die Datenbank generiert die Positions-ID automatisch.
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    // Zuordnung zur Datenbankspalte position_id.
    @Column(name = "position_id")
    private Long positionId;


    // Viele Warenkorbpositionen können zu einem Warenkorb gehören.
    //
    // @ManyToOne bildet die n:1-Beziehung ab.
    // @JoinColumn definiert den Fremdschlüssel warenkorb_id.
    @ManyToOne(optional = false)
    @JoinColumn(name = "warenkorb_id", nullable = false)
    private Warenkorb warenkorb;


    // Viele Warenkorbpositionen können dasselbe Produkt enthalten.
    //
    // @ManyToOne bildet die n:1-Beziehung zum Produkt ab.
    // @JoinColumn definiert den Fremdschlüssel produkt_id.
    @ManyToOne(optional = false)
    @JoinColumn(name = "produkt_id", nullable = false)
    private Produkt produkt;


    // Anzahl des Produkts im Warenkorb.
    // Die Menge darf nicht NULL sein.
    @Column(name = "menge", nullable = false)
    private Integer menge;


    // Leerer Konstruktor, der von JPA benötigt wird.
    public Warenkorbposition() {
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

    // Gibt den zugehörigen Warenkorb zurück.
    public Warenkorb getWarenkorb() {
        return warenkorb;
    }

    // Setzt den zugehörigen Warenkorb.
    public void setWarenkorb(Warenkorb warenkorb) {
        this.warenkorb = warenkorb;
    }

    // Gibt das zugehörigen Warenkorb zurück.
    public Produkt getProdukt() {
        return produkt;
    }

    // Setzt das zugehörige Produkt.
    public void setProdukt(Produkt produkt) {
        this.produkt = produkt;
    }

    // Gibt die Anzahl des Produkts zur�ck.
    public Integer getMenge() {
        return menge;
    }

    // Setzt die Anzahl des Produkts.
    public void setMenge(Integer menge) {
        this.menge = menge;
    }
}
