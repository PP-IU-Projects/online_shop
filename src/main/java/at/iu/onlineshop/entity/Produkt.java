package at.iu.onlineshop.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;


// @Entity kennzeichnet die Klasse als Datenbank-Entity.
@Entity

// Verknüpft die Java-Klasse mit der Tabelle PRODUKT.
@Table(name = "PRODUKT")
public class Produkt {

    // Primärschlüssel der Tabelle PRODUKT.
    @Id

    // Die ID wird automatisch von SQLite generiert.
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    // Zuordnung zur Datenbankspalte produkt_id.
    @Column(name = "produkt_id")
    private Long produktId;


    // Name des Produkts.
    // Pflichtfeld.
    @Column(name = "name", nullable = false)
    private String name;


    // Beschreibung des Produkts.
    // Dieses Feld ist optional.
    @Column(name = "beschreibung")
    private String beschreibung;


    // Preis des Produkts.
    // BigDecimal eignet sich für Geldbeträge,
    // da es genauer als float oder double rechnet.
    @Column(name = "preis", nullable = false, precision = 10, scale = 2)
    private BigDecimal preis;


    // Anzahl der aktuell verfügbaren Produkte auf Lager.
    @Column(name = "lagerbestand", nullable = false)
    private Integer lagerbestand;


    // Gibt an, ob das Produkt im Onlineshop aktiv ist.
    // Standardwert true bedeutet, dass es aktiv ist.
    @Column(name = "aktiv", nullable = false)
    private Boolean aktiv = true;
    
    // Speicherpfad des Produktbildes.
    // Das Bild selbst wird im Dateisystem gespeichert.
    @Column(name = "bild_url")
    private String bildUrl;


    // Viele Produkte können zu einer Kategorie gehören.
    // Jedes Produkt gehört aber genau einer Kategorie.
    //
    // @ManyToOne bildet diese n:1-Beziehung ab.
    // Die JoinColumn gibt an, welche Datenbankspalte
    // den Fremdschlüssel zur Kategorie enthält.
    @ManyToOne(optional = false)
    @JoinColumn(name = "kategorie_id", nullable = false)
    private Kategorie kategorie;


    // Leerer Konstruktor, der von JPA ben�tigt wird.
    public Produkt() {
    }


    // Getter und Setter

    // Gibt die Produkt-ID zurück.
    public Long getProduktId() {
        return produktId;
    }

    // Setzt die Produkt-ID.
    public void setProduktId(Long produktId) {
        this.produktId = produktId;
    }

    // Gibt den Produktnamen zurück.
    public String getName() {
        return name;
    }

    // Setzt den Produktnamen.
    public void setName(String name) {
        this.name = name;
    }

    // Gibt die Produktbeschreibung zurück.
    public String getBeschreibung() {
        return beschreibung;
    }

    // Setzt die Produktbeschreibung.
    public void setBeschreibung(String beschreibung) {
        this.beschreibung = beschreibung;
    }

    // Gibt den Produktpreis zurück.
    public BigDecimal getPreis() {
        return preis;
    }

    // Setzt den Produktpreis.
    public void setPreis(BigDecimal preis) {
        this.preis = preis;
    }

    // Gibt den Lagerbestand zurück.
    public Integer getLagerbestand() {
        return lagerbestand;
    }

    // Setzt den Lagerbestand.
    public void setLagerbestand(Integer lagerbestand) {
        this.lagerbestand = lagerbestand;
    }

    // Gibt zur�ck, ob das Produkt aktiv ist.
    public Boolean getAktiv() {
        return aktiv;
    }

    // Setzt den Aktiv-Status des Produkts.
    public void setAktiv(Boolean aktiv) {
        this.aktiv = aktiv;
    }

    // Gibt die zugeh�rige Kategorie zurück.
    public Kategorie getKategorie() {
        return kategorie;
    }

    // Setzt die Kategorie des Produkts.
    public void setKategorie(Kategorie kategorie) {
        this.kategorie = kategorie;
    }
    
 // Gibt den Speicherpfad des Produktbildes zurück.
    public String getBildUrl() {
        return bildUrl;
    }

    // Setzt den Speicherpfad des Produktbildes.
    public void setBildUrl(String bildUrl) {
        this.bildUrl = bildUrl;
    }
}
