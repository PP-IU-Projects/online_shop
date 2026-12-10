const API_URL = '/api';

// Bestellung beim Backend aufgeben
export async function bestellungErstellen(): Promise<number> {
  const token = localStorage.getItem('token');

  const antwort = await fetch(`${API_URL}/bestellungen`, {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    }
  });

  if (!antwort.ok) {
    throw new Error('Bestellung konnte nicht erstellt werden.');
  }

  return await antwort.json();
}


// Aufbau einer einzelnen Bestellposition
export interface Bestellposition {
  produktId: number;
  produktname: string;
  einzelpreis: number;
  menge: number;
  gesamtpreis: number;
}

// Aufbau einer Bestellung
export interface Bestellung {
  bestellungId: number;
  bestelldatum: string;
  gesamtbetrag: number;
  status: string;
  positionen: Bestellposition[];
}

// Bestellhistorie vom Backend abrufen
export async function bestellungenAbrufen(): Promise<Bestellung[]> {
  const token = localStorage.getItem('token');

  const antwort = await fetch(`${API_URL}/bestellungen`, {
    method: 'GET',
    headers: {
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    }
  });

  if (!antwort.ok) {
    throw new Error('Bestellungen konnten nicht geladen werden.');
  }

  return await antwort.json();
}
// Aufbau einer administrativen Bestellung.
// Zusätzlich zu den normalen Bestelldaten werden
// die Informationen des zugehörigen Kunden übertragen.
export interface AdminBestellung extends Bestellung {

  // ID des Kunden, der die Bestellung aufgegeben hat.
  benutzerId: number;

  // Vorname des Kunden.
  kundenVorname: string;

  // Nachname des Kunden.
  kundenNachname: string;

  // E-Mail-Adresse des Kunden.
  kundenEmail: string;
}

// Alle Bestellungen für den Admin-Bereich abrufen.
export async function adminBestellungenAbrufen():
  Promise<AdminBestellung[]> {

  // Gültiges JWT aus dem lokalen Speicher auslesen.
  const token = localStorage.getItem('token');

  // Geschützten Admin-Endpunkt aufrufen.
  const antwort = await fetch(`${API_URL}/admin/bestellungen`, {
    method: 'GET',
    headers: {
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    }
  });

  // Fehlerhafte Antworten behandeln.
  if (!antwort.ok) {
    throw new Error('Bestellungen konnten nicht geladen werden.');
  }

  // JSON-Antwort in eine Liste administrativer Bestellungen umwandeln.
  return await antwort.json();
}

// Einzelne Bestellung für den Admin abrufen.
export async function adminBestellungAbrufen(
  bestellungId: number
): Promise<AdminBestellung> {

  // Gültiges JWT aus dem lokalen Speicher auslesen.
  const token = localStorage.getItem('token');

  // Einzelne Bestellung anhand ihrer ID abrufen.
  const antwort = await fetch(
    `${API_URL}/admin/bestellungen/${bestellungId}`,
    {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    }
  );

  // Fehlerhafte Antworten behandeln.
  if (!antwort.ok) {
    throw new Error('Bestellung konnte nicht geladen werden.');
  }

  // Bestelldaten zurückgeben.
  return await antwort.json();
}

// Bestellstatus im Admin-Bereich aktualisieren.
export async function adminBestellstatusAendern(
  bestellungId: number,
  status: string
): Promise<void> {

  // Gültiges JWT aus dem lokalen Speicher auslesen.
  const token = localStorage.getItem('token');

  // Neuen Status an das Backend übermitteln.
  const antwort = await fetch(
    `${API_URL}/admin/bestellungen/${bestellungId}/status`,
    {
      method: 'PUT',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({ status })
    }
  );

  // Fehlerhafte Antworten behandeln.
  if (!antwort.ok) {
    throw new Error('Bestellstatus konnte nicht geändert werden.');
  }
}
