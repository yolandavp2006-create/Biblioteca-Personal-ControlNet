package POJOs;
import Enums.*;

import java.time.LocalDate;
import java.util.Objects;

public class Libro {

    private int id;
    private String titulo;
    private String autor;
    private int anoPub;
    private Categoria categoria;
    private boolean estado;

    public Libro() {
        this.id = 0;
        this.titulo = "";
        this.autor = "";
        this.anoPub = 0;
        this.categoria = null;
        this.estado = false;
    }

    public Libro (String titulo, String autor, int anoPub, Categoria categoria, boolean estado) {
        this.id = 0;
        this.titulo = titulo;
        this.autor = autor;
        if (anoPub >= 1900 && anoPub <= LocalDate.now().getYear()) {
            this.anoPub = anoPub;
        } else {
            this.anoPub = 0;
            System.out.println("Año de publicación inválido. Por favor, inserte un valor correcto.");
        }
        this.categoria = categoria;
        this.estado = estado;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public int getAnoPub() {
        return anoPub;
    }

    public void setAnoPub(int anoPub) {
        this.anoPub = anoPub;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Libro libro)) return false;
        return anoPub == libro.anoPub && Objects.equals(titulo, libro.titulo) && Objects.equals(autor, libro.autor) && categoria == libro.categoria && estado == libro.estado;
    }
}
