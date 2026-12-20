package de.todo.todoapp.repository;

import de.todo.todoapp.datenmodell.Kategorie;
import de.todo.todoapp.datenmodell.Prioritaet;
import de.todo.todoapp.datenmodell.Todo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import de.todo.todoapp.TestcontainersConfiguration;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests für das Datenmodell und die Repositories.
 * Läuft gegen eine echte PostgreSQL-Datenbank im Container (Testcontainers).
 * @Transactional: Nach jedem Test wird alles zurückgerollt, die Tests beeinflussen sich nicht.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class DatenbankTest {

    @Autowired TodoRepository todoRepository;
    @Autowired PrioritaetRepository prioritaetRepository;
    @Autowired KategorieRepository kategorieRepository;
    @Autowired EntityManager entityManager;

    private Prioritaet hoch;
    private Prioritaet mittel;
    private Prioritaet niedrig;

    @BeforeEach
    void prioritaetenAnlegen() {
        // In der Testdatenbank läuft data.sql nicht, daher hier anlegen
        hoch = prioritaetRepository.save(new Prioritaet("hoch", 4));
        mittel = prioritaetRepository.save(new Prioritaet("mittel", 5));
        niedrig = prioritaetRepository.save(new Prioritaet("niedrig", 6));
    }

    private Todo todo(String titel, Prioritaet prioritaet, LocalDate faelligkeit) {
        Todo todo = new Todo(titel, prioritaet);
        todo.setFaelligkeit(faelligkeit);
        return todoRepository.save(todo);
    }

    @Test
    void sortiertNachFaelligkeitUndDannNachPrioritaet() {
        LocalDate tag1 = LocalDate.of(2030, 1, 10);
        LocalDate tag2 = LocalDate.of(2030, 1, 20);
        todo("A", niedrig, tag2);
        todo("B", hoch, tag2);
        todo("C", mittel, tag1);

        List<String> titel = todoRepository.findAllByOrderByFaelligkeitAscPrioritaetSortierungAsc()
                .stream().map(Todo::getTitel).toList();

        // C ist am frühesten fällig; A und B am selben Tag, dann entscheidet die Priorität
        assertEquals(List.of("C", "B", "A"), titel);
    }

    @Test
    void kategorieLoeschenBehaeltTodosOhneKategorie() {
        Kategorie uni = kategorieRepository.save(new Kategorie("Uni"));
        Todo todo = todo("Lernen", mittel, null);
        todo.setKategorie(uni);
        entityManager.flush();
        entityManager.clear();

        kategorieRepository.deleteById(uni.getId());
        entityManager.flush();
        entityManager.clear();   // Cache leeren, damit wirklich aus der Datenbank gelesen wird

        Todo neuGeladen = todoRepository.findById(todo.getId()).orElseThrow();
        assertNull(neuGeladen.getKategorie());   // ON DELETE SET NULL
    }

    @Test
    void benutztePrioritaetKannNichtGeloeschtWerden() {
        todo("Wichtig", hoch, null);
        entityManager.flush();
        entityManager.clear();

        prioritaetRepository.deleteById("hoch");

        // Der Fremdschlüssel verhindert das Löschen (ON DELETE NO ACTION)
        assertThrows(PersistenceException.class, () -> entityManager.flush());
    }

    @Test
    void kategorieNamenSindUnabhaengigVonGrossKleinschreibungErkennbar() {
        kategorieRepository.save(new Kategorie("Uni"));
        assertTrue(kategorieRepository.existsByNameIgnoreCase("uni"));
    }
}
