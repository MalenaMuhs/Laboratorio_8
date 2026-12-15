
package Biblioteca;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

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

    

    public void mostrarInfo() {
        System.out.println(
            "ISBN: " + this.isbn +
            " | Ejemplar #" + this.nroEjemplar +
            " | Estado: " + this.estado
        );
    }

    public static boolean existeEjemplar(String isbn, int nroEjemplar) {
        String sql = "SELECT 1 FROM `EJEMPLAR` WHERE `ISBN` = ? AND `nro_ejemplar` = ?";

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = Conexion.conectar();
            ps = con.prepareStatement(sql);
            ps.setString(1, isbn);
            ps.setInt(2, nroEjemplar);
            rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            System.out.println("Error al verificar ejemplar: " + e.getMessage());
            return false;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (Exception e) {
                System.out.println("Error al cerrar: " + e.getMessage());
            }
        }
    }

    public static void listarPorLibro(String isbn) {
        String sql = "SELECT `ISBN`, `nro_ejemplar`, `estado` FROM `EJEMPLAR` WHERE `ISBN` = ? ORDER BY `nro_ejemplar`";

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = Conexion.conectar();
            ps = con.prepareStatement(sql);
            ps.setString(1, isbn);
            rs = ps.executeQuery();

            System.out.println("\n--- EJEMPLARES DEL ISBN " + isbn + " ---");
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
                System.out.println("No hay ejemplares registrados para ese ISBN.");
            }
        } catch (Exception e) {
            System.out.println("Error al listar ejemplares: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (Exception e) {
                System.out.println("Error al cerrar: " + e.getMessage());
            }
        }
    }

    public static void agregarEjemplar(Ejemplar nuevo) {
        if (!Libro.existeIsbn(nuevo.getIsbn())) {
            System.out.println("No existe un libro con el ISBN: " + nuevo.getIsbn());
            return;
        }

        String sql = "INSERT INTO `EJEMPLAR` (`ISBN`, `nro_ejemplar`, `estado`) VALUES (?, ?, ?)";

        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = Conexion.conectar();
            ps = con.prepareStatement(sql);

            ps.setString(1, nuevo.getIsbn());
            ps.setInt(2, nuevo.getNroEjemplar());
            ps.setString(3, nuevo.getEstado());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                System.out.println("Ejemplar agregado correctamente.");
            }
        } catch (Exception e) {
            System.out.println("Error al agregar ejemplar: " + e.getMessage());
        } finally {
            try {
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (Exception e) {
                System.out.println("Error al cerrar: " + e.getMessage());
            }
        }
    }

    public static void actualizarEstado(String isbn, int nroEjemplar, String nuevoEstado) {
        String sql = "UPDATE `EJEMPLAR` SET `estado` = ? WHERE `ISBN` = ? AND `nro_ejemplar` = ?";

        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = Conexion.conectar();
            ps = con.prepareStatement(sql);

            ps.setString(1, nuevoEstado);
            ps.setString(2, isbn);
            ps.setInt(3, nroEjemplar);

            int filas = ps.executeUpdate();
            if (filas > 0) {
                System.out.println("Estado del ejemplar actualizado.");
            } else {
                System.out.println("No se encontro ese ejemplar.");
            }
        } catch (Exception e) {
            System.out.println("Error al actualizar estado: " + e.getMessage());
        } finally {
            try {
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (Exception e) {
                System.out.println("Error al cerrar: " + e.getMessage());
            }
        }
    }

    public static void eliminarEjemplar(String isbn, int nroEjemplar) {
        String sql = "DELETE FROM `EJEMPLAR` WHERE `ISBN` = ? AND `nro_ejemplar` = ?";

        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = Conexion.conectar();
            ps = con.prepareStatement(sql);

            ps.setString(1, isbn);
            ps.setInt(2, nroEjemplar);

            int filas = ps.executeUpdate();
            if (filas > 0) {
                System.out.println("Ejemplar eliminado correctamente.");
            } else {
                System.out.println("No se encontro ese ejemplar.");
            }
        } catch (Exception e) {
            System.out.println("Error al eliminar ejemplar (puede tener prestamos asociados): " + e.getMessage());
        } finally {
            try {
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (Exception e) {
                System.out.println("Error al cerrar: " + e.getMessage());
            }
        }
    }
}
