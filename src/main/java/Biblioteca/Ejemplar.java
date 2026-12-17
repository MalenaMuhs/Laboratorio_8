package Biblioteca;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class Ejemplar {

    private String isbn;
    private int nroEjemplar;
    private String estado;

    public Ejemplar() {
    }

    public Ejemplar(String isbn, int nroEjemplar, String estado) {
        this.isbn = isbn;
        this.nroEjemplar = nroEjemplar;
        this.estado = estado;
    }

    public void mostrarInfo() {
        System.out.printf("%-12d %s%n", this.nroEjemplar, this.estado);
    }

    public static boolean existeEjemplar(String isbn, int nroEjemplar) {
        String sql = "SELECT 1 FROM `EJEMPLAR` WHERE `ISBN` = ? AND `nro_ejemplar` = ?";
        boolean existe = false;

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, isbn);
            ps.setInt(2, nroEjemplar);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    existe = true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al verificar ejemplar: " + e.getMessage());
        }

        return existe;
    }

    public static String obtenerEstado(String isbn, int nroEjemplar) {
        String sql = "SELECT `estado` FROM `EJEMPLAR` WHERE `ISBN` = ? AND `nro_ejemplar` = ?";
        String estado = null;

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, isbn);
            ps.setInt(2, nroEjemplar);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    estado = rs.getString("estado");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al consultar estado del ejemplar: " + e.getMessage());
        }

        return estado;
    }

    public static void listarPorLibro(String isbn) {
        String sql = "SELECT `ISBN`, `nro_ejemplar`, `estado` FROM `EJEMPLAR` WHERE `ISBN` = ? ORDER BY `nro_ejemplar`";
        boolean puedeListar = true;
        Libro libro = null;

        if (isbn == null || isbn.isBlank()) {
            System.out.println("El ISBN no puede estar vacío.");
            puedeListar = false;
        } else {
            libro = Libro.obtenerPorIsbn(isbn);
            if (libro == null) {
                System.out.println("No se encontró un libro con ese ISBN.");
                puedeListar = false;
            }
        }

        if (puedeListar) {
            try (Connection con = Conexion.conectar();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, isbn);

                try (ResultSet rs = ps.executeQuery()) {
                    System.out.println("\nLibro: " + libro.getTitulo() + "\n");
                    System.out.printf("%-12s %s%n", "Ejemplar", "Estado");
                    System.out.println("-------------------------");

                    boolean hay = false;
                    while (rs.next()) {
                        hay = true;
                        Ejemplar ej = new Ejemplar(
                                rs.getString("ISBN"),
                                rs.getInt("nro_ejemplar"),
                                rs.getString("estado")
                        );
                        ej.mostrarInfo();
                    }

                    if (!hay) {
                        System.out.println("No hay ejemplares registrados para ese libro.");
                    }
                }
            } catch (SQLException e) {
                System.out.println("Error al listar ejemplares: " + e.getMessage());
            }
        }
    }

    public static void agregarEjemplar(String isbn, int nroEjemplar) {
        String sql = "INSERT INTO `EJEMPLAR` (`ISBN`, `nro_ejemplar`, `estado`) VALUES (?, ?, ?)";
        boolean puedeAgregar = true;

        if (isbn == null || isbn.isBlank()) {
            System.out.println("El ISBN no puede estar vacío.");
            puedeAgregar = false;
        } else if (!Libro.existeIsbn(isbn)) {
            System.out.println("No se encontró un libro con ese ISBN.");
            puedeAgregar = false;
        } else if (existeEjemplar(isbn, nroEjemplar)) {
            System.out.println("Ya existe el ejemplar #" + nroEjemplar + " para el ISBN " + isbn + ".");
            puedeAgregar = false;
        }

        if (puedeAgregar) {
            try (Connection con = Conexion.conectar();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, isbn);
                ps.setInt(2, nroEjemplar);
                ps.setString(3, "Disponible");

                int filas = ps.executeUpdate();
                if (filas > 0) {
                    System.out.println("Ejemplar agregado correctamente con estado Disponible.");
                } else {
                    System.out.println("No se pudo agregar el ejemplar.");
                }
            } catch (SQLIntegrityConstraintViolationException e) {
                System.out.println("Ya existe ese número de ejemplar para el libro indicado.");
            } catch (SQLException e) {
                System.out.println("Error al agregar ejemplar: " + e.getMessage());
            }
        }
    }

    public static void actualizarEstado(String isbn, int nroEjemplar, String nuevoEstado) {
        String sql = "UPDATE `EJEMPLAR` SET `estado` = ? WHERE `ISBN` = ? AND `nro_ejemplar` = ?";
        String estadoNormalizado = null;
        boolean puedeActualizar = true;

        if (isbn == null || isbn.isBlank()) {
            System.out.println("El ISBN no puede estar vacío.");
            puedeActualizar = false;
        } else if ("Disponible".equalsIgnoreCase(nuevoEstado)) {
            estadoNormalizado = "Disponible";
        } else if ("Prestado".equalsIgnoreCase(nuevoEstado)) {
            estadoNormalizado = "Prestado";
        } else {
            System.out.println("Estado inválido. Solo se permite 'Disponible' o 'Prestado'.");
            puedeActualizar = false;
        }

        if (puedeActualizar && !Libro.existeIsbn(isbn)) {
            System.out.println("No se encontró un libro con ese ISBN.");
            puedeActualizar = false;
        }

        if (puedeActualizar && !existeEjemplar(isbn, nroEjemplar)) {
            System.out.println("No existe el ejemplar #" + nroEjemplar + " para ese ISBN.");
            puedeActualizar = false;
        }

        if (puedeActualizar) {
            try (Connection con = Conexion.conectar();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, estadoNormalizado);
                ps.setString(2, isbn);
                ps.setInt(3, nroEjemplar);

                int filas = ps.executeUpdate();
                if (filas > 0) {
                    System.out.println("Estado del ejemplar actualizado a " + estadoNormalizado + ".");
                } else {
                    System.out.println("No se encontró ese ejemplar.");
                }
            } catch (SQLException e) {
                System.out.println("Error al actualizar estado: " + e.getMessage());
            }
        }
    }

    public static void eliminarEjemplar(String isbn, int nroEjemplar) {
        String sql = "DELETE FROM `EJEMPLAR` WHERE `ISBN` = ? AND `nro_ejemplar` = ?";
        boolean puedeEliminar = true;

        if (isbn == null || isbn.isBlank()) {
            System.out.println("El ISBN no puede estar vacío.");
            puedeEliminar = false;
        } else if (!existeEjemplar(isbn, nroEjemplar)) {
            System.out.println("No existe el ejemplar #" + nroEjemplar + " para ese ISBN.");
            puedeEliminar = false;
        }

        if (puedeEliminar) {
            try (Connection con = Conexion.conectar();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, isbn);
                ps.setInt(2, nroEjemplar);

                int filas = ps.executeUpdate();
                if (filas > 0) {
                    System.out.println("Ejemplar eliminado correctamente.");
                } else {
                    System.out.println("No se encontró ese ejemplar.");
                }
            } catch (SQLIntegrityConstraintViolationException e) {
                System.out.println("No se puede eliminar el ejemplar porque tiene préstamos asociados.");
            } catch (SQLException e) {
                System.out.println("Error al eliminar ejemplar: " + e.getMessage());
            }
        }
    }

    //get set y tostring
    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public int getNroEjemplar() {
        return nroEjemplar;
    }

    public void setNroEjemplar(int nroEjemplar) {
        this.nroEjemplar = nroEjemplar;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "Ejemplar{" + "isbn=" + isbn + ", nroEjemplar=" + nroEjemplar + ", estado=" + estado + '}';
    }

}
