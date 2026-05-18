package Vista;

import Enums.Categoria;
import POJOs.GestorLibros;
import POJOs.Libro;
import XML.LeerXML;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AppSwing {

    //Archivo XML donde se guardan los libros.
    private static final File FILE = new File("libros.xml");

    //Gestor principal de la biblioteca (CRUD + filtros).
    private static GestorLibros gestor;
    //Modelo de la tabla (datos que se muestran en el JTable).
    private static DefaultTableModel model;
    //Lista que refleja lo que se ve en la tabla (puede estar filtrada).
    private static List<Libro> vistaLibros = new ArrayList<>();

    public static void main(String[] args) {

        //Cargar datos desde XML si existe.
        cargarDatos();

        //Crea la ventana principal.
        JFrame frame = new JFrame("CRUD Libros");
        //Establece el tamaño de la ventana.
        frame.setSize(800, 450);
        //Define que la app se cierre al cerrar la ventana.
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        //Crea el modelo con columnas y 0 filas iniciales.
        model = new DefaultTableModel(new Object[]{"ID", "Título", "Autor", "Año", "Categoría", "Estado"}, 0);
        //Crea la tabla usando ese modelo.
        JTable table = new JTable(model);

        //Botones principales del CRUD.
        JButton btnNuevo = new JButton("Nuevo");
        JButton btnModificar = new JButton("Modificar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnFiltrar = new JButton("Filtrar");
        JButton btnLimpiar = new JButton("Limpiar filtros");

        //Desplegable para filtrar por categorías (incluye "Todas").
        JComboBox<String> comboCategoria = new JComboBox<>(crearOpcionesCategoria());
        //Desplegable para filtrar por estado de lectura.
        JComboBox<String> comboEstado = new JComboBox<>(new String[]{"Todos", "Leído", "No leído"});

        //Panel inferior donde se colocan botones y filtros.
        JPanel botones = new JPanel();
        //Añade botones al panel.
        botones.add(btnNuevo);
        botones.add(btnModificar);
        botones.add(btnEliminar);
        //Añade etiqueta y desplegable(combo) de categoría.
        botones.add(new JLabel("Categoría:"));
        botones.add(comboCategoria);
        //Añade etiqueta y combo de estado.
        botones.add(new JLabel("Estado:"));
        botones.add(comboEstado);
        //Añade botones de filtrar y limpiar.
        botones.add(btnFiltrar);
        botones.add(btnLimpiar);

        //Pintar tabla con todos los libros al inicio.
        refreshTable(gestor.getLibros());

        //Acción del boton "Nuevo".
        btnNuevo.addActionListener(e -> {
            //Abrir diálogo vacío para crear un libro.
            LibroDialog dialog = new LibroDialog(frame, null);
            //Muestra el diálogo.
            dialog.setVisible(true);

            //Si el usuario aceptó, se crea el libro.
            if (dialog.isAceptado()) {
                try {
                    //Construye el libro con los datos del diálogo.
                    Libro libro = new Libro(
                            dialog.getTitulo(),
                            dialog.getAutor(),
                            dialog.getAnoPub(),
                            dialog.getCategoria(),
                            dialog.isEstado()
                    );
                    //Guarda el libro en el gestor.
                    gestor.addLibro(libro);
                    //Actualiza la tabla con los datos nuevos.
                    refreshTable(gestor.getLibros());
                } catch (Exception ex) {
                    //Muestra error si algo falla al guardar.
                    JOptionPane.showMessageDialog(frame, "No se pudo guardar el libro.");
                }
            }
        });

        //Acción del botón "Modificar".
        btnModificar.addActionListener(e -> {
            //Editar el libro seleccionado en la tabla.
            int row = table.getSelectedRow();
            //Comprueba que hay una fila válida.
            if (row != -1 && row < vistaLibros.size()) {
                //Obtiene el libro real según la fila visible.
                Libro actual = vistaLibros.get(row);
                //Abre diálogo con datos precargados.
                LibroDialog dialog = new LibroDialog(frame, actual);
                dialog.setVisible(true);

                //Si el usuario aceptó, se modifica el libro.
                if (dialog.isAceptado()) {
                    try {
                        //Actualiza el libro por id.
                        gestor.modifyLibro(
                                actual.getId(),
                                dialog.getTitulo(),
                                dialog.getAutor(),
                                dialog.getAnoPub(),
                                dialog.getCategoria(),
                                dialog.isEstado()
                        );
                        //Refresca la tabla.
                        refreshTable(gestor.getLibros());
                    } catch (Exception ex) {
                        //Muestra error si algo falla al modificar.
                        JOptionPane.showMessageDialog(frame, "No se pudo modificar el libro.");
                    }
                }
            }
        });

        //Acción del botón "Eliminar".
        btnEliminar.addActionListener(e -> {
            //Borrar el libro seleccionado.
            int row = table.getSelectedRow();
            //Comprueba que hay una fila válida.
            if (row != -1 && row < vistaLibros.size()) {
                try {
                    //Obtiene el id del libro seleccionado.
                    int id = vistaLibros.get(row).getId();
                    //Elimina el libro del gestor.
                    gestor.deleteLibro(id);
                    //Actualiza la tabla.
                    refreshTable(gestor.getLibros());
                } catch (Exception ex) {
                    //Muestra error si algo falla al eliminar.
                    JOptionPane.showMessageDialog(frame, "No se pudo eliminar el libro.");
                }
            }
        });

        // Accion del boton "Filtrar".
        btnFiltrar.addActionListener(e -> {
            // Filtrar por categoria y/o estado.
            Categoria categoria = obtenerCategoriaSeleccionada(comboCategoria);
            EstadoFiltro estado = obtenerEstadoSeleccionado(comboEstado);
            // Aplica los filtros y devuelve la lista visible.
            List<Libro> filtrados = aplicarFiltros(categoria, estado);
            // Actualiza la tabla con la lista filtrada.
            refreshTable(filtrados);
        });

        //Acción del botón "Limpiar filtros".
        btnLimpiar.addActionListener(e -> {
            //Quitar filtros y volver a mostrar todo.
            comboCategoria.setSelectedIndex(0);
            comboEstado.setSelectedIndex(0);
            refreshTable(gestor.getLibros());
        });

        //Evento de doble clic sobre la tabla.
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                //Solo se ejecuta con doble clic.
                if (e.getClickCount() == 2) {
                    //Doble clic abre el diálogo de edición.
                    int row = table.getSelectedRow();
                    //Comprueba que hay una fila válida.
                    if (row != -1 && row < vistaLibros.size()) {
                        //Obtiene el libro real de esa fila.
                        Libro actual = vistaLibros.get(row);
                        //Abre el diálogo con los datos cargados.
                        LibroDialog dialog = new LibroDialog(frame, actual);
                        dialog.setVisible(true);

                        //Si el usuario aceptó, guarda cambios.
                        if (dialog.isAceptado()) {
                            try {
                                //Actualiza el libro por id.
                                gestor.modifyLibro(
                                        actual.getId(),
                                        dialog.getTitulo(),
                                        dialog.getAutor(),
                                        dialog.getAnoPub(),
                                        dialog.getCategoria(),
                                        dialog.isEstado()
                                );
                                //Refresca la tabla.
                                refreshTable(gestor.getLibros());
                            } catch (Exception ex) {
                                //Muestra error si falla la edición.
                                JOptionPane.showMessageDialog(frame, "No se pudo modificar el libro.");
                            }
                        }
                    }
                }
            }
        });

        //Define el layout principal de la ventana.
        frame.setLayout(new BorderLayout());
        //Coloca la tabla en el centro con scroll.
        frame.add(new JScrollPane(table), BorderLayout.CENTER);
        //Coloca el panel de botones abajo.
        frame.add(botones, BorderLayout.SOUTH);

        //Muestra la ventana.
        frame.setVisible(true);
    }

    private static void refreshTable(List<Libro> libros) {
        //Guardamos la lista visible y rellenamos la tabla.
        vistaLibros = new ArrayList<>(libros);
        //Limpia la tabla actual.
        model.setRowCount(0);
        //Recorre los libros visibles.
        for (Libro l : vistaLibros) {
            //Convierte el estado boolean a texto.
            String estado;
            if (l.isEstado()) {
                estado = "Leído";
            } else {
                estado = "No leído";
            }
            //Añade una fila al modelo.
            model.addRow(new Object[]{l.getId(), l.getTitulo(), l.getAutor(), l.getAnoPub(), l.getCategoria(), estado});
        }
    }

    //Enum con los estados para el filtrado
    private enum EstadoFiltro {
        //Opcion: no filtrar por estado.
        TODOS,
        //Opcion: solo leídos.
        LEIDO,
        //Opcion: solo no leídos.
        NO_LEIDO
    }

    private static String[] crearOpcionesCategoria() {
        // Crea un array con "Todas" + todas las categorías.
        String[] opciones = new String[Categoria.values().length + 1];
        //Primera posición: "Todas".
        opciones[0] = "Todas";
        //Indice para rellenar el resto.
        int i = 1;
        //Recorre el enum Categoria.
        for (Categoria c : Categoria.values()) {
            //Añade el nombre de la categoría.
            opciones[i++] = c.name();
        }
        return opciones;
    }

    private static Categoria obtenerCategoriaSeleccionada(JComboBox<String> comboCategoria) {
        //Lee el valor seleccionado del combo.
        String valor = (String) comboCategoria.getSelectedItem();
        //Si es null o "Todas", no se filtra por categoria.
        if (valor == null || valor.equals("Todas")) {
            return null;
        }
        //Convierte el texto a Categoria.
        return Categoria.valueOf(valor);
    }

    private static EstadoFiltro obtenerEstadoSeleccionado(JComboBox<String> comboEstado) {
        //Lee el valor seleccionado del combo.
        String valor = (String) comboEstado.getSelectedItem();
        //Si es "Leído", filtro leídos.
        if ("Leído".equals(valor)) {
            return EstadoFiltro.LEIDO;
        }
        //Si es "No leído", filtro no leídos.
        if ("No leído".equals(valor)) {
            return EstadoFiltro.NO_LEIDO;
        }
        //Si es "Todos" u otro, no filtra por estado.
        return EstadoFiltro.TODOS;
    }

    private static List<Libro> aplicarFiltros(Categoria categoria, EstadoFiltro estado) {
        //Combina los resultados de los filtros de categoria y estado.
        List<Libro> resultado = new ArrayList<>(gestor.getLibros());

        //Si hay categoria seleccionada, aplica ese filtro.
        if (categoria != null) {
            resultado = gestor.filtrarCateg(categoria);
        }

        //Si el estado no es TODOS, aplica filtro por estado.
        if (estado != EstadoFiltro.TODOS) {
            //Lista filtrada por estado.
            List<Libro> porEstado = gestor.filtroStatus(estado == EstadoFiltro.LEIDO);
            //Si no hay filtro por categoria, usa el de estado.
            if (categoria == null) {
                resultado = porEstado;
            } else {
                //Si hay ambos filtros, combina listas por id.
                Set<Integer> ids = new HashSet<>();
                // Guarda los ids del filtro por estado.
                for (Libro l : porEstado) {
                    ids.add(l.getId());
                }
                //Crea la lista final combinada.
                List<Libro> combinados = new ArrayList<>();
                // Añade solo los libros que estan en ambas listas.
                for (Libro l : resultado) {
                    if (ids.contains(l.getId())) {
                        combinados.add(l);
                    }
                }
                //Reemplaza el resultado con la lista combinada.
                resultado = combinados;
            }
        }

        return resultado;
    }

    private static void cargarDatos() {
        try {
            //Si existe el XML, carga desde el archivo.
            if (FILE.exists()) {
                gestor = LeerXML.cargar();
            } else {
                //Si no existe, crea un gestor vacio.
                gestor = new GestorLibros();
            }
        } catch (Exception e) {
            //Si hay error leyendo el XML, usa gestor vacio.
            gestor = new GestorLibros();
        }
    }
}
