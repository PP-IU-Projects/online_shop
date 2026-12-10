const API_URL = '/api';

export interface Warenkorbposition {
  produktId: number;
  produktname: string;
  einzelpreis: number;
  menge: number;
  gesamtpreis: number;
}

export interface Warenkorb {
  warenkorbId: number;
  positionen: Warenkorbposition[];
  gesamtpreis: number;
}

// Produkt in den Warenkorb legen
export async function produktHinzufuegen(
  produktId: number,
  menge: number = 1
): Promise<void> {
  const token = localStorage.getItem('token');

  const antwort = await fetch(`${API_URL}/warenkorb/positionen`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({
      produktId,
      menge
    })
  });

  if (!antwort.ok) {
    throw new Error('Produkt konnte nicht hinzugefügt werden.');
  }
}


// Menge eines Produkts ändern
export async function mengeAendern(
  produktId: number,
  menge: number
): Promise<void> {
  const token = localStorage.getItem('token')

  const antwort = await fetch(
    `${API_URL}/warenkorb/positionen/${produktId}`,
    {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({ menge })
    }
  )

  if (!antwort.ok) {
    throw new Error('Menge konnte nicht geändert werden.')
  }
}

// Produkt vollständig aus dem Warenkorb entfernen
export async function produktEntfernen(
  produktId: number
): Promise<void> {
  const token = localStorage.getItem('token')

  const antwort = await fetch(
    `${API_URL}/warenkorb/positionen/${produktId}`,
    {
      method: 'DELETE',
      headers: {
        'Authorization': `Bearer ${token}`
      }
    }
  )

  if (!antwort.ok) {
    throw new Error('Produkt konnte nicht entfernt werden.')
  }
}

// Warenkorb abrufen
export async function warenkorbAbrufen(): Promise<Warenkorb> {
  const token = localStorage.getItem('token');

  const antwort = await fetch(`${API_URL}/warenkorb`, {
    method: 'GET',
    headers: {
      'Authorization': `Bearer ${token}`
    }
  });

  if (!antwort.ok) {
    throw new Error('Warenkorb konnte nicht geladen werden.');
  }

  return await antwort.json();
}
