package de.todo.todoapp.repository;

import de.todo.todoapp.datenmodell.Kategorie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KategorieRepository extends JpaRepository<Kategorie, Long> {

    List<Kategorie> findAllByOrderByNameAsc();

    // Prüft vor dem Speichern, ob es den Namen schon gibt (z. B. "Uni" und "uni")
    boolean existsByNameIgnoreCase(String name);
}
