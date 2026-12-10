package at.iu.onlineshop.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import at.iu.onlineshop.entity.Benutzer;
import at.iu.onlineshop.repository.BenutzerRepository;

@Configuration
public class AdminInitializer {

    @Value("${admin.email}")
    private String adminEmail;

    @Value("${admin.password}")
    private String adminPassword;

    @Bean
    public CommandLineRunner adminAnlegen(
            BenutzerRepository benutzerRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            // Pruefen, ob der Administrator bereits existiert
            if (!benutzerRepository.existsByEmail(adminEmail)) {

                Benutzer admin = new Benutzer();

                admin.setVorname("System");
                admin.setNachname("Administrator");
                admin.setEmail(adminEmail);

                // Passwort mit BCrypt verschluesseln
                admin.setPasswortHash(
                    passwordEncoder.encode(adminPassword)
                );

                // Administratorrolle vergeben
                admin.setRolle("ADMIN");

                // Administrator in der Datenbank speichern
                benutzerRepository.save(admin);

                System.out.println("Administrator wurde angelegt.");

            } else {

                System.out.println("Administrator ist bereits vorhanden.");
            }
        };
    }
}