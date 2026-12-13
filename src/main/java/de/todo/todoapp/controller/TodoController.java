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
import java.util.List;
import java.time.LocalDate;

@Controller
public class TodoController {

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
                        Model model) {

        List<Todo> todos = todoRepository.findAllByOrderByPrioritaetSortierungAscFaelligkeitAsc();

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

        model.addAttribute("todos", todos);
        model.addAttribute("prioritaeten", prioritaetRepository.findAllByOrderBySortierungAsc());
        model.addAttribute("kategorien", kategorieRepository.findAllByOrderByNameAsc());

        // Damit die Dropdowns nach dem Filtern die Auswahl behalten
        model.addAttribute("gewaehlteKategorie", kategorie);
        model.addAttribute("gewaehlterStatus", status);

        return "index";
    }

    @PostMapping("/todos")
    public String anlegen(@RequestParam String titel,
                          @RequestParam String prioritaet,
                          @RequestParam(required = false)
                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate faelligkeit,
                          @RequestParam(required = false) String beschreibung,
                          @RequestParam(required = false) Long kategorie) {

        Prioritaet ausgewaehltePrioritaet = prioritaetRepository
                .findById(prioritaet)
                .orElseThrow();

        Todo todo = new Todo(titel, ausgewaehltePrioritaet);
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