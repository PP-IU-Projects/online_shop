
function Datenschutz() {
  return (
    <div className="datenschutz-container">
      <h1>Datenschutzerklärung</h1>

      <p>
        Der Schutz personenbezogener Daten ist ein wichtiges Anliegen.
        Diese Datenschutzerklärung informiert darüber, welche
        personenbezogenen Daten im Rahmen der Nutzung des Onlineshops
        verarbeitet werden.
      </p>

      <h2>1. Verantwortlicher</h2>

      <p>
        Verantwortlich für die Datenverarbeitung im Rahmen dieses
        Onlineshops ist:
      </p>

      <p>
        <strong>Betreiber des Onlineshops</strong>
        <br />
        [Name des Betreibers]
        <br />
        [Adresse]
        <br />
        [E-Mail-Adresse]
      </p>

      <h2>2. Verarbeitung personenbezogener Daten</h2>

      <p>
        Im Rahmen der Nutzung des Onlineshops können personenbezogene
        Daten verarbeitet werden. Dazu gehören insbesondere:
      </p>

      <ul>
        <li>Vorname und Nachname</li>
        <li>E-Mail-Adresse</li>
        <li>Passwort in verschlüsselter bzw. gehashter Form</li>
        <li>Informationen zum Warenkorb</li>
        <li>Bestellinformationen und Bestellhistorie</li>
      </ul>

      <h2>3. Registrierung und Benutzerkonto</h2>

      <p>
        Bei der Registrierung werden Vorname, Nachname, E-Mail-Adresse
        und Passwort erhoben. Diese Daten werden zur Erstellung und
        Verwaltung des Benutzerkontos sowie zur Authentifizierung
        verwendet.
      </p>

      <p>
        Passwörter werden nicht im Klartext gespeichert, sondern
        mittels eines Hash-Verfahrens geschützt.
      </p>

      <h2>4. Anmeldung und Authentifizierung</h2>

      <p>
        Für die Anmeldung wird die E-Mail-Adresse in Verbindung mit
        dem Passwort verwendet. Nach erfolgreicher Anmeldung wird
        ein JWT-Token zur Authentifizierung bei geschützten
        Funktionen des Onlineshops verwendet.
      </p>

      <h2>5. Warenkorb und Bestellungen</h2>

      <p>
        Bei der Nutzung des Warenkorbs werden Informationen über
        ausgewählte Produkte und deren Mengen verarbeitet.
      </p>

      <p>
        Im Rahmen einer Bestellung werden bestellbezogene Daten
        gespeichert, um die Bestellung zu erstellen, zu verwalten
        und dem Benutzer seine Bestellhistorie zur Verfügung zu stellen.
      </p>

      <h2>6. Speicherung der Daten</h2>

      <p>
        Die Daten werden im Rahmen des Projekts in einer
        SQLite-Datenbank gespeichert. Die Speicherung erfolgt
        ausschließlich zur Bereitstellung der Funktionen des
        Onlineshops.
      </p>

      <h2>7. Datensicherheit</h2>

      <p>
        Der Onlineshop verwendet Sicherheitsmaßnahmen zum Schutz
        personenbezogener Daten. Dazu gehören unter anderem die
        Passwort-Hashing-Funktion, eine JWT-basierte Authentifizierung
        und eine rollenbasierte Zugriffskontrolle.
      </p>

      <h2>8. Rechte betroffener Personen</h2>

      <p>
        Betroffene Personen haben im Rahmen der geltenden
        Datenschutzbestimmungen insbesondere das Recht auf:
      </p>

      <ul>
        <li>Auskunft über gespeicherte personenbezogene Daten</li>
        <li>Berichtigung unrichtiger Daten</li>
        <li>Löschung personenbezogener Daten</li>
        <li>Einschränkung der Verarbeitung</li>
        <li>Widerspruch gegen bestimmte Verarbeitungen</li>
      </ul>

      <h2>9. Kontakt bei Datenschutzfragen</h2>

      <p>
        Bei Fragen zur Verarbeitung personenbezogener Daten oder
        zur Wahrnehmung von Datenschutzrechten kann der Betreiber
        des Onlineshops kontaktiert werden.
      </p>

      <p>
        E-Mail: [Kontakt-E-Mail-Adresse]
      </p>

      <h2>10. Hinweis</h2>

      <p>
        Diese Datenschutzerklärung wurde im Rahmen eines
        Studienprojekts erstellt und beschreibt die grundlegenden
        Datenverarbeitungsprozesse des Onlineshops. Für einen
        produktiven Einsatz ist eine individuelle rechtliche
        Überprüfung und Ergänzung erforderlich.
      </p>
    </div>
  )
}

export default Datenschutz
