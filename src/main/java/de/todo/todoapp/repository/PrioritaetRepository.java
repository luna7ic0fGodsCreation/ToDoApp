package de.todo.todoapp.repository;

import de.todo.todoapp.datenmodell.Prioritaet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrioritaetRepository extends JpaRepository<Prioritaet, String> {

    List<Prioritaet> findAllByOrderBySortierungAsc();
}