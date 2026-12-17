package Biblioteca;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class Libro {

    private String isbn;
    private String titulo;
    private String autor;
    private String editorial;
    private int anioPublicacion;

    public Libro() {
    }

    public Libro(String isbn, String titulo, String autor, String editorial, int anioPublicacion) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.editorial = editorial;
        this.anioPublicacion = anioPublicacion;
    }

    public void mostrarInfo() {
        System.out.printf("%-8s | %-8s | %-8s | %-8s | %d%n", this.isbn, this.titulo, this.autor, this.editorial, this.anioPublicacion);
    }

public static void listarLibros() {
        String sql = "SELECT `ISBN`, `titulo`, `autor`, `editorial`, `anio_publicacion` FROM `LIBRO` ORDER BY `titulo`";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int cantColumnas = meta.getColumnCount();

            System.out.println("\n--- CATÁLOGO DE LIBROS ---");

            for (int i = 1; i <= cantColumnas; i++) {
                System.out.print(meta.getColumnName(i));
                if (i < cantColumnas) {
                    System.out.print(" | ");
                }
            }
            System.out.println("\n--------------------------------------------------------------------------------------------------------");

            boolean hayRegistros = false;
            while (rs.next()) {
                hayRegistros = true;
                for (int i = 1; i <= cantColumnas; i++) {
                    System.out.print(rs.getObject(i));
                    if (i < cantColumnas) {
                        System.out.print(" | ");
                    }
                }
                System.out.println();
            }

            if (!hayRegistros) {
                System.out.println("No hay libros registrados en la biblioteca.");
            }
        } catch (SQLException e) {
            System.out.println("Error al listar libros: " + e.getMessage());
        }
    }

    public static void buscarPorIsbn(String isbnBuscado) {

        Libro libro = obtenerPorIsbn(isbnBuscado);
        if (libro != null) {
            System.out.println("\nLibro encontrado:");
            System.out.println("ISBN:      " + libro.getIsbn());
            System.out.println("Título:    " + libro.getTitulo());
            System.out.println("Autor:     " + libro.getAutor());
            System.out.println("Editorial: " + libro.getEditorial());
            System.out.println("Año:       " + libro.getAnioPublicacion());
        } else {
            System.out.println("No se encontró un libro con ese ISBN.");
        }
    }

    public static Libro obtenerPorIsbn(String isbnBuscado) {
        String sql = "SELECT `ISBN`, `titulo`, `autor`, `editorial`, `anio_publicacion` FROM `LIBRO` WHERE `ISBN` = ?";
        Libro libro = null;

        if (isbnBuscado == null || isbnBuscado.isBlank()) {
            System.out.println("El ISBN no puede estar vacío.");
        } else {
            try (Connection con = Conexion.conectar();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, isbnBuscado);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        libro = new Libro(
                                rs.getString("ISBN"),
                                rs.getString("titulo"),
                                rs.getString("autor"),
                                rs.getString("editorial"),
                                rs.getInt("anio_publicacion")
                        );
                    }
                }
            } catch (SQLException e) {
                System.out.println("Error al consultar libro: " + e.getMessage());
            }
        }

        return libro;
    }

    public static boolean existeIsbn(String isbn) {
        String sql = "SELECT 1 FROM `LIBRO` WHERE `ISBN` = ?";
        boolean existe = false;

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, isbn);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    existe = true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al verificar ISBN: " + e.getMessage());
        }

        return existe;
    }

    public static boolean tieneEjemplares(String isbn) {
        String sql = "SELECT 1 FROM `EJEMPLAR` WHERE `ISBN` = ?";
        boolean tiene = false;

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, isbn);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    tiene = true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al verificar ejemplares del libro: " + e.getMessage());
        }

        return tiene;
    }

    public static void agregarLibro(Libro nuevoLibro) {
        
        String sql = "INSERT INTO `LIBRO` (`ISBN`, `titulo`, `autor`, `editorial`, `anio_publicacion`) VALUES (?, ?, ?, ?, ?)";
        boolean datosValidos = true;

        if (nuevoLibro == null) {
            System.out.println("El libro no puede ser nulo.");
            datosValidos = false;
        } else if (nuevoLibro.getIsbn() == null || nuevoLibro.getIsbn().isBlank()
                || nuevoLibro.getTitulo() == null || nuevoLibro.getTitulo().isBlank()
                || nuevoLibro.getAutor() == null || nuevoLibro.getAutor().isBlank()
                || nuevoLibro.getEditorial() == null || nuevoLibro.getEditorial().isBlank()) {
            System.out.println("Todos los campos del libro son obligatorios.");
            datosValidos = false;
        } else if (existeIsbn(nuevoLibro.getIsbn())) {
            System.out.println("Ya existe un libro registrado con el ISBN: " + nuevoLibro.getIsbn());
            datosValidos = false;
        }

        if (datosValidos) {
            try (Connection con = Conexion.conectar();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, nuevoLibro.getIsbn());
                ps.setString(2, nuevoLibro.getTitulo());
                ps.setString(3, nuevoLibro.getAutor());
                ps.setString(4, nuevoLibro.getEditorial());
                ps.setInt(5, nuevoLibro.getAnioPublicacion());

                int filas = ps.executeUpdate();
                if (filas > 0) {
                    System.out.println("Libro agregado correctamente.");
                } else {
                    System.out.println("No se pudo agregar el libro.");
                }
            } catch (SQLIntegrityConstraintViolationException e) {
                System.out.println("Ya existe un libro registrado con ese ISBN.");
            } catch (SQLException e) {
                System.out.println("Error al agregar libro: " + e.getMessage());
            }
        }
    }

    public static void actualizarLibro(Libro libroActualizado) {
        String sql = "UPDATE `LIBRO` SET `titulo` = ?, `autor` = ?, `editorial` = ?, `anio_publicacion` = ? WHERE `ISBN` = ?";
        boolean datosValidos = true;

        if (libroActualizado == null) {
            System.out.println("El libro no puede ser nulo.");
            datosValidos = false;
        } else if (libroActualizado.getIsbn() == null || libroActualizado.getIsbn().isBlank()) {
            System.out.println("El ISBN es obligatorio para actualizar el libro.");
            datosValidos = false;
        } else if (libroActualizado.getTitulo() == null || libroActualizado.getTitulo().isBlank()
                || libroActualizado.getAutor() == null || libroActualizado.getAutor().isBlank()
                || libroActualizado.getEditorial() == null || libroActualizado.getEditorial().isBlank()) {
            System.out.println("Título, autor y editorial son obligatorios.");
            datosValidos = false;
        }

        if (datosValidos) {
            try (Connection con = Conexion.conectar();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, libroActualizado.getTitulo());
                ps.setString(2, libroActualizado.getAutor());
                ps.setString(3, libroActualizado.getEditorial());
                ps.setInt(4, libroActualizado.getAnioPublicacion());
                ps.setString(5, libroActualizado.getIsbn());

                int filas = ps.executeUpdate();
                if (filas > 0) {
                    System.out.println("Libro actualizado correctamente.");
                } else {
                    System.out.println("No se encontró un libro con ese ISBN.");
                }
            } catch (SQLException e) {
                System.out.println("Error al actualizar libro: " + e.getMessage());
            }
        }
    }

    public static void eliminarLibro(String isbn) {
        String sqlEjemplares = "DELETE FROM `EJEMPLAR` WHERE `ISBN` = ?";
        String sqlLibro = "DELETE FROM `LIBRO` WHERE `ISBN` = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement psEjemplares = con.prepareStatement(sqlEjemplares);
             PreparedStatement psLibro = con.prepareStatement(sqlLibro)) {

            psEjemplares.setString(1, isbn);
            psEjemplares.executeUpdate();

            psLibro.setString(1, isbn);
            int filasLibro = psLibro.executeUpdate();

            if (filasLibro > 0) {
                System.out.println("Libro eliminado correctamente.");
            } else {
                System.out.println("No se encontró un libro con ese ISBN.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("No se puede eliminar el libro porque tiene ejemplares con préstamos asociados.");
        } catch (SQLException e) {
            System.out.println("Error al eliminar libro: " + e.getMessage());
        }
    }

    //get, set , to string
    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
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

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {
        this.editorial = editorial;
    }

    public int getAnioPublicacion() {
        return anioPublicacion;
    }

    public void setAnioPublicacion(int anioPublicacion) {
        this.anioPublicacion = anioPublicacion;
    }

    @Override
    public String toString() {
        return "Libro{" + "isbn=" + isbn + ", titulo=" + titulo + ", autor=" + autor
                + ", editorial=" + editorial + ", anioPublicacion=" + anioPublicacion + '}';
    }
}
