package de.todo.todoapp.repository;

import de.todo.todoapp.datenmodell.ToDo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface todoRepository extends JpaRepository<ToDo, Long> {

    // Spring erzeug Abfrage aus Methodennamen:
    // ORDER BY prioritaet.sortierung ASC, faelligkeit ASC
    List<ToDo> findAllByOrderByPrioritaetSortierungAscFaelligkeitAsc();
}