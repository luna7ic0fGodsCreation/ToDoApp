package de.todo.todoapp.controller;

import de.todo.todoapp.repository.todoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class todoController {

    private final todoRepository toDoRepository;

    // Spring übergibt das Repository automatisch (Constructor Injection)
    public todoController(todoRepository toDoRepository) {
        this.toDoRepository = toDoRepository;
    }

    @GetMapping("/")
    public String liste(Model model) {
        model.addAttribute("todos",
                toDoRepository.findAllByOrderByPrioritaetSortierungAscFaelligkeitAsc());
        return "index";   // → templates/index.html
    }
}