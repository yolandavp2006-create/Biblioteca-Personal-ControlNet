import Enums.Categoria;
import POJOs.GestorLibros;
import POJOs.Libro;
import java.time.LocalDate;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        int salir = 0;
        Scanner input = new Scanner(System.in);
        GestorLibros g = GestorLibros.getInstance();

        do {
            int opcion;
            System.out.println("Bienvenid@. Elija una opción.");
            System.out.println("1. Añadir Libro");
            System.out.println("2. Modificar Libro");
            System.out.println("3. Eliminar Libro");
            System.out.println("4. Listar Libros");
            System.out.println("5. Filtrar Libros");

            if (!input.hasNextInt()) {
                System.out.println("Error: Opción no válida. Debes introducir un número entero.");
                input.next(); // Limpia las letras/símbolos introducidos
                continue; // Salta el resto del código y vuelve a mostrar el menú
            }
            opcion = input.nextInt();

            switch (opcion) {
                case 1:
                    input.nextLine();
                    System.out.println("-----AÑADIR LIBRO-----");
                    System.out.println("Título:");
                    String titulo = input.nextLine();
                    System.out.println("Autor:");
                    String autor = input.nextLine();
                    int anoPub;
                    while (true) {
                        System.out.println("Año de Publicación:");
                        if (input.hasNextInt()) {
                            anoPub = input.nextInt();
                            if (anoPub < 1900 || anoPub > LocalDate.now().getYear()) {
                                System.out.println("Año introducido no válido, por favor introduzca un año válido.");
                            } else {
                                break;
                            }
                        } else {
                            System.out.println("Error: Debes introducir un número entero.");
                            input.next(); // Limpia la entrada incorrecta (letras, símbolos) para volver a preguntar
                        }
                    }
                    System.out.println("Categoría (1. Ficción, 2. Ciencia, 3. Historia, 4. Terror, 5. Romance, 6. Suspense, 7. Fantasía):");
                    int opCateg = input.nextInt();
                    Categoria categ = null;
                    switch (opCateg) {
                        case 1:
                            categ = Categoria.FICCION;
                            break;
                        case 2:
                            categ = Categoria.CIENCIA;
                            break;
                        case 3:
                            categ = Categoria.HISTORIA;
                            break;
                        case 4:
                            categ = Categoria.TERROR;
                            break;
                        case 5:
                            categ = Categoria.ROMANCE;
                            break;
                        case 6:
                            categ = Categoria.SUSPENSE;
                            break;
                        case 7:
                            categ = Categoria.FANTASIA;
                            break;
                        default:
                            System.out.println("Categoría no válida. Se guardará sin categoría.");
                            break;
                    }

                    System.out.println("Estado (True = Leído, False = No leído)");
                    boolean estado = input.nextBoolean();

                    Libro libro = new Libro(titulo, autor, anoPub, categ, estado);

                    g.addLibro(libro);

                    System.out.println("¡Libro añadido! ¿Desea continuar? (1. Sí, 2. No)");
                    salir = input.nextInt();
                    break;

                case 2:
                    System.out.println("-----MODIFICAR LIBRO-----");
                    System.out.println("Inserte el ID del libro a modificar:");
                    int id = input.nextInt();
                    input.nextLine();

                    System.out.println("Nuevo Título:");
                    String newTitulo = input.nextLine();
                    System.out.println("Nuevo Autor:");
                    String newAutor = input.nextLine();
                    System.out.println("Nuevo Año de Publicación:");
                    int newAnoPub = input.nextInt();
                    System.out.println("Nueva Categoría (1. Ficción, 2. Ciencia, 3. Historia, 4. Terror, 5. Romance, 6. Suspense, 7. Fantasía):");
                    int newOpCateg = input.nextInt();
                    Categoria newCateg = null;
                    switch (newOpCateg) {
                        case 1:
                            newCateg = Categoria.FICCION;
                            break;
                        case 2:
                            newCateg = Categoria.CIENCIA;
                            break;
                        case 3:
                            newCateg = Categoria.HISTORIA;
                            break;
                        case 4:
                            newCateg = Categoria.TERROR;
                            break;
                        case 5:
                            newCateg = Categoria.ROMANCE;
                            break;
                        case 6:
                            newCateg = Categoria.SUSPENSE;
                            break;
                        case 7:
                            newCateg = Categoria.FANTASIA;
                            break;
                        default:
                            System.out.println("Categoría no válida. Se guardará sin categoría.");
                            break;
                    }

                    System.out.println("Nuevo Estado (True = Leído, False = No leído)");
                    boolean newEstado = input.nextBoolean();

                    if (g.modifyLibro(id, newTitulo, newAutor, newAnoPub, newCateg, newEstado)) {
                        System.out.println("Libro modificado correctamente. ¿Desea continuar?");
                        salir = input.nextInt();
                    } else {
                        System.out.println("ID no encontrado. Inténtelo de nuevo.");
                        salir = 0;
                    }
                    break;

                default:
                    System.out.println("Opción no válida. Por favor, introduzca un número correcto.");
                    salir = 0; // Para que el bucle dé otra vuelta
                    break;
            }

        } while (salir != 2);

    }
}
