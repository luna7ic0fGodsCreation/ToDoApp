package de.todo.todoapp.controller;

import de.todo.todoapp.datenmodell.Prioritaet;
import de.todo.todoapp.datenmodell.Todo;
import de.todo.todoapp.repository.KategorieRepository;
import de.todo.todoapp.repository.PrioritaetRepository;
import de.todo.todoapp.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import de.todo.todoapp.TestcontainersConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Tests für den Controller: simuliert Anfragen aus dem Browser (MockMvc),
 * ohne dass ein echter Server gestartet werden muss.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
@Transactional
class TodoControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired TodoRepository todoRepository;
    @Autowired PrioritaetRepository prioritaetRepository;
    @Autowired KategorieRepository kategorieRepository;

    private Prioritaet hoch;

    @BeforeEach
    void prioritaetenAnlegen() {
        hoch = prioritaetRepository.save(new Prioritaet("hoch", 4));
        prioritaetRepository.save(new Prioritaet("mittel", 5));
        prioritaetRepository.save(new Prioritaet("niedrig", 6));
    }

    @Test
    void startseiteWirdAngezeigt() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }

    @Test
    void todoAnlegenSpeichertUndLeitetZurListeUm() throws Exception {
        mockMvc.perform(post("/todos").param("titel", "  Einkaufen  ").param("prioritaet", "hoch"))
                .andExpect(redirectedUrl("/"));

        List<Todo> alle = todoRepository.findAll();
        assertEquals(1, alle.size());
        assertEquals("Einkaufen", alle.get(0).getTitel());   // Leerzeichen am Rand entfernt
    }

    @Test
    void titelNurAusLeerzeichenWirdNichtGespeichert() throws Exception {
        mockMvc.perform(post("/todos").param("titel", "   ").param("prioritaet", "hoch"))
                .andExpect(redirectedUrl("/"));

        assertEquals(0, todoRepository.count());
    }

    @Test
    void abhakenSchaltetErledigtUm() throws Exception {
        Todo todo = todoRepository.save(new Todo("Lernen", hoch));

        mockMvc.perform(post("/todos/" + todo.getId() + "/erledigt"));
        assertTrue(todoRepository.findById(todo.getId()).orElseThrow().isErledigt());

        mockMvc.perform(post("/todos/" + todo.getId() + "/erledigt"));
        assertEquals(false, todoRepository.findById(todo.getId()).orElseThrow().isErledigt());
    }

    @Test
    void loeschenEntferntDasTodo() throws Exception {
        Todo todo = todoRepository.save(new Todo("Weg damit", hoch));

        mockMvc.perform(post("/todos/" + todo.getId() + "/loeschen"))
                .andExpect(redirectedUrl("/"));

        assertEquals(0, todoRepository.count());
    }

    @Test
    void gleicheKategorieWirdNurEinmalAngelegt() throws Exception {
        mockMvc.perform(post("/kategorien").param("name", "Uni"));
        mockMvc.perform(post("/kategorien").param("name", "uni"));
        mockMvc.perform(post("/kategorien").param("name", " Uni "));

        assertEquals(1, kategorieRepository.count());
    }

    @Test
    void filterOffenZeigtKeineErledigten() throws Exception {
        todoRepository.save(new Todo("Offen", hoch));
        Todo erledigt = new Todo("Fertig", hoch);
        erledigt.setErledigt(true);
        todoRepository.save(erledigt);

        MvcResult ergebnis = mockMvc.perform(get("/").param("status", "offen")).andReturn();

        List<?> todos = (List<?>) ergebnis.getModelAndView().getModel().get("todos");
        assertEquals(1, todos.size());
    }

    @Test
    void ab11TodosGibtEsEinZweitesBlatt() throws Exception {
        for (int i = 1; i <= 12; i++) {
            todoRepository.save(new Todo("Eintrag " + i, hoch));
        }

        MvcResult ergebnis = mockMvc.perform(get("/").param("blatt", "2")).andReturn();
        var model = ergebnis.getModelAndView().getModel();

        assertEquals(2, model.get("anzahlBlaetter"));
        assertEquals(2, model.get("blatt"));
        assertEquals(2, ((List<?>) model.get("todos")).size());   // 12 - 10 = 2 auf Blatt 2
        assertEquals(12L, model.get("anzahlOffen"));
    }

    @Test
    void bearbeitenSeiteWirdAngezeigt() throws Exception {
        Todo todo = todoRepository.save(new Todo("Lernen", hoch));

        mockMvc.perform(get("/todos/" + todo.getId() + "/bearbeiten"))
                .andExpect(status().isOk())
                .andExpect(view().name("bearbeiten"));
    }

    @Test
    void bearbeitenSpeichertAlleFelder() throws Exception {
        Todo todo = new Todo("Alt", hoch);
        todo.setBeschreibung("alte Notiz");
        todo = todoRepository.save(todo);

        mockMvc.perform(post("/todos/" + todo.getId())
                        .param("titel", " Neu ")
                        .param("prioritaet", "niedrig")
                        .param("faelligkeit", "2030-01-15")
                        .param("beschreibung", ""))
                .andExpect(redirectedUrl("/"));

        Todo geaendert = todoRepository.findById(todo.getId()).orElseThrow();
        assertEquals("Neu", geaendert.getTitel());
        assertEquals("niedrig", geaendert.getPrioritaet().getGewichtung());
        assertEquals(LocalDate.of(2030, 1, 15), geaendert.getFaelligkeit());
        assertNull(geaendert.getBeschreibung());   // leere Notiz entfernt die alte
    }

    @Test
    void bearbeitenMitLeeremTitelAendertNichts() throws Exception {
        Todo todo = todoRepository.save(new Todo("Bleibt", hoch));

        mockMvc.perform(post("/todos/" + todo.getId()).param("titel", "  ").param("prioritaet", "hoch"))
                .andExpect(redirectedUrl("/todos/" + todo.getId() + "/bearbeiten"));

        assertEquals("Bleibt", todoRepository.findById(todo.getId()).orElseThrow().getTitel());
    }
}
