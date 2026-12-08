package de.todo.todoapp.datenmodell;

import jakarta.persistence.*;

@Entity
@Table(name = "kategorie")
public class Kategorie {

    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, unique = true)
    private String name;

    protected Kategorie() {

    }

    public Kategorie(String name, int id) {
        this.name = name;
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public String getName(){
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
