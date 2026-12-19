package de.todo.todoapp.datenmodell;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit-Tests für die Berechnung des Fristen-Status (Todo.getFristStatus()).
 * Kein Spring, keine Datenbank: nur die Logik der Klasse.
 */
class TodoFristStatusTest {

    private final Prioritaet hoch = new Prioritaet("hoch", 4);
    private final LocalDate heute = LocalDate.now();

    private Todo todoMitDatum(LocalDate faelligkeit) {
        Todo todo = new Todo("Test", hoch);
        todo.setFaelligkeit(faelligkeit);
        return todo;
    }

    @Test
    void gesternIstUeberfaellig() {
        assertEquals("ueberfaellig", todoMitDatum(heute.minusDays(1)).getFristStatus());
    }

    @Test
    void heuteIstBaldFaellig() {
        assertEquals("bald", todoMitDatum(heute).getFristStatus());
    }

    @Test
    void inZweiTagenIstBaldFaellig() {
        assertEquals("bald", todoMitDatum(heute.plusDays(2)).getFristStatus());
    }

    @Test
    void inDreiTagenIstNichtMarkiert() {
        assertEquals("", todoMitDatum(heute.plusDays(3)).getFristStatus());
    }

    @Test
    void ohneDatumIstNichtMarkiert() {
        assertEquals("", todoMitDatum(null).getFristStatus());
    }

    @Test
    void erledigtIstNieUeberfaellig() {
        Todo todo = todoMitDatum(heute.minusDays(10));
        todo.setErledigt(true);
        assertEquals("", todo.getFristStatus());
    }
}
