package at.iu.onlineshop.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

//DTO Klassen legen die Übertragenden Daten fest, Ziel ist es nur die benötigten Daten zu übertragen.

public class BenutzerRegistrierungDTO {

    // Vorname darf nicht leer sein
    @NotBlank(message = "Der Vorname darf nicht leer sein.")
    private String vorname;

    // Nachname darf nicht leer sein
    @NotBlank(message = "Der Nachname darf nicht leer sein.")
    private String nachname;

    // E-Mail muss vorhanden sein und ein gültiges Format besitzen
    @NotBlank(message = "Die E-Mail-Adresse darf nicht leer sein.")
    @Email(message = "Bitte eine gültige E-Mail-Adresse eingeben.")
    private String email;

    // Passwort muss mindestens 8 Zeichen enthalten
    @NotBlank(message = "Das Passwort darf nicht leer sein.")
    @Size(min = 8, message = "Das Passwort muss mindestens 8 Zeichen enthalten.")
    private String passwort;

    // Getter und Setter für den Vornamen
    public String getVorname() {
        return vorname;
    }

    public void setVorname(String vorname) {
        this.vorname = vorname;
    }

    // Getter und Setter für den Nachnamen
    public String getNachname() {
        return nachname;
    }

    public void setNachname(String nachname) {
        this.nachname = nachname;
    }

    // Getter und Setter für die E-Mail
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Getter und Setter für das Passwort
    public String getPasswort() {
        return passwort;
    }

    public void setPasswort(String passwort) {
        this.passwort = passwort;
    }
}
