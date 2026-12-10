package at.iu.onlineshop.dto;

//DTO Klassen legen die Übertragenden Daten fest, Ziel ist es nur die benötigten Daten zu übertragen.

public class BenutzerLoginAntwortDTO {

    private Long benutzerId;
    private String vorname;
    private String nachname;
    private String email;
    private String rolle;
    private String token;
    
    // Benutzer-ID abrufen
    public Long getBenutzerId() {
        return benutzerId;
    }

    public void setBenutzerId(Long benutzerId) {
        this.benutzerId = benutzerId;
    }

    // Vorname abrufen
    public String getVorname() {
        return vorname;
    }

    public void setVorname(String vorname) {
        this.vorname = vorname;
    }

    // Nachname abrufen
    public String getNachname() {
        return nachname;
    }

    public void setNachname(String nachname) {
        this.nachname = nachname;
    }

    // E-Mail abrufen
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Rolle abrufen
    public String getRolle() {
        return rolle;
    }

    public void setRolle(String rolle) {
        this.rolle = rolle;
    }
    
    //Token Get und Setter
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}