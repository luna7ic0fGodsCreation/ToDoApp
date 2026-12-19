package de.todo.todoapp.repository;

import de.todo.todoapp.datenmodell.Todo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TodoRepository extends JpaRepository<Todo, Long> {

    // Spring erzeug Abfrage aus Methodennamen:
    // ORDER BY faelligkeit ASC, prioritaet.sortierung ASC
    List<Todo> findAllByOrderByFaelligkeitAscPrioritaetSortierungAsc();
}