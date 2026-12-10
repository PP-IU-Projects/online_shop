-- =====================================================
-- Datenbankschema f�r den IU-Onlineshop
-- Datenbank: SQLite
-- Beschreibung: Erstellung der relationalen Tabellen
-- =====================================================

-- =====================================================
-- Tabelle BENUTZER:
-- Speichert die Benutzerdaten und Benutzerrollen.
-- Die benutzer_id wird automatisch generiert.
-- Die E-Mail-Adresse muss eindeutig sein.
-- Das Feld aktiv steuert, ob ein Benutzerkonto genutzt
-- werden kann. Neue Benutzer sind standardmäßig aktiv.
-- =====================================================

CREATE TABLE IF NOT EXISTS BENUTZER (
    benutzer_id INTEGER PRIMARY KEY AUTOINCREMENT,
    vorname TEXT NOT NULL,
    nachname TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    passwort_hash TEXT NOT NULL,
    rolle TEXT NOT NULL,
    aktiv BOOLEAN NOT NULL DEFAULT 1
);

-- =====================================================
-- Tabelle KATEGORIE
-- Speichert die Produktkategorien des Onlineshops.
-- =====================================================

CREATE TABLE IF NOT EXISTS KATEGORIE (
    kategorie_id INTEGER PRIMARY KEY AUTOINCREMENT,
    bezeichnung TEXT NOT NULL,
    beschreibung TEXT
);

-- =====================================================
-- Tabelle PRODUKT
-- Speichert die Produkte des Onlineshops.
-- Jedes Produkt gehört zu einer Kategorie.
-- =====================================================

CREATE TABLE IF NOT EXISTS PRODUKT (
    produkt_id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    beschreibung TEXT,
    preis DECIMAL(10,2) NOT NULL,
    lagerbestand INTEGER NOT NULL,
    aktiv BOOLEAN NOT NULL DEFAULT 1,
    bild_url TEXT,
    kategorie_id INTEGER NOT NULL,
    FOREIGN KEY (kategorie_id) REFERENCES KATEGORIE(kategorie_id)
);

-- =====================================================
-- Tabelle WARENKORB
-- Speichert den aktiven Warenkorb eines Benutzers.
-- Jeder Benutzer besitzt höchstens einen Warenkorb.
-- =====================================================

CREATE TABLE IF NOT EXISTS WARENKORB (
    warenkorb_id INTEGER PRIMARY KEY AUTOINCREMENT,
    benutzer_id INTEGER NOT NULL UNIQUE,
    FOREIGN KEY (benutzer_id) REFERENCES BENUTZER(benutzer_id)
);


-- =====================================================
-- Tabelle WARENKORBPOSITIONEN
-- Verknüpft Warenkörbe mit Produkten.
-- Speichert die jeweilige Stückzahl.
-- =====================================================

CREATE TABLE IF NOT EXISTS WARENKORBPOSITIONEN (
    position_id INTEGER PRIMARY KEY AUTOINCREMENT,
    warenkorb_id INTEGER NOT NULL,
    produkt_id INTEGER NOT NULL,
    menge INTEGER NOT NULL,
    UNIQUE (warenkorb_id, produkt_id),
    FOREIGN KEY (warenkorb_id) REFERENCES WARENKORB(warenkorb_id),
    FOREIGN KEY (produkt_id) REFERENCES PRODUKT(produkt_id)
);

-- =====================================================
-- Tabelle BESTELLUNG
-- Speichert die Bestellungen der Benutzer.
-- Jede Bestellung gehört genau einem Benutzer.
-- =====================================================

CREATE TABLE IF NOT EXISTS BESTELLUNG (
    bestellung_id INTEGER PRIMARY KEY AUTOINCREMENT,
    benutzer_id INTEGER NOT NULL,
    bestelldatum TEXT NOT NULL,
    gesamtbetrag DECIMAL(10,2) NOT NULL,
    status TEXT NOT NULL,
    FOREIGN KEY (benutzer_id) REFERENCES BENUTZER(benutzer_id)
);

-- =====================================================
-- Tabelle BESTELLPOSITION
-- Speichert die einzelnen Positionen einer Bestellung.
-- Der Einzelpreis wird zum Bestellzeitpunkt gespeichert.
-- =====================================================

CREATE TABLE IF NOT EXISTS BESTELLPOSITION (
    position_id INTEGER PRIMARY KEY AUTOINCREMENT,
    bestellung_id INTEGER NOT NULL,
    produkt_id INTEGER NOT NULL,
    menge INTEGER NOT NULL,
    einzelpreis DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (bestellung_id) REFERENCES BESTELLUNG(bestellung_id),
    FOREIGN KEY (produkt_id) REFERENCES PRODUKT(produkt_id)
);

-- =====================================================
-- Tabelle ZAHLUNGEN
-- Speichert Zahlungsinformationen zu Bestellungen.
-- Jede Bestellung hat höchstens eine Zahlung.
-- =====================================================

CREATE TABLE IF NOT EXISTS ZAHLUNGEN (
    zahlung_id INTEGER PRIMARY KEY AUTOINCREMENT,
    bestellung_id INTEGER NOT NULL UNIQUE,
    betrag DECIMAL(10,2) NOT NULL,
    zahlungsart TEXT NOT NULL,
    zahlungsstatus TEXT NOT NULL,
    transaktions_id TEXT,
    FOREIGN KEY (bestellung_id) REFERENCES BESTELLUNG(bestellung_id)
);

