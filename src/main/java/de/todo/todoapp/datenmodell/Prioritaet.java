package de.todo.todoapp.datenmodell;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "prioritaet")
public class Prioritaet {
    @Id
    @Column(length = 20)
    private String gewichtung;

    @Column(nullable = false, unique = true)
    private int sortierung;

    protected Prioritaet() {

    }

    public Prioritaet(String gewichtung, int sortierung) {
        this.gewichtung = gewichtung;
        this.sortierung = sortierung;
    }

    public String getGewichtung() {
        return gewichtung;
    }

    public int getSortierung() {
        return sortierung;
    }
}

