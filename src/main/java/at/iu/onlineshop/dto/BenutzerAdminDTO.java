package at.iu.onlineshop.dto;

// DTO für die Anzeige und Bearbeitung von Kunden
// im administrativen Bereich des Onlineshops.
public class BenutzerAdminDTO {

    // Eindeutige ID des Kunden.
    private Long benutzerId;

    // Vorname des Kunden.
    private String vorname;

    // Nachname des Kunden.
    private String nachname;

    // E-Mail-Adresse des Kunden.
    private String email;

    // Gibt an, ob das Kundenkonto aktiv ist.
    private boolean aktiv;


    // Getter und Setter für den Zugriff auf die Attribute.

    public Long getBenutzerId() {
        return benutzerId;
    }

    public void setBenutzerId(Long benutzerId) {
        this.benutzerId = benutzerId;
    }

    public String getVorname() {
        return vorname;
    }

    public void setVorname(String vorname) {
        this.vorname = vorname;
    }

    public String getNachname() {
        return nachname;
    }

    public void setNachname(String nachname) {
        this.nachname = nachname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isAktiv() {
        return aktiv;
    }

    public void setAktiv(boolean aktiv) {
        this.aktiv = aktiv;
    }
}