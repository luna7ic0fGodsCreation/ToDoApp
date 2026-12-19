-- Demodaten für die Präsentation.
-- Löscht alle ToDos und Kategorien und legt die Beispiele neu an.
-- Die Daten sind relativ zu heute (CURRENT_DATE), passen also an jedem Tag.

DELETE FROM todo;
DELETE FROM kategorie;

INSERT INTO kategorie (name) VALUES ('RH'), ('Praxistransfer');

INSERT INTO todo (titel, beschreibung, faelligkeit, erledigt, prioritaet_gewichtung, kategorie_id) VALUES
-- überfällig
('Anmeldung Prüfungen',          'Frist im Prüfungsportal',   CURRENT_DATE - 1,  false, 'hoch',    (SELECT id FROM kategorie WHERE name = 'RH')),
-- bald fällig
('Praxistransfer präsentieren',  '10 Minuten mit Live-Demo',  CURRENT_DATE,      false, 'hoch',    (SELECT id FROM kategorie WHERE name = 'Praxistransfer')),
('Präsentation Probedurchlauf',  'Stoppuhr mitlaufen lassen', CURRENT_DATE,      false, 'mittel',  (SELECT id FROM kategorie WHERE name = 'Praxistransfer')),
('Adventskalender öffnen',       NULL,                        CURRENT_DATE,      false, 'niedrig', NULL),
-- später
('Dokumentation Praxistransfer', 'Gliederung steht',          CURRENT_DATE + 21, false, 'hoch',    (SELECT id FROM kategorie WHERE name = 'Praxistransfer')),
('Klausur Datenbanken lernen',   'Normalformen, SQL-Joins',   CURRENT_DATE + 28, false, 'hoch',    (SELECT id FROM kategorie WHERE name = 'RH')),
-- ohne Datum
('Sonnencreme kaufen',           NULL,                        NULL,              false, 'niedrig', NULL),
-- erledigt
('Docker-Setup testen',          NULL,                        CURRENT_DATE - 4,  true,  'hoch',    (SELECT id FROM kategorie WHERE name = 'Praxistransfer')),
('ER-Modell zeichnen',           NULL,                        CURRENT_DATE - 14, true,  'mittel',  (SELECT id FROM kategorie WHERE name = 'Praxistransfer'));
