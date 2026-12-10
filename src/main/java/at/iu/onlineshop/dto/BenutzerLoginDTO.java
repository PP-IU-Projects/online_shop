package at.iu.onlineshop.dto;

//DTO Klassen legen die Übertragenden Daten fest, Ziel ist es nur die benötigten Daten zu übertragen.

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class BenutzerLoginDTO {

    private String email;
    private String passwort;

    // E-Mail-Adresse abrufen und setzen
    @NotBlank(message = "Die E-Mail-Adresse darf nicht leer sein.")
    @Email(message = "Bitte eine gültige E-Mail-Adresse eingeben.")
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Passwort abrufen und setzen
    @NotBlank(message = "Das Passwort darf nicht leer sein.")
    public String getPasswort() {
        return passwort;
    }

    public void setPasswort(String passwort) {
        this.passwort = passwort;
    }
}