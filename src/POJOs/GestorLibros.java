package POJOs;
import Enums.*;
import XML.GuardarXML;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GestorLibros {
    // El nombre que se le da al elemento que envuelve los libros en el XML
    @JacksonXmlElementWrapper(localName = "libros")
    //El nombre de cada elemento en el XML
    @JacksonXmlProperty(localName = "libro")
    //La lista de libros será un arraylist de tipo libro
    private ArrayList<Libro> libros;
    //Creamos esta propiedad estática del tipo de la clase inicializada en null para asegurarnos
    //de que se cumple el patrón Singleton (solo se instancia la clase 1 vez)
    private static GestorLibros gestor = null;

    //Constructor de la clase en la cual se inicializa el arraylist de libros, es público ya que sino
    //JacksonXML no podría acceder a él para cargar los datos del XML, pero al ser un Singleton, solo se podrá instanciar una vez a través del método getInstance()
    public GestorLibros() {
        this.libros = new ArrayList<>();
    }

    //Método getInstance() para asegurarnos de que solo se instancia una vez
    public static GestorLibros getInstance() {
        if (gestor == null) gestor = new GestorLibros();
        return gestor;
    }

    //Método que genera los id de forma incremental
    public int generarId() {
        if (libros.isEmpty()) {
            return 1;
        }

        int idMax = 0;

        for (Libro libro : libros) {
            if (libro.getId() > idMax) {
                idMax = libro.getId();
            }
        }

        return idMax + 1;
    }

    //Método para obtener la lista de libros
    public ArrayList<Libro> getLibros() {
        return libros;
    }

    //Método para filtrar por categoría, devuelve un arraylist con los libros que cumplen la condición
    public ArrayList<Libro> filtrarCateg (Categoria categoria) {
        ArrayList<Libro> filtroCateg = new ArrayList<>();
        for (Libro libro : libros) {
            if (libro.getCategoria() == categoria) {
                filtroCateg.add(libro);
            }
        }
        return filtroCateg;
    }

    //Método para filtrar por estado (leído/no leído), devuelve un arraylist con los libros que cumplen la condición
    public ArrayList<Libro> filtroStatus (boolean estado) {
        ArrayList<Libro> filtroStatus = new ArrayList<>();
        for (Libro libro : libros) {
            if (libro.isEstado() == estado) {
                filtroStatus.add(libro);
            }
        }
        return filtroStatus;
    }

    //Método para agregar libros, el cual usa el método de generarId() para asignar un id único a cada libro de forma incremental,
    //y luego guarda el estado actualizado en el XML
    public void addLibro (Libro libro) throws Exception {
        int id = generarId();
        libro.setId(id);
        libros.add(libro);
        GuardarXML.guardar(this);
    }

    //Método para eliminar libros
    public boolean deleteLibro (int id) throws Exception {
        for (int i = 0; i < libros.size(); i++) {
            Libro libro = libros.get(i);
            if (libro.getId() == id) {
                libros.remove(i);
                GuardarXML.guardar(this);
                return true;
            }
        }
        return false;
    }

    //Método para modificar libros
    public boolean modifyLibro (int id, String nuevoTitulo, String nuevoAutor, int nuevoAnoPub, Categoria nuevaCateg, boolean nuevoEstado) throws Exception {
        for (Libro libro : libros) {
            if (libro.getId() == id) {
                libro.setTitulo(nuevoTitulo);
                libro.setAutor(nuevoAutor);
                libro.setAnoPub(nuevoAnoPub);
                libro.setCategoria(nuevaCateg);
                libro.setEstado(nuevoEstado);

                GuardarXML.guardar(this);

                return true;
            }
        }
        return false;
    }

}
