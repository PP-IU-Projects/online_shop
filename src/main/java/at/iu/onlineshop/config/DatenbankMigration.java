package at.iu.onlineshop.config;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.sql.DataSource;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Diese Klasse führt beim Start der Anwendung
// notwendige Datenbankmigrationen aus.
@Component
public class DatenbankMigration implements CommandLineRunner {

    private final DataSource dataSource;

    // Übergibt die Datenbankverbindung von Spring Boot.
    public DatenbankMigration(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Wird beim Start der Spring-Boot-Anwendung ausgeführt.
    @Override
    public void run(String... args) throws Exception {

        try (Connection verbindung = dataSource.getConnection();
             Statement statement = verbindung.createStatement()) {

            // Prüft, ob die Spalte "aktiv" bereits existiert.
            boolean spalteVorhanden = false;

            try (ResultSet ergebnis =
                    statement.executeQuery("PRAGMA table_info(BENUTZER)")) {

                while (ergebnis.next()) {
                    if ("aktiv".equalsIgnoreCase(
                            ergebnis.getString("name"))) {
                        spalteVorhanden = true;
                        break;
                    }
                }
            }

            // Ergänzt die Spalte nur, wenn sie noch fehlt.
            if (!spalteVorhanden) {
                statement.executeUpdate(
                    "ALTER TABLE BENUTZER " +
                    "ADD COLUMN aktiv BOOLEAN NOT NULL DEFAULT 1"
                );

                System.out.println(
                    "Datenbankmigration: Spalte aktiv wurde ergänzt."
                );
            }
        }
    }
}