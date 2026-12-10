package at.iu.onlineshop.entity;

// Importiert die JPA-Annotationen f�r die Verbindung
// zwischen Java-Klassen und Datenbanktabellen.
import jakarta.persistence.*;


// @Entity kennzeichnet diese Klasse als Datenbank-Entity.
// JPA kann dadurch Objekte dieser Klasse in der Datenbank speichern.
@Entity

// Legt fest, dass diese Klasse der Tabelle BENUTZER zugeordnet wird.
@Table(name = "BENUTZER")
public class Benutzer {

    // @Id kennzeichnet das Feld als Prim�rschl�ssel.
    @Id

    // Die ID wird beim Einf�gen eines neuen Benutzers
    // automatisch von der Datenbank generiert.
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    // Verknüpft das Java-Feld mit der Datenbankspalte benutzer_id.
    @Column(name = "benutzer_id")
    private Long benutzerId;


    // Vorname des Benutzers.
    // nullable = false bedeutet, dass kein NULL-Wert erlaubt ist.
    @Column(name = "vorname", nullable = false)
    private String vorname;


    // Nachname des Benutzers.
    @Column(name = "nachname", nullable = false)
    private String nachname;


    // E-Mail-Adresse des Benutzers.
    // unique = true stellt sicher, dass jede E-Mail nur einmal vorkommt.
    @Column(name = "email", nullable = false, unique = true)
    private String email;


    // Das Passwort wird aus Sicherheitsgr�nden
    // nicht im Klartext, sondern als Hash gespeichert.
    @Column(name = "passwort_hash", nullable = false)
    private String passwortHash;


    // Rolle des Benutzers, beispielsweise KUNDE oder ADMIN.
    @Column(name = "rolle", nullable = false)
    private String rolle;
 // Gibt an, ob das Benutzerkonto aktiv ist.
 // Ein aktiver Benutzer kann sich anmelden und den Shop nutzen.
 // Deaktivierte Benutzer können sich nicht mehr anmelden.
 // Neue Benutzerkonten sind standardmäßig aktiv.
 @Column(name = "aktiv", nullable = false)
 private boolean aktiv = true;
  
    // Leerer Standardkonstruktor.
    // JPA ben�tigt diesen, um Objekte der Klasse erzeugen zu k�nnen.
    public Benutzer() {
    }


    // Getter und Setter erm�glichen den Zugriff
    // auf die privaten Attribute der Klasse.

    // Gibt die Benutzer-ID zur�ck.
    public Long getBenutzerId() {
        return benutzerId;
    }

    // Setzt die Benutzer-ID.
    public void setBenutzerId(Long benutzerId) {
        this.benutzerId = benutzerId;
    }

    // Gibt den Vornamen zur�ck.
    public String getVorname() {
        return vorname;
    }

    // Setzt den Vornamen.
    public void setVorname(String vorname) {
        this.vorname = vorname;
    }

    // Gibt den Nachnamen zur�ck.
    public String getNachname() {
        return nachname;
    }

    // Setzt den Nachnamen.
    public void setNachname(String nachname) {
        this.nachname = nachname;
    }

    // Gibt die E-Mail-Adresse zur�ck.
    public String getEmail() {
        return email;
    }

    // Setzt die E-Mail-Adresse.
    public void setEmail(String email) {
        this.email = email;
    }

    // Gibt den Passwort-Hash zur�ck.
    public String getPasswortHash() {
        return passwortHash;
    }

    // Setzt den Passwort-Hash.
    public void setPasswortHash(String passwortHash) {
        this.passwortHash = passwortHash;
    }

    // Gibt die Benutzerrolle zur�ck.
    public String getRolle() {
        return rolle;
    }

    // Setzt die Benutzerrolle.
    public void setRolle(String rolle) {
        this.rolle = rolle;
    }
 // Gibt zurück, ob das Benutzerkonto aktiv ist.
    public boolean isAktiv() {
        return aktiv;
    }

    // Legt fest, ob das Benutzerkonto aktiv oder deaktiviert ist.
    public void setAktiv(boolean aktiv) {
        this.aktiv = aktiv;
    }
}

