package Biblioteca;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int opcionPrincipal = -1;

        while (opcionPrincipal != 0) {
            System.out.println("\n================ BIBLIOTECA ================");
            System.out.println("1. Gestionar LIBROS");
            System.out.println("2. Gestionar SOCIOS");
            System.out.println("3. Gestionar EJEMPLARES");
            System.out.println("4. Gestionar PRESTAMOS");
            System.out.println("0. Salir");
            System.out.print("Elegi una opcion: ");

            opcionPrincipal = leerEntero(sc);

            switch (opcionPrincipal) {
                case 1:
                    menuLibros(sc);
                    break;
                case 2:
                    menuSocios(sc);
                    break;
                case 3:
                    menuEjemplares(sc);
                    break;
                case 4:
                    menuPrestamos(sc);
                    break;
                case 0:
                    System.out.println("Saliendo del sistema...");
                    break;
                default:
                    System.out.println("Opcion no valida.");
            }
        }

        sc.close();
    }

    private static int leerEntero(Scanner sc) {
        while (true) {
            String texto = sc.nextLine().trim();
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.print("Ingresa un numero valido: ");
            }
        }
    }

    private static void menuLibros(Scanner sc) {
        int op = -1;
        while (op != 0) {
            System.out.println("\n--- MENU LIBROS ---");
            System.out.println("1. Listar libros");
            System.out.println("2. Buscar libro por ISBN");
            System.out.println("3. Agregar libro");
            System.out.println("4. Modificar libro");
            System.out.println("5. Eliminar libro");
            System.out.println("0. Volver");
            System.out.print("Opcion: ");
            op = leerEntero(sc);

            switch (op) {
                case 1:
                    Libro.listarLibros();
                    break;
                case 2:
                    System.out.print("ISBN: ");
                    Libro.buscarPorIsbn(sc.nextLine().trim());
                    break;
                case 3:
                    System.out.print("ISBN: ");
                    String isbn = sc.nextLine().trim();
                    System.out.print("Titulo: ");
                    String titulo = sc.nextLine().trim();
                    System.out.print("Autor: ");
                    String autor = sc.nextLine().trim();
                    System.out.print("Editorial: ");
                    String editorial = sc.nextLine().trim();
                    System.out.print("Anio de publicacion: ");
                    int anio = leerEntero(sc);
                    Libro.agregarLibro(new Libro(isbn, titulo, autor, editorial, anio));
                    break;
                case 4:
                    System.out.print("ISBN del libro a modificar: ");
                    String isbnMod = sc.nextLine().trim();
                    if (!Libro.existeIsbn(isbnMod)) {
                        System.out.println("No existe ningun libro con el ISBN: " + isbnMod);
                        break;
                    }
                    System.out.print("Nuevo titulo: ");
                    String tituloMod = sc.nextLine().trim();
                    System.out.print("Nuevo autor: ");
                    String autorMod = sc.nextLine().trim();
                    System.out.print("Nueva editorial: ");
                    String editorialMod = sc.nextLine().trim();
                    System.out.print("Nuevo anio de publicacion: ");
                    int anioMod = leerEntero(sc);
                    Libro.actualizarLibro(new Libro(isbnMod, tituloMod, autorMod, editorialMod, anioMod));
                    break;
                case 5:
                    System.out.print("ISBN del libro a eliminar: ");
                    String isbnElim = sc.nextLine().trim();
                    System.out.print("Confirmar eliminacion? (S/N): ");
                    if (sc.nextLine().trim().equalsIgnoreCase("S")) {
                        Libro.eliminarLibro(isbnElim);
                    } else {
                        System.out.println("Eliminacion cancelada.");
                    }
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Opcion no valida.");
            }
        }
    }

    private static void menuSocios(Scanner sc) {
        int op = -1;
        while (op != 0) {
            System.out.println("\n--- MENU SOCIOS ---");
            System.out.println("1. Listar socios");
            System.out.println("2. Buscar socio por DNI");
            System.out.println("3. Agregar socio");
            System.out.println("4. Modificar socio");
            System.out.println("5. Eliminar socio");
            System.out.println("0. Volver");
            System.out.print("Opcion: ");
            op = leerEntero(sc);

            switch (op) {
                case 1:
                    Socio.listarSocios();
                    break;
                case 2:
                    System.out.print("DNI: ");
                    Socio.buscarPorDni(sc.nextLine().trim());
                    break;
                case 3:
                    System.out.print("Nombre: ");
                    String nom = sc.nextLine().trim();
                    System.out.print("DNI: ");
                    String dni = sc.nextLine().trim();
                    System.out.print("Telefono: ");
                    String tel = sc.nextLine().trim();
                    System.out.print("Fecha de alta (AAAA-MM-DD): ");
                    String fecha = sc.nextLine().trim();
                    Socio.agregarSocio(new Socio(nom, dni, tel, fecha));
                    break;
                case 4:
                    System.out.print("ID del socio a modificar: ");
                    int idMod = leerEntero(sc);
                    if (!Socio.existeSocioPorId(idMod)) {
                        System.out.println("No existe ningun socio con el ID: " + idMod);
                        break;
                    }
                    System.out.print("Nuevo nombre: ");
                    String nomMod = sc.nextLine().trim();
                    System.out.print("Nuevo DNI: ");
                    String dniMod = sc.nextLine().trim();
                    System.out.print("Nuevo telefono: ");
                    String telMod = sc.nextLine().trim();
                    System.out.print("Nueva fecha de alta (AAAA-MM-DD): ");
                    String fechaMod = sc.nextLine().trim();
                    Socio.actualizarSocio(new Socio(idMod, nomMod, dniMod, telMod, fechaMod));
                    break;
                case 5:
                    System.out.print("ID del socio a eliminar: ");
                    int idElim = leerEntero(sc);
                    System.out.print("Confirmar eliminacion? (S/N): ");
                    if (sc.nextLine().trim().equalsIgnoreCase("S")) {
                        Socio.eliminarSocio(idElim);
                    } else {
                        System.out.println("Eliminacion cancelada.");
                    }
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Opcion no valida.");
            }
        }
    }

    private static void menuEjemplares(Scanner sc) {
        int op = -1;
        while (op != 0) {
            System.out.println("\n--- MENU EJEMPLARES ---");
            System.out.println("1. Listar ejemplares por ISBN");
            System.out.println("2. Agregar ejemplar");
            System.out.println("3. Cambiar estado de ejemplar");
            System.out.println("4. Eliminar ejemplar");
            System.out.println("0. Volver");
            System.out.print("Opcion: ");
            op = leerEntero(sc);

            switch (op) {
                case 1:
                    System.out.print("ISBN del libro: ");
                    Ejemplar.listarPorLibro(sc.nextLine().trim());
                    break;
                case 2:
                    System.out.print("ISBN del libro: ");
                    String isbn = sc.nextLine().trim();
                    System.out.print("Numero de ejemplar: ");
                    int nro = leerEntero(sc);
                    System.out.print("Estado (Disponible / Prestado): ");
                    String estado = sc.nextLine().trim();
                    Ejemplar.agregarEjemplar(new Ejemplar(isbn, nro, estado));
                    break;
                case 3:
                    System.out.print("ISBN del libro: ");
                    String isbnEst = sc.nextLine().trim();
                    System.out.print("Numero de ejemplar: ");
                    int nroEst = leerEntero(sc);
                    System.out.print("Nuevo estado (Disponible / Prestado): ");
                    String nuevoEst = sc.nextLine().trim();
                    Ejemplar.actualizarEstado(isbnEst, nroEst, nuevoEst);
                    break;
                case 4:
                    System.out.print("ISBN del libro: ");
                    String isbnElim = sc.nextLine().trim();
                    System.out.print("Numero de ejemplar: ");
                    int nroElim = leerEntero(sc);
                    System.out.print("Confirmar eliminacion? (S/N): ");
                    if (sc.nextLine().trim().equalsIgnoreCase("S")) {
                        Ejemplar.eliminarEjemplar(isbnElim, nroElim);
                    } else {
                        System.out.println("Eliminacion cancelada.");
                    }
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Opcion no valida.");
            }
        }
    }

    private static void menuPrestamos(Scanner sc) {
        int op = -1;
        while (op != 0) {
            System.out.println("\n--- MENU PRESTAMOS ---");
            System.out.println("1. Listar prestamos");
            System.out.println("2. Registrar prestamo");
            System.out.println("3. Registrar devolucion");
            System.out.println("0. Volver");
            System.out.print("Opcion: ");
            op = leerEntero(sc);

            switch (op) {
                case 1:
                    Prestamo.listarPrestamos();
                    break;
                case 2:
                    System.out.print("ID del socio: ");
                    int idSocio = leerEntero(sc);
                    System.out.print("ISBN del libro: ");
                    String isbn = sc.nextLine().trim();
                    System.out.print("Numero de ejemplar: ");
                    int nroEj = leerEntero(sc);
                    System.out.print("Fecha prestamo (AAAA-MM-DD): ");
                    String fPrest = sc.nextLine().trim();
                    System.out.print("Fecha devolucion prevista (AAAA-MM-DD): ");
                    String fPrev = sc.nextLine().trim();
                    Prestamo.registrarPrestamo(idSocio, isbn, nroEj, fPrest, fPrev);
                    break;
                case 3:
                    System.out.print("ID del prestamo: ");
                    int idPrest = leerEntero(sc);
                    System.out.print("Fecha devolucion real (AAAA-MM-DD): ");
                    String fReal = sc.nextLine().trim();
                    Prestamo.registrarDevolucion(idPrest, fReal);
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Opcion no valida.");
            }
        }
    }
}

