package at.iu.onlineshop.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;


//Info zur Klasse erlaubte Uploads dürfen nur die Formate .jpg und .png haben.
@Service
public class ProduktBildService {

    // Speicherort für die Produktbilder
    @Value("${produktbilder.speicherort:uploads/produkte}")
    private String speicherort;

    // Produktbild prüfen und speichern
    public String bildSpeichern(MultipartFile datei) throws IOException {

        // Prüfen, ob eine Datei ausgewählt wurde
        if (datei == null || datei.isEmpty()) {
            throw new IllegalArgumentException(
                    "Es wurde keine Bilddatei ausgewählt.");
        }

        // Maximale Dateigröße: 5 MB
        if (datei.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Das Bild darf maximal 5 MB groß sein.");
        }

        // Erlaubte Bildformate festlegen
        String contentType = datei.getContentType();

        if (contentType == null ||
                !(contentType.equals("image/jpeg")
                || contentType.equals("image/png"))) {

            throw new IllegalArgumentException(
                    "Erlaubt sind nur JPG-, PNG- und WebP-Bilder.");
        }

        // Dateiinhalt als Byte-Array einlesen
        // Dadurch können die tatsächlichen Datei-Bytes überprüft werden
        byte[] dateiDaten = datei.getBytes();

        // Überprüfung der Dateisignatur (Magic Bytes)
        // Es wird kontrolliert, ob der tatsächliche Dateiinhalt
        // zum vom Client angegebenen MIME-Type passt
        if (!dateitypIstGueltig(dateiDaten, contentType)) {
            throw new IllegalArgumentException(
                    "Der tatsächliche Dateityp stimmt nicht "
                    + "mit dem angegebenen Dateityp überein.");
        }

     // Zusätzliche Prüfung, ob die Datei tatsächlich als Bild dekodiert werden kann
     // Dadurch werden beschädigte oder manipulierte Bilddateien abgelehnt
     if (!bildIstLesbar(dateiDaten)) {
         throw new IllegalArgumentException(
                 "Die hochgeladene Datei ist kein gültiges oder lesbares Bild.");
     }
        
        // Dateiendung anhand des geprüften Dateityps festlegen
        String dateiendung;

        switch (contentType) {
            case "image/jpeg" -> dateiendung = ".jpg";
            case "image/png" -> dateiendung = ".png";
            default -> throw new IllegalArgumentException(
                    "Ungültiges Bildformat.");
        }

        // Eindeutigen Dateinamen erzeugen
        // Der ursprüngliche Dateiname des Benutzers wird nicht verwendet
        String dateiname = UUID.randomUUID() + dateiendung;

        // Speicherordner festlegen
        Path ordner = Paths.get(speicherort);

        // Ordner erstellen, falls er noch nicht existiert
        Files.createDirectories(ordner);

        // Vollständigen Speicherpfad erstellen
        Path ziel = ordner.resolve(dateiname);

        // Bilddatei speichern
        // Gespeichert werden die zuvor geprüften Datei-Bytes
        Files.write(ziel, dateiDaten);

        // Relativen Bildpfad zurückgeben
        return "/uploads/produkte/" + dateiname;
    }

    // Altes Produktbild löschen
    public void bildLoeschen(String bildUrl) throws IOException {

        // Prüfen, ob eine Bild-URL vorhanden ist
        if (bildUrl == null || bildUrl.isBlank()) {
            return;
        }

        // Nur Bilder aus unserem Upload-Ordner berücksichtigen
        if (!bildUrl.startsWith("/uploads/produkte/")) {
            return;
        }

        // Dateinamen aus der URL extrahieren
        String dateiname = bildUrl.substring(
                "/uploads/produkte/".length()
        );

        // Speicherordner in einen absoluten und normalisierten Pfad umwandeln
        Path basisOrdner = Paths.get(speicherort)
                .toAbsolutePath()
                .normalize();

        // Zieldatei aus dem Basisordner und Dateinamen erstellen
        Path datei = basisOrdner
                .resolve(dateiname)
                .normalize();

        // Sicherheitsprüfung:
        // Die Datei darf nur innerhalb des Upload-Ordners liegen.
        // Dadurch werden Zugriffe auf andere Verzeichnisse verhindert.
        if (!datei.startsWith(basisOrdner)) {
            return;
        }

        // Datei löschen, falls sie existiert
        Files.deleteIfExists(datei);
    }

    /**
     * Prüft anhand der Dateisignatur (Magic Bytes), ob der tatsächliche
     * Dateiinhalt zum angegebenen MIME-Type passt.
     *
     * Der vom Client übermittelte MIME-Type allein ist nicht
     * vertrauenswürdig, da er manipuliert werden kann.
     *
     * @param daten Inhalt der hochgeladenen Datei
     * @param contentType vom Client übermittelter MIME-Type
     * @return true, wenn die Dateisignatur zum MIME-Type passt
     */
    private boolean dateitypIstGueltig(byte[] daten, String contentType) {

        // JPEG-Dateien beginnen mit den Bytes FF D8 FF
        // Diese Signatur wird verwendet, um JPEG-Dateien zu erkennen
        if ("image/jpeg".equals(contentType)) {
            return daten.length >= 3
                    && (daten[0] & 0xFF) == 0xFF
                    && (daten[1] & 0xFF) == 0xD8
                    && (daten[2] & 0xFF) == 0xFF;
        }

        // PNG-Dateien besitzen eine feste 8-Byte-Signatur
        // Damit kann überprüft werden, ob die Datei tatsächlich ein PNG ist
        if ("image/png".equals(contentType)) {
            return daten.length >= 8
                    && (daten[0] & 0xFF) == 0x89
                    && daten[1] == 0x50
                    && daten[2] == 0x4E
                    && daten[3] == 0x47
                    && daten[4] == 0x0D
                    && daten[5] == 0x0A
                    && daten[6] == 0x1A
                    && daten[7] == 0x0A;
        }

        // WEBP-Dateien enthalten am Anfang die Kennung RIFF
        // und an Position 8 die Kennung WEBP
        if ("image/webp".equals(contentType)) {
            return daten.length >= 12
                    && daten[0] == 'R'
                    && daten[1] == 'I'
                    && daten[2] == 'F'
                    && daten[3] == 'F'
                    && daten[8] == 'W'
                    && daten[9] == 'E'
                    && daten[10] == 'B'
                    && daten[11] == 'P';
        }

        // Alle nicht unterstützten Dateitypen werden abgelehnt
        return false;
    }
    /**
     * Prüft, ob die hochgeladene Datei tatsächlich als Bild dekodiert werden kann.
     *
     * Die Dateisignatur allein reicht nicht aus, da eine manipulierte oder
     * beschädigte Datei trotzdem die richtigen Magic Bytes besitzen könnte.
     *
     * ImageIO versucht deshalb, die Datei als Bild einzulesen.
     *
     * @param daten Inhalt der hochgeladenen Datei
     * @return true, wenn die Datei als Bild gelesen werden kann
     */
    private boolean bildIstLesbar(byte[] daten) throws IOException {

        // Byte-Array als Eingabestream für ImageIO bereitstellen
        ByteArrayInputStream eingabe =
                new ByteArrayInputStream(daten);

        // Versuchen, die Datei als Bild zu dekodieren
        BufferedImage bild = ImageIO.read(eingabe);

        // ImageIO gibt null zurück, wenn kein unterstütztes Bild erkannt wird
        return bild != null;
    }

}