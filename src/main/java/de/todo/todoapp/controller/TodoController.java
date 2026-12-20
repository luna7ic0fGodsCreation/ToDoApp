package de.todo.todoapp.controller;

import de.todo.todoapp.datenmodell.Kategorie;
import de.todo.todoapp.datenmodell.Prioritaet;
import de.todo.todoapp.datenmodell.Todo;
import de.todo.todoapp.repository.KategorieRepository;
import de.todo.todoapp.repository.PrioritaetRepository;
import de.todo.todoapp.repository.TodoRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.time.LocalDate;

@Controller
public class TodoController {

    // So viele ToDos passen auf ein "Blatt", danach wird umgeblättert
    private static final int TODOS_PRO_BLATT = 10;

    private final TodoRepository todoRepository;
    private final PrioritaetRepository prioritaetRepository;
    private final KategorieRepository kategorieRepository;

    public TodoController(TodoRepository todoRepository,
                          PrioritaetRepository prioritaetRepository, KategorieRepository kategorieRepository) {
        this.todoRepository = todoRepository;
        this.prioritaetRepository = prioritaetRepository;
        this.kategorieRepository = kategorieRepository;
    }

    @GetMapping("/")
    public String liste(@RequestParam(required = false) Long kategorie,
                        @RequestParam(required = false) String status,
                        @RequestParam(defaultValue = "1") int blatt,
                        Model model) {

        List<Todo> todos = todoRepository.findAllByOrderByFaelligkeitAscPrioritaetSortierungAsc();

        // Filter nach Kategorie
        if (kategorie != null) {
            todos = todos.stream()
                    .filter(t -> t.getKategorie() != null
                            && t.getKategorie().getId().equals(kategorie))
                    .toList();
        }

        // Filter nach Status
        if ("offen".equals(status)) {
            todos = todos.stream().filter(t -> !t.isErledigt()).toList();
        } else if ("erledigt".equals(status)) {
            todos = todos.stream().filter(Todo::isErledigt).toList();
        }

        // In die Reihenfolge der Abschnitte bringen (Überfällig, Bald fällig, Später, Ohne Datum, Erledigt).
        // sort() ist stabil: Innerhalb eines Abschnitts bleibt die Sortierung aus dem Repository erhalten.
        List<Todo> sortiert = new ArrayList<>(todos);
        sortiert.sort(Comparator.comparingInt(TodoController::abschnitt));

        // Blättern: nur die ToDos des gewünschten Blatts weitergeben
        int anzahlBlaetter = Math.max(1, (int) Math.ceil(sortiert.size() / (double) TODOS_PRO_BLATT));
        int aktuellesBlatt = Math.min(Math.max(blatt, 1), anzahlBlaetter);
        int von = (aktuellesBlatt - 1) * TODOS_PRO_BLATT;
        int bis = Math.min(von + TODOS_PRO_BLATT, sortiert.size());

        model.addAttribute("todos", sortiert.subList(von, bis));
        model.addAttribute("anzahlOffen", sortiert.stream().filter(t -> !t.isErledigt()).count());
        model.addAttribute("blatt", aktuellesBlatt);
        model.addAttribute("anzahlBlaetter", anzahlBlaetter);
        model.addAttribute("prioritaeten", prioritaetRepository.findAllByOrderBySortierungAsc());
        model.addAttribute("kategorien", kategorieRepository.findAllByOrderByNameAsc());

        // Damit die Dropdowns nach dem Filtern die Auswahl behalten
        model.addAttribute("gewaehlteKategorie", kategorie);
        model.addAttribute("gewaehlterStatus", status);

        return "index";
    }

    // Nummer des Abschnitts, in dem ein ToDo angezeigt wird
    private static int abschnitt(Todo todo) {
        if (todo.isErledigt()) return 4;
        if ("ueberfaellig".equals(todo.getFristStatus())) return 0;
        if ("bald".equals(todo.getFristStatus())) return 1;
        if (todo.getFaelligkeit() != null) return 2;
        return 3;
    }

    @PostMapping("/todos")
    public String anlegen(@RequestParam String titel,
                          @RequestParam String prioritaet,
                          @RequestParam(required = false)
                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate faelligkeit,
                          @RequestParam(required = false) String beschreibung,
                          @RequestParam(required = false) Long kategorie) {

        // Ein Titel nur aus Leerzeichen wird nicht gespeichert
        if (titel.isBlank()) {
            return "redirect:/";
        }

        Prioritaet ausgewaehltePrioritaet = prioritaetRepository
                .findById(prioritaet)
                .orElseThrow();

        Todo todo = new Todo(titel.trim(), ausgewaehltePrioritaet);
        todo.setFaelligkeit(faelligkeit);

        if (beschreibung != null && !beschreibung.isBlank()) {
            todo.setBeschreibung(beschreibung);
        }

        if (kategorie != null) {
            todo.setKategorie(kategorieRepository.findById(kategorie).orElseThrow());
        }

        todoRepository.save(todo);
        return "redirect:/";
    }

    // Seite zum Bearbeiten eines ToDos
    @GetMapping("/todos/{id}/bearbeiten")
    public String bearbeitenSeite(@PathVariable Long id, Model model) {
        model.addAttribute("todo", todoRepository.findById(id).orElseThrow());
        model.addAttribute("prioritaeten", prioritaetRepository.findAllByOrderBySortierungAsc());
        model.addAttribute("kategorien", kategorieRepository.findAllByOrderByNameAsc());
        return "bearbeiten";
    }

    // Änderungen speichern
    @PostMapping("/todos/{id}")
    public String bearbeitenSpeichern(@PathVariable Long id,
                                      @RequestParam String titel,
                                      @RequestParam String prioritaet,
                                      @RequestParam(required = false)
                                      @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate faelligkeit,
                                      @RequestParam(required = false) String beschreibung,
                                      @RequestParam(required = false) Long kategorie) {

        // Leerer Titel: nichts ändern, zurück zur Bearbeiten-Seite
        if (titel.isBlank()) {
            return "redirect:/todos/" + id + "/bearbeiten";
        }

        Todo todo = todoRepository.findById(id).orElseThrow();
        todo.setTitel(titel.trim());
        todo.setPrioritaet(prioritaetRepository.findById(prioritaet).orElseThrow());
        todo.setFaelligkeit(faelligkeit);
        // Leere Notiz bzw. "keine" Kategorie entfernen den bisherigen Wert
        todo.setBeschreibung(beschreibung == null || beschreibung.isBlank() ? null : beschreibung.trim());
        todo.setKategorie(kategorie == null ? null : kategorieRepository.findById(kategorie).orElseThrow());

        todoRepository.save(todo);
        return "redirect:/";
    }

    @PostMapping("/todos/{id}/erledigt")
    public String erledigtUmschalten(@PathVariable Long id) {
        Todo todo = todoRepository.findById(id).orElseThrow();
        todo.setErledigt(!todo.isErledigt());   // true ↔ false
        todoRepository.save(todo);
        return "redirect:/";
    }

    @PostMapping("/todos/{id}/loeschen")
    public String loeschen(@PathVariable Long id) {
        todoRepository.deleteById(id);
        return "redirect:/";
    }

    @PostMapping("/kategorien")
    public String kategorieAnlegen(@RequestParam String name) {
        String bereinigt = name.trim();
        if (!bereinigt.isEmpty() && !kategorieRepository.existsByNameIgnoreCase(bereinigt)) {
            kategorieRepository.save(new Kategorie(bereinigt));
        }
        return "redirect:/";
    }

    @PostMapping("/kategorien/{id}/loeschen")
    public String kategorieLoeschen(@PathVariable Long id) {
        kategorieRepository.deleteById(id);
        return "redirect:/";
    }
}