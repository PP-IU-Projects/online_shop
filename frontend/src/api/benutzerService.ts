// Kundendaten für die administrative Verwaltung.
export interface BenutzerAdmin {
  benutzerId: number
  vorname: string
  nachname: string
  email: string
  aktiv: boolean
}

// Eigene Kundendaten, die ein angemeldeter Kunde ändern darf.
export interface EigeneDaten {
  vorname: string
  nachname: string
  email: string
}

// Antwort des Backends nach einer erfolgreichen Änderung.
export interface BenutzerAntwort {
  benutzerId: number
  vorname: string
  nachname: string
  email: string
  rolle: string
}

// Basis-URL des Backends.
const API_URL = '/api'


// Alle Kunden für die administrative Verwaltung abrufen.
export async function kundenAbrufen(): Promise<BenutzerAdmin[]> {

  // JWT-Token aus dem Local Storage laden.
  const token = localStorage.getItem('token')

  // Anfrage an das Backend senden.
  const antwort = await fetch(`${API_URL}/admin/kunden`, {
    method: 'GET',
    headers: {
      'Authorization': `Bearer ${token}`
    }
  })

  // Fehler behandeln, wenn die Anfrage nicht erfolgreich war.
  if (!antwort.ok) {
    throw new Error('Kunden konnten nicht geladen werden.')
  }

  // Kundendaten zurückgeben.
  return await antwort.json()
}


// Kundendaten durch einen Administrator ändern.
export async function kundenDatenAendern(
  benutzerId: number,
  daten: BenutzerAdmin
): Promise<BenutzerAdmin> {

  // JWT-Token aus dem Local Storage laden.
  const token = localStorage.getItem('token')

  // Anfrage an das Backend senden.
  const antwort = await fetch(`${API_URL}/admin/kunden/${benutzerId}`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify(daten)
  })

  // Fehler behandeln.
  if (!antwort.ok) {
    throw new Error('Kundendaten konnten nicht gespeichert werden.')
  }

  // Aktualisierte Kundendaten zurückgeben.
  return await antwort.json()
}


// Kundenkonto aktivieren oder deaktivieren.
export async function kundenStatusAendern(
  benutzerId: number,
  aktiv: boolean
): Promise<BenutzerAdmin> {

  // JWT-Token aus dem Local Storage laden.
  const token = localStorage.getItem('token')

  // Anfrage an das Backend senden.
  const antwort = await fetch(
    `${API_URL}/admin/kunden/${benutzerId}/status`,
    {
      method: 'PATCH',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({ aktiv })
    }
  )

  // Fehler behandeln.
  if (!antwort.ok) {
    throw new Error('Kundenstatus konnte nicht geändert werden.')
  }

  // Aktualisierten Kunden zurückgeben.
  return await antwort.json()
}


// Eigene Kundendaten durch den angemeldeten Kunden ändern.
export async function eigeneDatenAendern(
  daten: EigeneDaten
): Promise<BenutzerAntwort> {

  // JWT-Token des angemeldeten Benutzers laden.
  const token = localStorage.getItem('token')

  // PUT-Anfrage an den eigenen Daten-Endpunkt senden.
  const antwort = await fetch(`${API_URL}/benutzer/meine-daten`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify(daten)
  })

  // Fehler behandeln, wenn die Änderung nicht erfolgreich war.
  if (!antwort.ok) {
    const fehler = await antwort.text()
    throw new Error(fehler || 'Eigene Kundendaten konnten nicht geändert werden.')
  }

  // Aktualisierte Benutzerdaten zurückgeben.
  return await antwort.json()
}

// Kundenkonto durch den Administrator anonymisieren.
export async function kundenAnonymisieren(
  benutzerId: number
): Promise<void> {

  // JWT-Token aus dem Local Storage laden.
  const token = localStorage.getItem('token')

  // DELETE-Anfrage an das Backend senden.
  const antwort = await fetch(
    `${API_URL}/benutzer/admin/kunden/${benutzerId}`,
    {
      method: 'DELETE',
      headers: {
        'Authorization': `Bearer ${token}`
      }
    }
  )

  // Fehler behandeln.
  if (!antwort.ok) {
    throw new Error('Kundenkonto konnte nicht anonymisiert werden.')
  }
}