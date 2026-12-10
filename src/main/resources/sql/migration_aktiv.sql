-- =====================================================
-- Datenbankmigration: Benutzerkonten aktivieren
-- Ergänzt die Tabelle BENUTZER um das Feld aktiv.
-- Bestehende Benutzer bleiben standardmäßig aktiv.
-- =====================================================

ALTER TABLE BENUTZER
ADD COLUMN aktiv BOOLEAN NOT NULL DEFAULT 1;