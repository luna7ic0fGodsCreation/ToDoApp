package de.todo.todoapp.datenmodell;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;

@Entity
@Table(name = "todo")
public class ToDo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String titel;

    @Column(length = 500)
    private String beschreibung;

    private LocalDate faelligkeit;

    @Column(nullable = false)
    private boolean erledigt = false;

    // Beziehung ToDo -> Prioritaet (Kardinalitaet: MC zu 1)
    // Viele ToDos koennen dieselbe Prioritaet haben, jedes ToDo hat genau eine.
    // optional = false: Hibernate laesst kein ToDo ohne Prioritaet zu.
    @ManyToOne(optional = false)
    // Fremdschluessel-Spalte "prioritaet_gewichtung" in der Tabelle todo,
    // verweist auf den Primaerschluessel "gewichtung" der Tabelle prioritaet.
    // nullable = false: NOT NULL in der Datenbank.
    @JoinColumn(name = "prioritaet_gewichtung", nullable = false)
    private Prioritaet prioritaet;

    // Beziehung ToDo -> Kategorie (Kardinalitaet: MC zu C)
    // Viele ToDos koennen dieselbe Kategorie haben, ein ToDo hat keine oder eine.
    // Ohne optional = false ist die Kategorie freiwillig.
    @ManyToOne
    // Fremdschluessel-Spalte "kategorie_id" in der Tabelle todo,
    // verweist auf den Primaerschluessel "id" der Tabelle kategorie.
    // Ohne nullable = false darf die Spalte leer (NULL) sein.
    @JoinColumn(name = "kategorie_id")
    // Wird eine Kategorie geloescht, setzt die Datenbank kategorie_id
    // bei allen zugehoerigen ToDos auf NULL (ON DELETE SET NULL).
    // Die ToDos bleiben also erhalten, nur ohne Kategorie.
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Kategorie kategorie;

    protected ToDo() {

    }

    public ToDo(String titel, Prioritaet prioritaet) {
        this.titel = titel;
        this.prioritaet = prioritaet;
    }

    public Long getId() {
        return id;
    }

    public String getTitel() {
        return titel;
    }

    public void setTitel(String titel) {
        this.titel = titel;
    }

    public String getBeschreibung() {
        return beschreibung;
    }

    public void setBeschreibung(String beschreibung) {
        this.beschreibung = beschreibung;
    }

    public LocalDate getFaelligkeit() {
        return faelligkeit;
    }

    public void setFaelligkeit(LocalDate faelligkeit) {
        this.faelligkeit = faelligkeit;
    }

    public boolean isErledigt() {
        return erledigt;
    }

    public void setErledigt(boolean erledigt) {
        this.erledigt = erledigt;
    }

    public Prioritaet getPrioritaet() {
        return prioritaet;
    }

    public void setPrioritaet(Prioritaet prioritaet) {
        this.prioritaet = prioritaet;
    }

    public Kategorie getKategorie() {
        return kategorie;
    }

    public void setKategorie(Kategorie kategorie) {
        this.kategorie = kategorie;
    }
}
