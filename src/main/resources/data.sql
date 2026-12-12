-- Startdaten: feste Prioritaeten (aufsteigend sortiert: 4 = wichtigste)
INSERT INTO prioritaet (gewichtung, sortierung) VALUES ('hoch', 4)
ON CONFLICT (gewichtung) DO NOTHING;

INSERT INTO prioritaet (gewichtung, sortierung) VALUES ('mittel', 5)
ON CONFLICT (gewichtung) DO NOTHING;

INSERT INTO prioritaet (gewichtung, sortierung) VALUES ('niedrig', 6)
ON CONFLICT (gewichtung) DO NOTHING;