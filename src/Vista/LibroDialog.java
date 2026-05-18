package Vista;

import Enums.Categoria;
import POJOs.Libro;

import javax.swing.*;
import java.awt.*;

public class LibroDialog extends JDialog {

    //Campos de entrada del formulario.
    private final JTextField txtTitulo = new JTextField(20);
    private final JTextField txtAutor = new JTextField(20);
    private final JTextField txtAno = new JTextField(6);
    private final JComboBox<Categoria> comboCategoria = new JComboBox<>(Categoria.values());
    private final JCheckBox chkEstado = new JCheckBox("Leído");

    //Indica si el usuario confirmó (Aceptar) o cerró con Cancelar.
    private boolean aceptado = false;

    //Constructor del diálogo. Recibe la ventana padre (owner) y un libro opcional
    public LibroDialog(Frame owner, Libro libro) {
        //Llama al constructor de JDialog (owner es la ventana principal, "Libro" el título del diálogo
        //y true bloquea el resto de ventanas
        super(owner, "Libro", true);
        //Crea y coloca todos los campos/botones del formulario
        construirUI();
        //Si te pasan un libro, significa que estás editando (no creando)
        if (libro != null) {
            //Rellena los campos del formulario con los datos del libro
            cargarLibro(libro);
        }
        //Ajusta el tamaño del diálogo al tamaño de sus componentes
        pack();
        //Centra el diálogo respecto a la ventana principal
        setLocationRelativeTo(owner);
    }

    //Devuelve si el usuario pulsó Aceptar o no
    public boolean isAceptado() {
        return aceptado;
    }

    //Devuelve el título sin espacios al principio o al final
    public String getTitulo() {
        return txtTitulo.getText().trim();
    }

    //Devuelve el autor sin espacios al principio o al final
    public String getAutor() {
        return txtAutor.getText().trim();
    }

    //Devuelve el año de publicación, teniendo en cuenta los posibles errores
    public int getAnoPub() {
        try {
            //Toma el texto del campo txtAno, le quita los espacios y lo convierte a un número
            return Integer.parseInt(txtAno.getText().trim());
        //Si la conversión falla (no es un número válido) devuelve 0
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    //Método que devuelve la categoría
    public Categoria getCategoria() {
        //El desplegable trabaja con objetos tipo categoría, pero al usar getSelectedItem() devuelve object
        //así que le hacemos un casteo a Categoría
        return (Categoria) comboCategoria.getSelectedItem();
    }

    //Devuelve si la caja del estado está tickada o no
    public boolean isEstado() {
        return chkEstado.isSelected();
    }


    private void construirUI() {
        //Crea un panel con una rejilla flexible (GridBagLayout)
        JPanel panel = new JPanel(new GridBagLayout());
        //Objeto para decir en qué fila/columna va cada componente
        GridBagConstraints gbc = new GridBagConstraints();
        //Añade márgenes de 5px alrededor de cada componente
        gbc.insets = new Insets(5, 5, 5, 5);
        //Alinea todo a la izquierda ("WEST")
        gbc.anchor = GridBagConstraints.WEST;

        //Fila 0: título.
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Título:"), gbc);
        gbc.gridx = 1;
        panel.add(txtTitulo, gbc);

        //Fila 1: autor.
        gbc.gridx = 0;
        //Va yendo a la siguiente columna (++)
        gbc.gridy++;
        panel.add(new JLabel("Autor:"), gbc);
        gbc.gridx = 1;
        panel.add(txtAutor, gbc);

        //Fila 2: año de publicación.
        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Año:"), gbc);
        gbc.gridx = 1;
        panel.add(txtAno, gbc);

        //Fila 3: categoría.
        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Categoría:"), gbc);
        gbc.gridx = 1;
        panel.add(comboCategoria, gbc);

        //Fila 4: estado leído/no leído.
        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Estado:"), gbc);
        gbc.gridx = 1;
        panel.add(chkEstado, gbc);

        //Panel inferior para los botones
        JPanel botones = new JPanel();
        //Crea los botones y los añade al panel
        JButton btnAceptar = new JButton("Aceptar");
        JButton btnCancelar = new JButton("Cancelar");
        botones.add(btnAceptar);
        botones.add(btnCancelar);

        //Agrega un evento al pulsar el botón de aceptar
        btnAceptar.addActionListener(e -> {
            //Valida que no haya campos en blanco
            if (getTitulo().isEmpty() || getAutor().isEmpty()) {
                //Si están en blanco, muestra un mensaje
                JOptionPane.showMessageDialog(this, "Título y autor son obligatorios.");
                return;
            }
            //Valida que el año de publicación sea mayor que cero
            if (getAnoPub() <= 0) {
                //Si no, muestra un mensaje
                JOptionPane.showMessageDialog(this, "Introduce un año válido.");
                return;
            }
            //Si pasa validaciones, marcamos aceptado y cerramos (lo ocultamos).
            aceptado = true;
            setVisible(false);
        });

        //Añadimos el evento al clickar el botón cancelar
        btnCancelar.addActionListener(e -> {
            //Cancelar solo cierra sin aceptar.
            aceptado = false;
            setVisible(false);
        });

        //Define que el diálogo usará un BorderLayout (se divide en zonas:
        //NORTH, SOUTH, CENTER, EAST, WEST)
        getContentPane().setLayout(new BorderLayout());
        //Coloca el panel del formulario en el centro
        getContentPane().add(panel, BorderLayout.CENTER);
        //Coloca el panel de botones abajo del todo
        getContentPane().add(botones, BorderLayout.SOUTH);
    }

    //Método para rellenar los campos con los datos del libro a editar
    private void cargarLibro(Libro libro) {
        txtTitulo.setText(libro.getTitulo());
        txtAutor.setText(libro.getAutor());
        txtAno.setText(String.valueOf(libro.getAnoPub()));
        comboCategoria.setSelectedItem(libro.getCategoria());
        chkEstado.setSelected(libro.isEstado());
    }
}