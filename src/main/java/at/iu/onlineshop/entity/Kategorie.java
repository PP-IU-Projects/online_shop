package at.iu.onlineshop.entity;

import jakarta.persistence.*;


// @Entity kennzeichnet die Klasse als Datenbank-Entity.
@Entity

// Verknüpft die Java-Klasse mit der Tabelle KATEGORIE.
@Table(name = "KATEGORIE")
public class Kategorie {

    // Primärschlüssel der Tabelle KATEGORIE.
    @Id

    // Die Datenbank generiert die ID automatisch.
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    // Zuordnung zur Datenbankspalte kategorie_id.
    @Column(name = "kategorie_id")
    private Long kategorieId;


    // Bezeichnung der Produktkategorie.
    // Pflichtfeld, darf also nicht NULL sein.
    @Column(name = "bezeichnung", nullable = false)
    private String bezeichnung;


    // Optionale Beschreibung der Kategorie.
    // Da nullable nicht auf false gesetzt ist,
    // darf dieses Feld in der Datenbank NULL sein.
    @Column(name = "beschreibung")
    private String beschreibung;


    // Leerer Konstruktor, der von JPA benötigt wird.
    public Kategorie() {
    }


    // Getter und Setter

    // Gibt die Kategorie-ID zurück.
    public Long getKategorieId() {
        return kategorieId;
    }

    // Setzt die Kategorie-ID.
    public void setKategorieId(Long kategorieId) {
        this.kategorieId = kategorieId;
    }

    // Gibt die Bezeichnung zurück.
    public String getBezeichnung() {
        return bezeichnung;
    }

    // Setzt die Bezeichnung.
    public void setBezeichnung(String bezeichnung) {
        this.bezeichnung = bezeichnung;
    }

    // Gibt die Beschreibung zurück.
    public String getBeschreibung() {
        return beschreibung;
    }

    // Setzt die Beschreibung.
    public void setBeschreibung(String beschreibung) {
        this.beschreibung = beschreibung;
    }
}
