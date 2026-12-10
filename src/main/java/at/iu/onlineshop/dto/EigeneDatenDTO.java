package at.iu.onlineshop.dto;

// DTO für die Bearbeitung der eigenen Kundendaten
public class EigeneDatenDTO {

    private String vorname;
    private String nachname;
    private String email;

    // Vorname abrufen
    public String getVorname() {
        return vorname;
    }

    // Vorname setzen
    public void setVorname(String vorname) {
        this.vorname = vorname;
    }

    // Nachname abrufen
    public String getNachname() {
        return nachname;
    }

    // Nachname setzen
    public void setNachname(String nachname) {
        this.nachname = nachname;
    }

    // E-Mail abrufen
    public String getEmail() {
        return email;
    }

    // E-Mail setzen
    public void setEmail(String email) {
        this.email = email;
    }
}