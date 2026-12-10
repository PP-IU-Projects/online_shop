
const API_URL = '/api';

export interface Kategorie {
  kategorieId: number;
  bezeichnung: string;
  beschreibung: string;
}

// Alle Kategorien abrufen
export async function kategorienAbrufen(): Promise<Kategorie[]> {
  const antwort = await fetch(`${API_URL}/kategorien`, {
    method: 'GET'
  });

  if (!antwort.ok) {
    throw new Error('Kategorien konnten nicht geladen werden.');
  }

  return await antwort.json();
}
// Bestehende Kategorie bearbeiten
export async function kategorieAktualisieren(
  kategorieId: number,
  kategorie: Omit<Kategorie, 'kategorieId'>
): Promise<Kategorie> {
  const token = localStorage.getItem('token');

  const antwort = await fetch(`${API_URL}/kategorien/${kategorieId}`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify(kategorie)
  });

  if (!antwort.ok) {
    throw new Error('Kategorie konnte nicht aktualisiert werden.');
  }

  return await antwort.json();
}

// Neue Kategorie erstellen
export async function kategorieErstellen(
  kategorie: Omit<Kategorie, 'kategorieId'>
): Promise<Kategorie> {
  const token = localStorage.getItem('token');

  const antwort = await fetch(`${API_URL}/kategorien`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify(kategorie)
  });

  if (!antwort.ok) {
    throw new Error('Kategorie konnte nicht erstellt werden.');
  }

  return await antwort.json();
}
