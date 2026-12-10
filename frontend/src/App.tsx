import { useState, useEffect } from 'react'
import {
  anmelden,
  abmelden,
  registrieren,
  type LoginAntwort,
  type RegistrierungsDaten
} from './api/authService'
import {
  produkteAbrufen,
  produktErstellen,
  produktAktualisieren,
  type Produkt
} from './api/produktService'

import {
  produktHinzufuegen,
  warenkorbAbrufen,
  mengeAendern,
  produktEntfernen,
  type Warenkorb
} from './api/warenkorbService'
import {
  bestellungErstellen,
  bestellungenAbrufen,
  adminBestellungenAbrufen,
  adminBestellstatusAendern,
  type Bestellung,
type AdminBestellung
} from './api/bestellungService'
import './App.css'
import { produktBildHochladen } from './api/produktService'
import {
  kategorienAbrufen,
  kategorieAktualisieren,
  kategorieErstellen,
  type Kategorie
} from './api/kategorieService'

import {
  kundenAbrufen,
  kundenDatenAendern,
  kundenStatusAendern,
  kundenAnonymisieren,
  eigeneDatenAendern,
  type BenutzerAdmin,
  type EigeneDaten
} from './api/benutzerService'
import Datenschutz from './Datenschutz'


function App() {
  const [email, setEmail] = useState('')
  const [passwort, setPasswort] = useState('')
  const [benutzer, setBenutzer] = useState<LoginAntwort | null>(null)
  // Formular für die eigenen Kundendaten.
  const [eigeneDatenFormular, setEigeneDatenFormular] =
    useState<EigeneDaten>({
      vorname: '',
      nachname: '',
      email: ''
    })

  // Rückmeldungen beim Ändern der eigenen Kundendaten.
  const [eigeneDatenMeldung, setEigeneDatenMeldung] = useState('')
  const [eigeneDatenFehler, setEigeneDatenFehler] = useState('')
  const [eigeneDatenLaden, setEigeneDatenLaden] = useState(false)
  const [produkte, setProdukte] = useState<Produkt[]>([])
  const [warenkorb, setWarenkorb] = useState<Warenkorb | null>(null)
  const [bestellungen, setBestellungen] = useState<Bestellung[]>([])
  const [fehler, setFehler] = useState('')
  const [meldung, setMeldung] = useState('')
  const [laden, setLaden] = useState(false)
  const [bestellMeldung, setBestellMeldung] = useState('')
  const [bestellungLaeuft, setBestellungLaeuft] = useState(false)
  const [loginFensterOffen, setLoginFensterOffen] = useState(false)
  // Aktiver Bereich der Shop-Navigation
const [aktiverBereich, setAktiverBereich] = useState<
 'shop' | 'warenkorb' | 'bestellungen' | 'meine-daten' |
  'admin' | 'admin-bestellungen' | 'datenschutz'
>('shop')
// Gespeicherte Kundendaten für die Verwaltung im Admin-Bereich.
const [kunden, setKunden] = useState<BenutzerAdmin[]>([])
// Alle Bestellungen für die administrative Verwaltung.
const [adminBestellungen, setAdminBestellungen] =
  useState<AdminBestellung[]>([])
// Zwischengespeicherte Statusänderungen der Bestellungen.
const [adminStatusEntwuerfe, setAdminStatusEntwuerfe] =
  useState<Record<number, string>>({})
// Fehlermeldung für die administrative Bestellverwaltung.
const [adminBestellFehler, setAdminBestellFehler] = useState('')

// Rückmeldung nach einer Statusänderung.
const [adminBestellMeldung, setAdminBestellMeldung] = useState('')

// Ladezustand der administrativen Bestellungen.
const [adminBestellungenWirdGeladen, setAdminBestellungenWirdGeladen] =
  useState(false)
// Ausgewählter Kunde im Admin-Dropdown.
const [ausgewaehlterKundeId, setAusgewaehlterKundeId] =
  useState<number | null>(null)
// ID des Kunden, der gerade bearbeitet wird.
const [bearbeiteterKunde, setBearbeiteterKunde] = useState<number | null>(null)

// Zwischengespeicherte Kundendaten für die Bearbeitung.
const [kundenFormular, setKundenFormular] = useState<BenutzerAdmin | null>(null)

  // Registrierung
const [registrierungsModus, setRegistrierungsModus] = useState(false)
const [vorname, setVorname] = useState('')
const [nachname, setNachname] = useState('')
const [passwortBestaetigen, setPasswortBestaetigen] = useState('')
// Kategorien für die Produktverwaltung
const [kategorien, setKategorien] = useState<Kategorie[]>([])
// Ausgewählte Kategorie im Shop
const [ausgewaehlteKategorie, setAusgewaehlteKategorie] =
  useState<number | null>(null)
// Produktsuche
const [suchbegriff, setSuchbegriff] = useState('')

// Sortierung der Produkte
const [sortierung, setSortierung] = useState('name-asc')
// Ausgewählte Kategorie für die Admin-Bearbeitung
const [bearbeiteteKategorieId, setBearbeiteteKategorieId] =
  useState<number | null>(null)
const [kategorieBearbeitung, setKategorieBearbeitung] = useState<
  Record<number, { bezeichnung: string; beschreibung: string }>
>({})
const [neueKategorie, setNeueKategorie] = useState('')
const [neueKategorieBeschreibung, setNeueKategorieBeschreibung] = useState('')

// Formular für neue Produkte
const [produktName, setProduktName] = useState('')
const [produktBeschreibung, setProduktBeschreibung] = useState('')
const [produktPreis, setProduktPreis] = useState('')
const [produktLagerbestand, setProduktLagerbestand] = useState('')
const [produktKategorieId, setProduktKategorieId] = useState('')

const [produktKategorieAuswahl, setProduktKategorieAuswahl] = useState<Record<number, string>>({})
const [produktLagerbestandAuswahl, setProduktLagerbestandAuswahl] = useState<Record<number, number>>({})
// Formularwerte für die Bearbeitung bestehender Produkte.
const [produktBearbeitung, setProduktBearbeitung] = useState<Record<number, { name: string; beschreibung: string; preis: number; lagerbestand: number; kategorieId: number }>>({})
const [bearbeitetesProduktId, setBearbeitetesProduktId] = useState<number | null>(null)

// Aktuell ausgewähltes Produkt für die Detailansicht
const [ausgewaehltesProdukt, setAusgewaehltesProdukt] =
  useState<Produkt | null>(null)
// Ausgewählte Produktmenge in der Detailansicht
const [produktDetailMenge, setProduktDetailMenge] = useState(1)

// Benutzer abmelden
function abmeldenAusfuehren() {
  abmelden();

  setBenutzer(null);
  setWarenkorb(null);
  setBestellungen([]);
  setAktiverBereich('shop');
  setEmail('');
  setPasswort('');
  setMeldung('');
  setBestellMeldung('');
  setFehler('');

  // Rückmeldungen aus dem Bereich „Meine Daten“ zurücksetzen.
  setEigeneDatenMeldung('');
  setEigeneDatenFehler('');
}

// Kunden für die administrative Verwaltung laden.
async function kundenLaden() {
  try {
    // Kundendaten vom Backend abrufen.
    const daten = await kundenAbrufen()

    // Kundenliste im Frontend speichern.
    setKunden(daten)

  } catch (error) {
    setFehler(
      error instanceof Error
        ? error.message
        : 'Kunden konnten nicht geladen werden.'
    )
  }
}
// Alle Bestellungen für den Admin-Bereich laden.
async function adminBestellungenLaden() {
  // Ladezustand aktivieren und alte Fehlermeldungen zurücksetzen.
setAdminBestellungenWirdGeladen(true)
  setAdminBestellFehler('')

  try {
    // Alle Bestellungen vom Backend abrufen.
    const daten = await adminBestellungenAbrufen()

    // Bestellungen im Frontend speichern.
    setAdminBestellungen(daten)
  } catch (error) {
    // Fehlermeldung anzeigen, falls das Laden fehlschlägt.
    setAdminBestellFehler(
      error instanceof Error
        ? error.message
        : 'Bestellungen konnten nicht geladen werden.'
    )
  } finally {
    // Ladezustand immer beenden.
setAdminBestellungenWirdGeladen(false)
  }
}

// Status einer Bestellung ändern.
async function adminBestellstatusAendernAusfuehren(
  bestellungId: number,
  status: string
) {
  // Alte Meldungen zurücksetzen.
  setAdminBestellFehler('')
  setAdminBestellMeldung('')

  try {
    // Neuen Status an das Backend übermitteln.
    await adminBestellstatusAendern(bestellungId, status)

    // Bestellliste nach der Änderung neu laden.
    await adminBestellungenLaden()

    // Den lokalen Statusentwurf nach erfolgreicher Speicherung entfernen.
    setAdminStatusEntwuerfe((vorherigeStatus) => {
      // Vorhandene Entwürfe kopieren, damit der React-State unverändert bleibt.
      const neueStatusEntwuerfe = { ...vorherigeStatus }

      // Den gerade gespeicherten Entwurf aus der Kopie löschen.
      delete neueStatusEntwuerfe[bestellungId]

      // Aktualisierte Entwürfe zurückgeben.
      return neueStatusEntwuerfe
    })

    // Erfolgsmeldung anzeigen.
    setAdminBestellMeldung(
      `Status der Bestellung Nr. ${bestellungId} wurde aktualisiert.`
    )
  } catch (error) {
    // Fehlermeldung anzeigen, falls die Änderung fehlschlägt.
    setAdminBestellFehler(
      error instanceof Error
        ? error.message
        : 'Bestellstatus konnte nicht geändert werden.'
    )
  }
}
// Kundenkonto anonymisieren.
async function kundeAnonymisieren(benutzerId: number) {
  const bestaetigung = window.confirm(
    'Möchtest du dieses Kundenkonto wirklich anonymisieren? ' +
    'Diese Aktion kann nicht rückgängig gemacht werden.'
  )

  if (!bestaetigung) return

  try {
    await kundenAnonymisieren(benutzerId)

    await kundenLaden()

    setMeldung('Kundenkonto wurde erfolgreich anonymisiert.')
    setFehler('')
  } catch (error) {
    setFehler(
      error instanceof Error
        ? error.message
        : 'Kundenkonto konnte nicht anonymisiert werden.'
    )
  }
}
  // Produkte beim Öffnen der Shop-Seite laden
useEffect(() => {
  async function produkteLaden() {
    try {
      const daten = await produkteAbrufen()
      setProdukte(daten)

      const kategorieDaten = await kategorienAbrufen()
      setKategorien(kategorieDaten)
    } catch (error) {
      setFehler(
        error instanceof Error
          ? error.message
          : 'Produkte konnten nicht geladen werden.'
      )
    }
  }

  produkteLaden()
}, [])

  // Anmeldung und Laden der Produkte und des Warenkorbs
async function loginAbsenden(event: React.FormEvent<HTMLFormElement>) {
  event.preventDefault()
  setFehler('')
  setEigeneDatenMeldung('')
  setEigeneDatenFehler('')
  setLaden(true)

    try {
      const daten = await anmelden({ email, passwort })
      setBenutzer(daten)
      // Eigene Kundendaten für das Formular übernehmen.
      setEigeneDatenFormular({
        vorname: daten.vorname,
        nachname: daten.nachname,
        email: daten.email
      })
console.log('Angemeldete Benutzerrolle:', daten.rolle)
      setLoginFensterOffen(false) 

      const produktDaten = await produkteAbrufen()
      setProdukte(produktDaten)

    // Kategorien für alle angemeldeten Benutzer laden.
const kategorieDaten = await kategorienAbrufen()
setKategorien(kategorieDaten)

// Kundendaten nur für Administratoren laden.
if (daten.rolle === 'ADMIN') {
  await kundenLaden()
}
      const warenkorbDaten = await warenkorbAbrufen()
      setWarenkorb(warenkorbDaten)

      const bestellDaten = await bestellungenAbrufen()
      setBestellungen(bestellDaten)

    } catch (error) {
      setFehler(
        error instanceof Error
          ? error.message
          : 'Ein Fehler ist aufgetreten.'
      )
    } finally {
      setLaden(false)
    }
  }

// Neuen Kunden registrieren
async function registrierungAbsenden(
  event: React.FormEvent<HTMLFormElement>
) {
  event.preventDefault();

  setFehler('');
  setMeldung('');

  // Passwörter vergleichen
  if (passwort !== passwortBestaetigen) {
    setFehler('Die Passwörter stimmen nicht überein.');
    return;
  }

  try {
    const daten: RegistrierungsDaten = {
      vorname,
      nachname,
      email,
      passwort
    };

    await registrieren(daten);

    setMeldung('Registrierung erfolgreich! Du kannst dich jetzt anmelden.');

    // Registrierungsformular zurücksetzen
    setVorname('');
    setNachname('');
    setPasswort('');
    setPasswortBestaetigen('');

    // Zur Anmeldung wechseln
    setRegistrierungsModus(false);

  } catch (error) {
    setFehler(
      error instanceof Error
        ? error.message
        : 'Registrierung fehlgeschlagen.'
    );
  }
}

// Produktbild als Administrator hochladen
async function bildHochladen(
  produktId: number,
  datei: File
) {
  try {
    await produktBildHochladen(produktId, datei)

    const daten = await produkteAbrufen()
    setProdukte(daten)

    setMeldung('Produktbild wurde erfolgreich hochgeladen.')
    setFehler('')
  } catch (error) {
    setFehler(
      error instanceof Error
        ? error.message
        : 'Bild konnte nicht hochgeladen werden.'
    )
  }
}

// Neues Produkt anlegen
async function neuesProduktAnlegen(
  event: React.FormEvent<HTMLFormElement>
) {
  event.preventDefault()
  setFehler('')
  setMeldung('')

  try {
    await produktErstellen({
      name: produktName,
      beschreibung: produktBeschreibung,
      preis: Number(produktPreis),
      lagerbestand: Number(produktLagerbestand),
      aktiv: true,
      kategorie: {
        kategorieId: Number(produktKategorieId),
        bezeichnung: '',
        beschreibung: ''
      }
    })

    const daten = await produkteAbrufen()
    setProdukte(daten)

    setProduktName('')
    setProduktBeschreibung('')
    setProduktPreis('')
    setProduktLagerbestand('')
    setProduktKategorieId('')

    setMeldung('Produkt wurde erfolgreich angelegt.')
  } catch (error) {
    setFehler(
      error instanceof Error
        ? error.message
        : 'Produkt konnte nicht angelegt werden.'
    )
  }
}

// Produktbearbeitung öffnen
function produktBearbeitungStarten(produkt: Produkt) {
  setBearbeitetesProduktId(produkt.produktId)
  setProduktBearbeitung({
    ...produktBearbeitung,
    [produkt.produktId]: {
      name: produkt.name,
      beschreibung: produkt.beschreibung,
      preis: produkt.preis,
      lagerbestand: produkt.lagerbestand,
      kategorieId: produkt.kategorie.kategorieId
    }
  })
}

// Änderungen an einem bestehenden Produkt speichern
async function produktBearbeitungSpeichern(produkt: Produkt) {
  try {
    const daten = produktBearbeitung[produkt.produktId]
    if (!daten) return
    const kategorie = kategorien.find(k => k.kategorieId === daten.kategorieId)
    if (!kategorie) throw new Error('Kategorie nicht gefunden.')

    await produktAktualisieren(produkt.produktId, {
      name: daten.name,
      beschreibung: daten.beschreibung,
      preis: daten.preis,
      lagerbestand: daten.lagerbestand,
      aktiv: produkt.aktiv,
      kategorie
    })
    const aktualisierteProdukte = await produkteAbrufen()
    setProdukte(aktualisierteProdukte)
    setBearbeitetesProduktId(null)
    setMeldung('Produkt erfolgreich aktualisiert.')
    setFehler('')
  } catch (error) {
    setFehler(error instanceof Error ? error.message : 'Produkt konnte nicht aktualisiert werden.')
  }
}

// Produkt aktivieren oder deaktivieren
async function produktStatusAendern(produkt: Produkt) {
  try {
    await produktAktualisieren(produkt.produktId, {
      name: produkt.name,
      beschreibung: produkt.beschreibung,
      preis: produkt.preis,
      lagerbestand: produkt.lagerbestand,
      aktiv: !produkt.aktiv,
      kategorie: produkt.kategorie
    })
    const aktualisierteProdukte = await produkteAbrufen()
    setProdukte(aktualisierteProdukte)
    setMeldung(produkt.aktiv ? 'Produkt wurde deaktiviert.' : 'Produkt wurde aktiviert.')
    setFehler('')
  } catch (error) {
    setFehler(error instanceof Error ? error.message : 'Produktstatus konnte nicht geändert werden.')
  }
}

// Kategorie eines bestehenden Produkts ändern
async function produktKategorieSpeichern(produkt: Produkt) {
  try {
    const neueKategorieId = produktKategorieAuswahl[produkt.produktId]

    if (!neueKategorieId) {
      return
    }

    const kategorie = kategorien.find(
      (k) => k.kategorieId === Number(neueKategorieId)
    )

    if (!kategorie) {
      throw new Error('Kategorie nicht gefunden.')
    }

    await produktAktualisieren(produkt.produktId, {
      name: produkt.name,
      beschreibung: produkt.beschreibung,
      preis: produkt.preis,
      lagerbestand: produkt.lagerbestand,
      aktiv: produkt.aktiv,
      kategorie: kategorie
    })

    const aktualisierteProdukte = await produkteAbrufen()
    setProdukte(aktualisierteProdukte)
    setMeldung('Produktkategorie erfolgreich geändert.')
  } catch (error) {
    setFehler('Kategorie konnte nicht geändert werden.')
  }
}
// Lagerbestand eines bestehenden Produkts ändern
async function produktLagerbestandSpeichern(produkt: Produkt) {
  try {
    const neuerLagerbestand =
      produktLagerbestandAuswahl[produkt.produktId]

    if (neuerLagerbestand === undefined) {
      return
    }

    await produktAktualisieren(produkt.produktId, {
      name: produkt.name,
      beschreibung: produkt.beschreibung,
      preis: produkt.preis,
      lagerbestand: neuerLagerbestand,
      aktiv: produkt.aktiv,
      kategorie: produkt.kategorie
    })

    const aktualisierteProdukte = await produkteAbrufen()
    setProdukte(aktualisierteProdukte)

    setProduktLagerbestandAuswahl({
      ...produktLagerbestandAuswahl,
      [produkt.produktId]: aktualisierteProdukte.find(
        (p) => p.produktId === produkt.produktId
      )?.lagerbestand ?? neuerLagerbestand
    })

    setMeldung('Lagerbestand erfolgreich geändert.')
    setFehler('')
  } catch (error) {
    setFehler('Lagerbestand konnte nicht geändert werden.')
  }
}
// Kategorie bearbeiten und speichern
async function kategorieSpeichern(kategorieId: number) {
  try {
    const daten = kategorieBearbeitung[kategorieId]

    if (!daten) {
      return
    }

    await kategorieAktualisieren(kategorieId, {
      bezeichnung: daten.bezeichnung,
      beschreibung: daten.beschreibung
    })

    const aktualisierteKategorien = await kategorienAbrufen()
    setKategorien(aktualisierteKategorien)

    setMeldung('Kategorie erfolgreich aktualisiert.')
    setFehler('')
  } catch (error) {
    setFehler('Kategorie konnte nicht aktualisiert werden.')
  }
}

// Neue Kategorie anlegen
async function neueKategorieAnlegen(
  event: React.FormEvent<HTMLFormElement>
) {
  event.preventDefault()
  setFehler('')
  setMeldung('')

  try {
    await kategorieErstellen({
      bezeichnung: neueKategorie,
      beschreibung: neueKategorieBeschreibung
    })

    const aktualisierteKategorien = await kategorienAbrufen()
    setKategorien(aktualisierteKategorien)
    setNeueKategorie('')
    setNeueKategorieBeschreibung('')

    setMeldung('Kategorie erfolgreich angelegt.')
  } catch (error) {
    setFehler(
      error instanceof Error
        ? error.message
        : 'Kategorie konnte nicht angelegt werden.'
    )
  }
}

  // Produkt zum Warenkorb hinzufügen
 async function inWarenkorb(
  produktId: number,
  menge: number = 1
) {
    setFehler('')
    setMeldung('')
    setBestellMeldung('')

    try {
await produktHinzufuegen(produktId, menge)

      const warenkorbDaten = await warenkorbAbrufen()
      setWarenkorb(warenkorbDaten)

      setMeldung('Produkt wurde zum Warenkorb hinzugefügt.')
    } catch (error) {
      setFehler(
        error instanceof Error
          ? error.message
          : 'Produkt konnte nicht hinzugefügt werden.'
      )
    }
  }

  // Menge eines Produkts ändern
  async function warenkorbMengeAendern(
    produktId: number,
    neueMenge: number
  ) {
    try {
      if (neueMenge < 1) {
        await produktEntfernen(produktId)
      } else {
        await mengeAendern(produktId, neueMenge)
      }

      const daten = await warenkorbAbrufen()
      setWarenkorb(daten)
      setFehler('')
      setMeldung('Warenkorb wurde aktualisiert.')
    } catch (error) {
      setFehler(
        error instanceof Error
          ? error.message
          : 'Warenkorb konnte nicht aktualisiert werden.'
      )
    }
  }

  // Produkt vollständig aus dem Warenkorb entfernen
  async function ausWarenkorbEntfernen(produktId: number) {
    try {
      await produktEntfernen(produktId)

      const daten = await warenkorbAbrufen()
      setWarenkorb(daten)
      setFehler('')
      setMeldung('Produkt wurde entfernt.')
    } catch (error) {
      setFehler(
        error instanceof Error
          ? error.message
          : 'Produkt konnte nicht entfernt werden.'
      )
    }
  }

  // Bestellung aufgeben
  async function jetztBestellen() {
    setFehler('')
    setBestellMeldung('')
    setBestellungLaeuft(true)

    try {
      const bestellungId = await bestellungErstellen()

  // Produkte nach erfolgreicher Bestellung neu laden
    const produktDaten = await produkteAbrufen();
    setProdukte(produktDaten);

// Auch die geöffnete Produktdetailseite aktualisieren
if (ausgewaehltesProdukt) {
  const aktualisiertesProdukt = produktDaten.find(
    (produkt) =>
      produkt.produktId === ausgewaehltesProdukt.produktId
  );

  if (aktualisiertesProdukt) {
    setAusgewaehltesProdukt(aktualisiertesProdukt);
  }
}

      // Warenkorb nach erfolgreicher Bestellung neu laden
      const daten = await warenkorbAbrufen()
      setWarenkorb(daten)

      const bestellDaten = await bestellungenAbrufen()
      setBestellungen(bestellDaten)

      setBestellMeldung(
        `Bestellung Nr. ${bestellungId} wurde erfolgreich erstellt.`
      )
    } catch (error) {
      setFehler(
        error instanceof Error
          ? error.message
          : 'Bestellung konnte nicht erstellt werden.'
      )
   } finally {
      setBestellungLaeuft(false)
    }
  }

  // Eigene Kundendaten speichern.
async function eigeneDatenSpeichern(
  event: React.FormEvent<HTMLFormElement>
) {
  event.preventDefault()

  setEigeneDatenFehler('')
  setEigeneDatenMeldung('')
  setEigeneDatenLaden(true)

  try {
    // Daten an das Backend übermitteln.
    const aktualisierteDaten = await eigeneDatenAendern(
      eigeneDatenFormular
    )

    // Aktualisierte Daten im Frontend übernehmen.
    setBenutzer((aktuellerBenutzer) => aktuellerBenutzer ? {
      ...aktuellerBenutzer,
      vorname: aktualisierteDaten.vorname,
      nachname: aktualisierteDaten.nachname,
      email: aktualisierteDaten.email
    } : null)

    setEigeneDatenFormular({
      vorname: aktualisierteDaten.vorname,
      nachname: aktualisierteDaten.nachname,
      email: aktualisierteDaten.email
    })

    setEigeneDatenMeldung(
      'Deine Kundendaten wurden erfolgreich aktualisiert.'
    )
  } catch (error) {
    setEigeneDatenFehler(
      error instanceof Error
        ? error.message
        : 'Deine Kundendaten konnten nicht gespeichert werden.'
    )
  } finally {
    setEigeneDatenLaden(false)
  }
}

// Produkte anhand der Kategorie und des Suchbegriffs filtern
const gefilterteProdukte = produkte
  .filter((produkt) => {
    const passtZumStatus = benutzer?.rolle === 'ADMIN' && aktiverBereich === 'admin'
      ? true
      : produkt.aktiv

    const passtZurKategorie =
      ausgewaehlteKategorie === null ||
      produkt.kategorie.kategorieId === ausgewaehlteKategorie

    const suchtext = suchbegriff.toLowerCase()

    const passtZurSuche =
      produkt.name.toLowerCase().includes(suchtext) ||
      produkt.beschreibung.toLowerCase().includes(suchtext) ||
      produkt.kategorie.bezeichnung.toLowerCase().includes(suchtext)

    return passtZumStatus && passtZurKategorie && passtZurSuche
  })
  .sort((a, b) => {
    switch (sortierung) {
      case 'name-asc':
        return a.name.localeCompare(b.name)

      case 'name-desc':
        return b.name.localeCompare(a.name)

      case 'preis-asc':
        return a.preis - b.preis

      case 'preis-desc':
        return b.preis - a.preis

      default:
        return 0
    }
  })

  return (
    <div className="shop">
     <header className="header">
  <div className="logo">OnlineShop</div>

  <div className="header-user">
    {benutzer ? (
      <>
        <span>Angemeldet: {benutzer.vorname}</span>

        <button
          type="button"
          className="logout-button"
          onClick={abmeldenAusfuehren}
        >
          Abmelden
        </button>
      </>
    ) : (
      <button
        type="button"
        className="login-button"
        onClick={() => setLoginFensterOffen(true)}
      >
        Anmelden
      </button>
    )}
  </div>
</header>
<nav className="main-navigation">
 {benutzer && (
  <button
    className={aktiverBereich === 'shop' ? 'active' : ''}
    onClick={() => setAktiverBereich('shop')}
  >
    Shop
  </button>
)}

  {benutzer && (
    <>
      <button
        className={aktiverBereich === 'warenkorb' ? 'active' : ''}
        onClick={() => setAktiverBereich('warenkorb')}
      >
        Warenkorb
      </button>

      <button
        className={aktiverBereich === 'bestellungen' ? 'active' : ''}
        onClick={() => setAktiverBereich('bestellungen')}
      >
        Meine Bestellungen
      </button>

      <button
        className={aktiverBereich === 'meine-daten' ? 'active' : ''}
        onClick={() => setAktiverBereich('meine-daten')}
      >
        Meine Daten
      </button>
    </>
  )}

 {benutzer?.rolle === 'ADMIN' && (
  <button
    className={aktiverBereich === 'admin' ? 'active' : ''}
    onClick={() => {
      setEigeneDatenMeldung('');
      setEigeneDatenFehler('');
      setAktiverBereich('admin');
    }}
  >
    Admin-Bereich
  </button>
)}

{/* Bestellverwaltung ist nur für Administratoren sichtbar. */}
{benutzer?.rolle === 'ADMIN' && (
  <button
    className={aktiverBereich === 'admin-bestellungen' ? 'active' : ''}
    onClick={() => {
      // Alte Meldungen zurücksetzen.
      setAdminBestellFehler('');
      setAdminBestellMeldung('');

      // Bestellverwaltung öffnen.
      setAktiverBereich('admin-bestellungen');

      // Alle Bestellungen vom Backend laden.
      adminBestellungenLaden();
    }}
  >
    Bestellverwaltung
  </button>
)}
</nav>
      <main>
 
{aktiverBereich === 'datenschutz' && (
  <Datenschutz />
)}

{!benutzer && loginFensterOffen && (
  <div className="modal-overlay">
    <section className="login-modal">
      <button
        type="button"
        className="modal-close"
        onClick={() => {
          setLoginFensterOffen(false);
          setRegistrierungsModus(false);
          setFehler('');
        }}
      >
        ×
      </button>

      {registrierungsModus ? (
        <>
          <h2>Konto erstellen</h2>
          <p>Registriere dich als neuer Kunde.</p>

          <form
            onSubmit={registrierungAbsenden}
            className="login-form"
          >
            <label htmlFor="vorname">Vorname</label>
            <input
              id="vorname"
              type="text"
              value={vorname}
              onChange={(event) => setVorname(event.target.value)}
              required
            />

            <label htmlFor="nachname">Nachname</label>
            <input
              id="nachname"
              type="text"
              value={nachname}
              onChange={(event) => setNachname(event.target.value)}
              required
            />

            <label htmlFor="registrierung-email">E-Mail-Adresse</label>
            <input
              id="registrierung-email"
              type="email"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              required
            />

            <label htmlFor="registrierung-passwort">Passwort</label>
            <input
              id="registrierung-passwort"
              type="password"
              value={passwort}
              onChange={(event) => setPasswort(event.target.value)}
              minLength={8}
              required
            />

            <label htmlFor="passwort-bestaetigen">
              Passwort wiederholen
            </label>
            <input
              id="passwort-bestaetigen"
              type="password"
              value={passwortBestaetigen}
              onChange={(event) =>
                setPasswortBestaetigen(event.target.value)
              }
              minLength={8}
              required
            />

            <button type="submit" className="login-submit">
              Konto erstellen
            </button>

            {fehler && <p className="error">{fehler}</p>}
          </form>

          <p>
            Bereits ein Konto?{' '}
            <button
              type="button"
              onClick={() => {
                setRegistrierungsModus(false);
                setFehler('');
              }}
            >
              Anmelden
            </button>
          </p>
        </>
      ) : (
        <>
          <h2>Anmelden</h2>
          <p>Bitte melde dich mit deinen Zugangsdaten an.</p>

          <form onSubmit={loginAbsenden} className="login-form">
            <label htmlFor="email">E-Mail-Adresse</label>
            <input
              id="email"
              type="email"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              required
            />

            <label htmlFor="passwort">Passwort</label>
            <input
              id="passwort"
              type="password"
              value={passwort}
              onChange={(event) => setPasswort(event.target.value)}
              required
            />

            <button
              type="submit"
              className="login-submit"
              disabled={laden}
            >
              {laden ? 'Anmeldung läuft ...' : 'Anmelden'}
            </button>

            {fehler && <p className="error">{fehler}</p>}
            {meldung && <p>{meldung}</p>}
          </form>

          <p>
            Noch kein Konto?{' '}
            <button
              type="button"
              onClick={() => {
                setRegistrierungsModus(true);
                setFehler('');
                setMeldung('');
              }}
            >
              Jetzt registrieren
            </button>
          </p>
        </>
      )}
    </section>
  </div>
)}

{(aktiverBereich === 'shop' || aktiverBereich === 'admin') && (
  <section className="products">
    <h1>{benutzer ? `Willkommen, ${benutzer.vorname}!` : 'Willkommen im OnlineShop'}</h1>
   <div className="category-overview">
  <label htmlFor="kategorie-auswahl">
    Kategorie auswählen:
  </label>

  <select
    id="kategorie-auswahl"
    value={ausgewaehlteKategorie ?? ''}
    onChange={(event) =>
      setAusgewaehlteKategorie(
        event.target.value === ''
          ? null
          : Number(event.target.value)
      )
    }
  >
    <option value="">Alle Produkte</option>

    {kategorien.map((kategorie) => (
      <option
        key={kategorie.kategorieId}
        value={kategorie.kategorieId}
      >
        {kategorie.bezeichnung}
      </option>
    ))}
  </select>
</div>
<div className="product-filter-controls">

  <div className="search-control">
    <label htmlFor="produktsuche">Produkte suchen:</label>
    <input
      id="produktsuche"
      type="text"
      placeholder="Produktname oder Beschreibung eingeben..."
      value={suchbegriff}
      onChange={(event) => setSuchbegriff(event.target.value)}
    />
{suchbegriff && (
  <button
    type="button"
    onClick={() => setSuchbegriff('')}
    className="clear-search-button"
  >
    Suche zurücksetzen
  </button>
)}
  </div>

  <div className="sort-control">
    <label htmlFor="produktsortierung">Sortieren nach:</label>
    <select
      id="produktsortierung"
      value={sortierung}
      onChange={(event) => setSortierung(event.target.value)}
    >
      <option value="name-asc">Name (A–Z)</option>
      <option value="name-desc">Name (Z–A)</option>
      <option value="preis-asc">Preis (aufsteigend)</option>
      <option value="preis-desc">Preis (absteigend)</option>
    </select>
  </div>

</div>
    <h2>Unsere Produkte</h2>


{benutzer?.rolle === 'ADMIN' && aktiverBereich === 'admin' && (
  <form onSubmit={neuesProduktAnlegen} className="product-form">
    <h3>Neues Produkt anlegen</h3>

    <label>Produktname</label>
    <input
      type="text"
      value={produktName}
      onChange={(event) => setProduktName(event.target.value)}
      required
    />

    <label>Beschreibung</label>
    <textarea
      value={produktBeschreibung}
      onChange={(event) => setProduktBeschreibung(event.target.value)}
      required
    />

    <label>Preis in Euro</label>
    <input
      type="number"
      step="0.01"
      min="0"
      value={produktPreis}
      onChange={(event) => setProduktPreis(event.target.value)}
      required
    />

    <label>Lagerbestand</label>
    <input
      type="number"
      min="0"
      value={produktLagerbestand}
      onChange={(event) => setProduktLagerbestand(event.target.value)}
      required
    />

    <label>Kategorie</label>
    <select
      value={produktKategorieId}
      onChange={(event) => setProduktKategorieId(event.target.value)}
      required
    >
      <option value="">Bitte Kategorie auswählen</option>
      {kategorien.map((kategorie) => (
        <option
          key={kategorie.kategorieId}
          value={kategorie.kategorieId}
        >
          {kategorie.bezeichnung}
        </option>
      ))}
    </select>

    <button type="submit">Produkt anlegen</button>
  </form>
)}

{benutzer?.rolle === 'ADMIN' && aktiverBereich === 'admin' && (
  <section className="customer-management">
  <h3>Kunden verwalten</h3>

  {kunden.length === 0 ? (
  <p>Keine Kunden vorhanden.</p>
) : (
  <>
    <label htmlFor="admin-kunden-auswahl">
      Kunden auswählen:
    </label>

    <select
      id="admin-kunden-auswahl"
      value={ausgewaehlterKundeId ?? ''}
      onChange={(event) => {
        const id =
          event.target.value === ''
            ? null
            : Number(event.target.value)

        setAusgewaehlterKundeId(id)
        setBearbeiteterKunde(null)
        setKundenFormular(null)
      }}
    >
      <option value="">Bitte Kunden auswählen</option>

      {kunden.map((kunde) => (
        <option
          key={kunde.benutzerId}
          value={kunde.benutzerId}
        >
          {kunde.vorname} {kunde.nachname} ({kunde.email})
        </option>
      ))}
    </select>

    {ausgewaehlterKundeId !== null && (
      <div className="customer-selected">
        {kunden
          .filter(
            (kunde) =>
              kunde.benutzerId === ausgewaehlterKundeId
          )
          .map((kunde) => (
            <div key={kunde.benutzerId}>
              <p>
  <strong>Kunde:</strong> {kunde.vorname} {kunde.nachname}
</p>
<p><strong>E-Mail:</strong> {kunde.email}</p>
<p>
  <strong>Status:</strong> {kunde.aktiv ? 'Aktiv' : 'Deaktiviert'}
</p>

              <button
                type="button"
                onClick={() => {
                  setBearbeiteterKunde(kunde.benutzerId)
                  setKundenFormular({ ...kunde })
                }}
              >
                Bearbeiten
              </button>

              <button
                type="button"
                onClick={async () => {
                  try {
                    const aktualisierterKunde =
                      await kundenStatusAendern(
                        kunde.benutzerId,
                        !kunde.aktiv
                      )

                    setKunden(
                      kunden.map((eintrag) =>
                        eintrag.benutzerId ===
                        aktualisierterKunde.benutzerId
                          ? aktualisierterKunde
                          : eintrag
                      )
                    )

                    setFehler('')
                    setMeldung(
                      'Kundenstatus wurde erfolgreich geändert.'
                    )
                  } catch (error) {
                    setFehler(
                      error instanceof Error
                        ? error.message
                        : 'Kundenstatus konnte nicht geändert werden.'
                    )
                  }
                }}
              >
                {kunde.aktiv ? 'Deaktivieren' : 'Aktivieren'}
              </button>
<button
  type="button"
  onClick={() => kundeAnonymisieren(kunde.benutzerId)}
>
  Kunden anonymisieren
</button>
            </div>
          ))}
      </div>
    )}
  </>
)}    


{/* Kundendaten bearbeiten */}
{bearbeiteterKunde !== null && kundenFormular && (
  <div className="customer-edit-form">

    <h4>Kundendaten bearbeiten</h4>

    {/* Vorname bearbeiten */}
    <label>Vorname</label>
    <input
      type="text"
      value={kundenFormular.vorname}
      onChange={(e) =>
        setKundenFormular({
          ...kundenFormular,
          vorname: e.target.value
        })
      }
    />

    {/* Nachname bearbeiten */}
    <label>Nachname</label>
    <input
      type="text"
      value={kundenFormular.nachname}
      onChange={(e) =>
        setKundenFormular({
          ...kundenFormular,
          nachname: e.target.value
        })
      }
    />

    {/* E-Mail bearbeiten */}
    <label>E-Mail</label>
    <input
      type="email"
      value={kundenFormular.email}
      onChange={(e) =>
        setKundenFormular({
          ...kundenFormular,
          email: e.target.value
        })
      }
    />

    {/* Änderungen speichern */}
    <button
      onClick={async () => {
        try {
          const aktualisierterKunde = await kundenDatenAendern(
            bearbeiteterKunde,
            kundenFormular
          )

          // Aktualisierte Kundendaten in der Liste übernehmen.
          setKunden(
            kunden.map((kunde) =>
              kunde.benutzerId === aktualisierterKunde.benutzerId
                ? aktualisierterKunde
                : kunde
            )
          )

          // Bearbeitungsformular schließen.
          setBearbeiteterKunde(null)
          setKundenFormular(null)

        } catch (error) {
          setFehler(
            error instanceof Error
              ? error.message
              : 'Kundendaten konnten nicht gespeichert werden.'
          )
        }
      }}
    >
      Speichern
    </button>

    {/* Bearbeitung abbrechen */}
    <button
      onClick={() => {
        setBearbeiteterKunde(null)
        setKundenFormular(null)
      }}
    >
      Abbrechen
    </button>

  </div>
)}
</section>
)}

{benutzer?.rolle === 'ADMIN' && aktiverBereich === 'admin' && (
  <section className="category-management">
<form onSubmit={neueKategorieAnlegen} className="category-create-form">
      <h4>Neue Kategorie hinzufügen</h4>
      <label htmlFor="neue-kategorie">Bezeichnung</label>
      <input
        id="neue-kategorie"
        type="text"
        value={neueKategorie}
        onChange={(event) => setNeueKategorie(event.target.value)}
        required
      />

      <label htmlFor="neue-kategorie-beschreibung">Beschreibung</label>
      <textarea
        id="neue-kategorie-beschreibung"
        value={neueKategorieBeschreibung}
        onChange={(event) => setNeueKategorieBeschreibung(event.target.value)}
        required
      />

      <button type="submit">Kategorie hinzufügen</button>
    </form>

    <h4>Bestehende Kategorien bearbeiten</h4>

<label htmlFor="admin-kategorie-auswahl">
  Kategorie auswählen:
</label>

<select
  id="admin-kategorie-auswahl"
  value={bearbeiteteKategorieId ?? ''}
  onChange={(event) => {
    const id = event.target.value === ''
      ? null
      : Number(event.target.value)

    setBearbeiteteKategorieId(id)
  }}
>
  <option value="">Bitte Kategorie auswählen</option>

  {kategorien.map((kategorie) => (
    <option
      key={kategorie.kategorieId}
      value={kategorie.kategorieId}
    >
      {kategorie.bezeichnung}
    </option>
  ))}
</select>
{kategorien
  .filter((kategorie) =>
    kategorie.kategorieId === bearbeiteteKategorieId
  )
  .map((kategorie) => (
    <div className="category-edit" key={kategorie.kategorieId}>
      <label>Bezeichnung</label>
      <input
        type="text"
        value={
          kategorieBearbeitung[kategorie.kategorieId]?.bezeichnung ??
          kategorie.bezeichnung
        }
        onChange={(event) =>
          setKategorieBearbeitung({
            ...kategorieBearbeitung,
            [kategorie.kategorieId]: {
              bezeichnung: event.target.value,
              beschreibung:
                kategorieBearbeitung[kategorie.kategorieId]?.beschreibung ??
                kategorie.beschreibung
            }
          })
        }
      />

      <label>Beschreibung</label>
      <textarea
        value={
          kategorieBearbeitung[kategorie.kategorieId]?.beschreibung ??
          kategorie.beschreibung
        }
        onChange={(event) =>
          setKategorieBearbeitung({
            ...kategorieBearbeitung,
            [kategorie.kategorieId]: {
              bezeichnung:
                kategorieBearbeitung[kategorie.kategorieId]?.bezeichnung ??
                kategorie.bezeichnung,
              beschreibung: event.target.value
            }
          })
        }
      />

      <button
        type="button"
        onClick={() => kategorieSpeichern(kategorie.kategorieId)}
      >
        Kategorie speichern
      </button>
    </div>
  ))}
  </section>
)}

{ausgewaehltesProdukt ? (
  <section className="product-detail">

    <button
      type="button"
      onClick={() => setAusgewaehltesProdukt(null)}
    >
      ← Zurück zu den Produkten
    </button>

    <div className="product-detail-content">

     {ausgewaehltesProdukt.bildUrl ? (
  <img
    src={`http://localhost:8080${ausgewaehltesProdukt.bildUrl}`}
    alt={ausgewaehltesProdukt.name}
    className="product-detail-image"
  />
) : (
  <div className="product-detail-placeholder">
    <span>Kein Produktbild verfügbar</span>
  </div>
)}

      <div className="product-detail-info">

        <h2>{ausgewaehltesProdukt.name}</h2>

        <p>{ausgewaehltesProdukt.beschreibung}</p>

        <p>
          Kategorie: {ausgewaehltesProdukt.kategorie.bezeichnung}
        </p>

        <h3 className="product-detail-price">
  {ausgewaehltesProdukt.preis.toFixed(2)} €
</h3>

       <p className={
  ausgewaehltesProdukt.lagerbestand > 0
    ? 'product-availability available'
    : 'product-availability unavailable'
}>
  {ausgewaehltesProdukt.lagerbestand > 0
    ? `Auf Lager: ${ausgewaehltesProdukt.lagerbestand} Stück`
    : 'Derzeit nicht verfügbar'}
</p>

 <div className="quantity-control">
  <label>Menge:</label>

  <div className="quantity-buttons">
    <button
      type="button"
      onClick={() =>
        setProduktDetailMenge(
          Math.max(1, produktDetailMenge - 1)
        )
      }
      disabled={produktDetailMenge <= 1}
    >
      −
    </button>

    <span>{produktDetailMenge}</span>

    <button
      type="button"
      onClick={() =>
        setProduktDetailMenge(
          Math.min(
            ausgewaehltesProdukt.lagerbestand,
            produktDetailMenge + 1
          )
        )
      }
      disabled={
        produktDetailMenge >= ausgewaehltesProdukt.lagerbestand
      }
    >
      +
    </button>
  </div>
</div>

{benutzer ? (
  <button
    type="button"
    disabled={ausgewaehltesProdukt.lagerbestand <= 0 || !ausgewaehltesProdukt.aktiv}
    onClick={() =>
      inWarenkorb(
        ausgewaehltesProdukt.produktId,
        produktDetailMenge
      )
    }
  >
    In den Warenkorb
  </button>
) : (
  <p>Bitte anmelden, um dieses Produkt zu bestellen.</p>
)}
      </div>
    </div>
  </section>
) : (
<>
<p className="product-count">
  {gefilterteProdukte.length}{' '}
  {gefilterteProdukte.length === 1 ? 'Produkt gefunden' : 'Produkte gefunden'}
</p>
<div className="product-list">

  {gefilterteProdukte.length === 0 && (
    <p className="no-products">
      Keine Produkte gefunden. Bitte ändere deinen Suchbegriff
      oder deine Kategorieauswahl.
    </p>
  )}

  {gefilterteProdukte.map((produkt) => (
    <article
      className="product-card"
      key={produkt.produktId}
    >
		{produkt.bildUrl ? (
  <img
    src={`http://localhost:8080${produkt.bildUrl}`}
    alt={produkt.name}
    className="product-image"
  />
) : (
  <div className="product-image-placeholder">
    Kein Produktbild verfügbar
  </div>
)}
                    <h3>{produkt.name}</h3>
                    <p>{produkt.beschreibung}</p>
                  <p>Kategorie: {produkt.kategorie.bezeichnung}</p>

{benutzer?.rolle === 'ADMIN' && aktiverBereich === 'admin' && (
  <div className="produkt-bearbeiten">
    <button type="button" onClick={() => produktBearbeitungStarten(produkt)}>Produkt bearbeiten</button>
    <button type="button" onClick={() => produktStatusAendern(produkt)}>
      {produkt.aktiv ? 'Produkt deaktivieren' : 'Produkt aktivieren'}
    </button>
    {bearbeitetesProduktId === produkt.produktId && produktBearbeitung[produkt.produktId] && (
      <div className="produkt-bearbeitungsformular">
        <label>Produktname</label>
        <input value={produktBearbeitung[produkt.produktId].name} onChange={(event) => setProduktBearbeitung({
          ...produktBearbeitung, [produkt.produktId]: { ...produktBearbeitung[produkt.produktId], name: event.target.value }
        })} />
        <label>Beschreibung</label>
        <textarea value={produktBearbeitung[produkt.produktId].beschreibung} onChange={(event) => setProduktBearbeitung({
          ...produktBearbeitung, [produkt.produktId]: { ...produktBearbeitung[produkt.produktId], beschreibung: event.target.value }
        })} />
        <label>Preis in Euro</label>
        <input type="number" min="0" step="0.01" value={produktBearbeitung[produkt.produktId].preis} onChange={(event) => setProduktBearbeitung({
          ...produktBearbeitung, [produkt.produktId]: { ...produktBearbeitung[produkt.produktId], preis: Number(event.target.value) }
        })} />
        <label>Lagerbestand</label>
        <input type="number" min="0" value={produktBearbeitung[produkt.produktId].lagerbestand} onChange={(event) => setProduktBearbeitung({
          ...produktBearbeitung, [produkt.produktId]: { ...produktBearbeitung[produkt.produktId], lagerbestand: Number(event.target.value) }
        })} />
        <label>Kategorie</label>
        <select value={produktBearbeitung[produkt.produktId].kategorieId} onChange={(event) => setProduktBearbeitung({
          ...produktBearbeitung, [produkt.produktId]: { ...produktBearbeitung[produkt.produktId], kategorieId: Number(event.target.value) }
        })}>
          {kategorien.map((kategorie) => <option key={kategorie.kategorieId} value={kategorie.kategorieId}>{kategorie.bezeichnung}</option>)}
        </select>
        <button type="button" onClick={() => produktBearbeitungSpeichern(produkt)}>Änderungen speichern</button>
        <button type="button" onClick={() => setBearbeitetesProduktId(null)}>Abbrechen</button>
      </div>
    )}
  </div>
)}

{benutzer?.rolle === 'ADMIN' && aktiverBereich === 'admin' && (
  <div className="kategorie-bearbeiten">
    <label htmlFor={`kategorie-${produkt.produktId}`}>
      Kategorie ändern:
    </label>

    <select
      id={`kategorie-${produkt.produktId}`}
      value={
        produktKategorieAuswahl[produkt.produktId] ??
        String(produkt.kategorie.kategorieId)
      }
      onChange={(event) =>
        setProduktKategorieAuswahl({
          ...produktKategorieAuswahl,
          [produkt.produktId]: event.target.value
        })
      }
    >
      {kategorien.map((kategorie) => (
        <option
          key={kategorie.kategorieId}
          value={kategorie.kategorieId}
        >
          {kategorie.bezeichnung}
        </option>
      ))}
    </select>

    <button
      type="button"
      onClick={() => produktKategorieSpeichern(produkt)}
    >
      Kategorie speichern
    </button>
  </div>
)}
                    <p>{produkt.preis.toFixed(2)} €</p>

                  <p className={
  produkt.lagerbestand > 0
    ? 'product-availability available'
    : 'product-availability unavailable'
}>
  {produkt.lagerbestand > 0
    ? `Auf Lager: ${produkt.lagerbestand} Stück`
    : 'Derzeit nicht verfügbar'}
</p>
<button
  type="button"
  onClick={() => {
    setAusgewaehltesProdukt(produkt)
    setProduktDetailMenge(1)
  }}
>
  Details anzeigen
</button>

{benutzer?.rolle === 'ADMIN' && aktiverBereich === 'admin' && (
  <div className="lagerbestand-bearbeiten">
    <label htmlFor={`lagerbestand-${produkt.produktId}`}>
      Lagerbestand ändern:
    </label>

    <input
      id={`lagerbestand-${produkt.produktId}`}
      type="number"
      min="0"
      value={
        produktLagerbestandAuswahl[produkt.produktId] ??
        produkt.lagerbestand
      }
      onChange={(event) =>
        setProduktLagerbestandAuswahl({
          ...produktLagerbestandAuswahl,
          [produkt.produktId]: Number(event.target.value)
        })
      }
    />

    <button
      type="button"
      onClick={() => produktLagerbestandSpeichern(produkt)}
    >
      Lagerbestand speichern
    </button>
  </div>
)}
                    {benutzer ? (
                      <button
                        type="button"
                        disabled={produkt.lagerbestand <= 0 || !produkt.aktiv}
                        onClick={() => inWarenkorb(produkt.produktId)}
                      >
                        In den Warenkorb
                      </button>
                    ) : (
                      <p>Bitte anmelden, um dieses Produkt zu bestellen.</p>
                    )}

{benutzer?.rolle === 'ADMIN' && aktiverBereich === 'admin' && (
  <div className="bild-upload">
    <label htmlFor={`bild-${produkt.produktId}`}>
      Produktbild hochladen
    </label>

    <input
      id={`bild-${produkt.produktId}`}
      type="file"
      accept="image/jpeg,image/png,image/webp"
      onChange={(event) => {
        const datei = event.target.files?.[0];

        if (datei) {
          bildHochladen(produkt.produktId, datei);
        }
      }}
    />
  </div>
)}
                  </article>
                ))}
             </div>
</>
)}

{meldung && <p>{meldung}</p>}
              {fehler && <p className="error">{fehler}</p>}
            </section>
)}
            {benutzer && (
              <>
                {aktiverBereich === 'meine-daten' && (
                  <section className="customer-profile">
                    <h2>Meine Kundendaten</h2>
                    <p>Hier kannst du deine persönlichen Daten aktualisieren.</p>

                    <form onSubmit={eigeneDatenSpeichern} className="customer-profile-form">
                      <label htmlFor="eigene-vorname">Vorname</label>
                      <input
                        id="eigene-vorname"
                        type="text"
                        value={eigeneDatenFormular.vorname}
                        onChange={(event) => setEigeneDatenFormular({
                          ...eigeneDatenFormular,
                          vorname: event.target.value
                        })}
                        required
                      />

                      <label htmlFor="eigene-nachname">Nachname</label>
                      <input
                        id="eigene-nachname"
                        type="text"
                        value={eigeneDatenFormular.nachname}
                        onChange={(event) => setEigeneDatenFormular({
                          ...eigeneDatenFormular,
                          nachname: event.target.value
                        })}
                        required
                      />

                      <label htmlFor="eigene-email">E-Mail-Adresse</label>
                      <input
                        id="eigene-email"
                        type="email"
                        value={eigeneDatenFormular.email}
                        onChange={(event) => setEigeneDatenFormular({
                          ...eigeneDatenFormular,
                          email: event.target.value
                        })}
                        required
                      />

                      <button type="submit" disabled={eigeneDatenLaden}>
                        {eigeneDatenLaden ? 'Daten werden gespeichert ...' : 'Änderungen speichern'}
                      </button>

                      {eigeneDatenMeldung && (
                        <p className="success">{eigeneDatenMeldung}</p>
                      )}
                      {eigeneDatenFehler && (
                        <p className="error">{eigeneDatenFehler}</p>
                      )}
                    </form>
                  </section>
                )}

	    {aktiverBereich === 'warenkorb' && (
            <section className="cart">
              <h2>Mein Warenkorb</h2>

              {warenkorb && warenkorb.positionen.length > 0 ? (
                <>
                  {warenkorb.positionen.map((position) => (
                    <div key={position.produktId}>
                      <h3>{position.produktname}</h3>

                      <p>
                        Einzelpreis: {position.einzelpreis.toFixed(2)} €
                      </p>

                      <p>Menge: {position.menge} Stück</p>

                      <button
                        type="button"
                        onClick={() =>
                          warenkorbMengeAendern(
                            position.produktId,
                            position.menge - 1
                          )
                        }
                      >
                        -
                      </button>

                      <button
                        type="button"
                        onClick={() =>
                          warenkorbMengeAendern(
                            position.produktId,
                            position.menge + 1
                          )
                        }
                      >
                        +
                      </button>

                      <button
                        type="button"
                        onClick={() =>
                          ausWarenkorbEntfernen(position.produktId)
                        }
                      >
                        Entfernen
                      </button>

                      <p>
                        Gesamt: {position.gesamtpreis.toFixed(2)} €
                      </p>
                    </div>
                  ))}

                  <h3>
                    Gesamtbetrag: {warenkorb.gesamtpreis.toFixed(2)} €
                  </h3>

                  <button
                    type="button"
                    onClick={jetztBestellen}
                    disabled={bestellungLaeuft}
                  >
                    {bestellungLaeuft
                      ? 'Bestellung wird verarbeitet ...'
                      : 'Jetzt bestellen'}
                  </button>
                </>
              ) : (
                <p>Dein Warenkorb ist noch leer.</p>
              )}

              {bestellMeldung && (
                <p>{bestellMeldung}</p>
              )}

              {fehler && (
                <p className="error">{fehler}</p>
              )}
            </section>
             )}

{aktiverBereich === 'bestellungen' && (
            <section className="orders">
              <h2>Meine Bestellungen</h2>

              {bestellungen.length > 0 ? (
                bestellungen.map((bestellung) => (
                  <article key={bestellung.bestellungId}>
                    <h3>
                      Bestellung Nr. {bestellung.bestellungId}
                    </h3>

                    <p>
                      Datum: {new Date(bestellung.bestelldatum).toLocaleDateString('de-AT')}
                    </p>

                    <p>Status: {bestellung.status}</p>

                    <h4>Bestellte Produkte:</h4>

                    {bestellung.positionen.map((position) => (
                      <div key={position.produktId}>
                        <p>
                          {position.produktname} – {position.menge} Stück
                        </p>
                        <p>
                          Einzelpreis: {position.einzelpreis.toFixed(2)} €
                        </p>
                        <p>
                          Gesamt: {position.gesamtpreis.toFixed(2)} €
                        </p>
                      </div>
                    ))}

                    <h3>
                      Bestellbetrag: {bestellung.gesamtbetrag.toFixed(2)} €
                    </h3>

                    <hr />
                  </article>
                ))
              ) : (
                <p>Du hast bisher keine Bestellungen aufgegeben.</p>
              )}
            </section>
     )}{/* Administrative Übersicht aller Kundenbestellungen. */}
{aktiverBereich === 'admin-bestellungen' && benutzer?.rolle === 'ADMIN' && (
  <section className="admin-orders">

    <h2>Bestellverwaltung</h2>

    {/* Ladehinweis anzeigen. */}
    {adminBestellungenWirdGeladen && (
      <p>Bestellungen werden geladen...</p>
    )}

    {/* Fehlermeldung anzeigen. */}
    {adminBestellFehler && (
      <p className="error">{adminBestellFehler}</p>
    )}

    {/* Erfolgsmeldung anzeigen. */}
    {adminBestellMeldung && (
      <p className="success">{adminBestellMeldung}</p>
    )}

    {/* Alle Bestellungen durchlaufen. */}
    {adminBestellungen.map((bestellung) => (
      <article
        key={bestellung.bestellungId}
        className="admin-order-card"
      >
        <h3>Bestellung Nr. {bestellung.bestellungId}</h3>

        <p>
          <strong>Kunde:</strong>{' '}
          {bestellung.kundenVorname} {bestellung.kundenNachname}
        </p>

        <p>
          <strong>E-Mail:</strong> {bestellung.kundenEmail}
        </p>

        <p>
          <strong>Status:</strong> {bestellung.status}
        </p>

        <h4>Bestellte Produkte</h4>

        {bestellung.positionen.map((position, index) => (
          <div key={index}>
            {position.produktName} – Menge: {position.menge}
          </div>
        ))}

        <p>
          <strong>Gesamtbetrag:</strong>{' '}
          {bestellung.gesamtbetrag} €
        </p>

        {/* Status auswählen. Die Auswahl wird zunächst nur lokal gespeichert. */}
        <select
          value={
            adminStatusEntwuerfe[bestellung.bestellungId] ??
            bestellung.status
          }
          onChange={(event) => {
            // Ausgewählten Status als lokalen Entwurf speichern.
            setAdminStatusEntwuerfe((vorherigeStatus) => ({
              ...vorherigeStatus,
              [bestellung.bestellungId]: event.target.value
            }))
          }}
        >
          <option value="OFFEN">Offen</option>
          <option value="IN_BEARBEITUNG">In Bearbeitung</option>
          <option value="VERSENDET">Versendet</option>
          <option value="STORNIERT">Storniert</option>
        </select>

        {/* Status erst nach Klick auf den Button an das Backend senden. */}
        <button
          type="button"
          disabled={
            (adminStatusEntwuerfe[bestellung.bestellungId] ??
              bestellung.status) === bestellung.status
          }
          onClick={() =>
            adminBestellstatusAendernAusfuehren(
              bestellung.bestellungId,
              adminStatusEntwuerfe[bestellung.bestellungId]
            )
          }
        >
          Status speichern
        </button>
      </article>
    ))}

    {/* Hinweis bei leerer Bestellliste. */}
    {!adminBestellungenWirdGeladen && adminBestellungen.length === 0 && (
      <p>Es sind noch keine Bestellungen vorhanden.</p>
    )}

  </section>
)}
              </>
            )}
            </main>

      <footer className="shop-footer">
        <button
          type="button"
          onClick={() => setAktiverBereich('datenschutz')}
        >
          Datenschutz
        </button>

        <span>© OnlineShop – Studienprojekt</span>

        {aktiverBereich === 'datenschutz' && (
          <button
            type="button"
            onClick={() => setAktiverBereich('shop')}
          >
            Zurück zum Shop
          </button>
        )}
      </footer>
    </div>
  )

}

export default App