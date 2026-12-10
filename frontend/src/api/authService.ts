
const API_URL = '/api';

// Daten für die Anmeldung
export interface LoginDaten {
  email: string;
  passwort: string;
}

// Antwort des Backends nach erfolgreicher Anmeldung
export interface LoginAntwort {
  benutzerId: number;
  vorname: string;
  nachname: string;
  email: string;
  rolle: string;
  token: string;
}

// Daten für die Registrierung
export interface RegistrierungsDaten {
  vorname: string;
  nachname: string;
  email: string;
  passwort: string;
}

// Antwort des Backends nach erfolgreicher Registrierung
export interface RegistrierungsAntwort {
  benutzerId: number;
  vorname: string;
  nachname: string;
  email: string;
  rolle: string;
}

// Benutzer anmelden
export async function anmelden(
  loginDaten: LoginDaten
): Promise<LoginAntwort> {

  const antwort = await fetch(`${API_URL}/benutzer/login`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(loginDaten)
  });

  if (!antwort.ok) {
    throw new Error('E-Mail-Adresse oder Passwort ist falsch.');
  }

  const daten: LoginAntwort = await antwort.json();

  // JWT für weitere API-Anfragen speichern
  localStorage.setItem('token', daten.token);

  return daten;
}

// Neuen Kunden registrieren
export async function registrieren(
  daten: RegistrierungsDaten
): Promise<RegistrierungsAntwort> {

  const antwort = await fetch(`${API_URL}/benutzer/registrieren`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(daten)
  });

  if (!antwort.ok) {
    throw new Error(
      'Registrierung fehlgeschlagen. Bitte überprüfe deine Eingaben.'
    );
  }

  return await antwort.json();
}

// Benutzer abmelden
export function abmelden(): void {
  localStorage.removeItem('token');
}
