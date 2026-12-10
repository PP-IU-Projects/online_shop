const API_URL = '/api';

export interface Produkt {
  produktId: number;
  name: string;
  beschreibung: string;
  preis: number;
  lagerbestand: number;
  aktiv: boolean;
  bildUrl: string | null;
  kategorie: {
    kategorieId: number;
    bezeichnung: string;
    beschreibung: string;
  };
}

export async function produkteAbrufen(): Promise<Produkt[]> {
  const antwort = await fetch(`${API_URL}/produkte`, {
    method: 'GET'
  });

  if (!antwort.ok) {
    throw new Error('Produkte konnten nicht geladen werden.');
  }

  return await antwort.json();
}

// Produktbild hochladen
export async function produktBildHochladen(
  produktId: number,
  datei: File
): Promise<Produkt> {
  const token = localStorage.getItem('token');

  const formData = new FormData();
  formData.append('datei', datei);

  const antwort = await fetch(
    `${API_URL}/produkte/${produktId}/bild`,
    {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`
      },
      body: formData
    }
  );

  if (!antwort.ok) {
    throw new Error('Produktbild konnte nicht hochgeladen werden.');
  }

  return await antwort.json();
}


// Neues Produkt anlegen
export async function produktErstellen(
  produkt: Omit<Produkt, 'produktId' | 'bildUrl'>
): Promise<Produkt> {
  const token = localStorage.getItem('token');

  const antwort = await fetch(`${API_URL}/produkte`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify(produkt)
  });

  if (!antwort.ok) {
    throw new Error('Produkt konnte nicht erstellt werden.');
  }

  return await antwort.json();
}

// Bestehendes Produkt bearbeiten
export async function produktAktualisieren(
  produktId: number,
  produkt: Omit<Produkt, 'produktId' | 'bildUrl'>
): Promise<Produkt> {
  const token = localStorage.getItem('token');

  const antwort = await fetch(`${API_URL}/produkte/${produktId}`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify(produkt)
  });

  if (!antwort.ok) {
    throw new Error('Produkt konnte nicht aktualisiert werden.');
  }

  return await antwort.json();
}

// Produkt deaktivieren oder wieder aktivieren
export async function produktAktivitaetAendern(
  produkt: Produkt
): Promise<Produkt> {
  return produktAktualisieren(produkt.produktId, {
    name: produkt.name,
    beschreibung: produkt.beschreibung,
    preis: produkt.preis,
    lagerbestand: produkt.lagerbestand,
    aktiv: !produkt.aktiv,
    kategorie: produkt.kategorie
  });
}


