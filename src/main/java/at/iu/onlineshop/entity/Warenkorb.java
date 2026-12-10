package at.iu.onlineshop.entity;

import jakarta.persistence.*;


// @Entity kennzeichnet die Klasse als Datenbank-Entity.
@Entity

// Verknüpft die Java-Klasse mit der Tabelle WARENKORB.
@Table(name = "WARENKORB")
public class Warenkorb {

    // Primärschlüssel der Tabelle WARENKORB.
    @Id

    // Die Datenbank generiert die ID automatisch.
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    // Zuordnung zur Datenbankspalte warenkorb_id.
    @Column(name = "warenkorb_id")
    private Long warenkorbId;


    // Jeder Warenkorb gehört genau einem Benutzer.
    // Jeder Benutzer kann höchstens einen Warenkorb besitzen.
    //
    // @OneToOne bildet die 1:1-Beziehung zwischen
    // Warenkorb und Benutzer ab.
    //
    // @JoinColumn legt fest, dass benutzer_id
    // der Fremdschlüssel in der Tabelle WARENKORB ist.
    @OneToOne(optional = false)
    @JoinColumn(name = "benutzer_id", nullable = false, unique = true)
    private Benutzer benutzer;


    // Leerer Konstruktor, der von JPA benötigt wird.
    public Warenkorb() {
    }


    // Getter und Setter

    // Gibt die Warenkorb-ID zurück.
    public Long getWarenkorbId() {
        return warenkorbId;
    }

    // Setzt die Warenkorb-ID.
    public void setWarenkorbId(Long warenkorbId) {
        this.warenkorbId = warenkorbId;
    }

    // Gibt den Benutzer zurück, dem der Warenkorb gehört.
    public Benutzer getBenutzer() {
        return benutzer;
    }

    // Setzt den Benutzer des Warenkorbs.
    public void setBenutzer(Benutzer benutzer) {
        this.benutzer = benutzer;
    }
}
