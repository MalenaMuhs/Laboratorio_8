
package Biblioteca;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Prestamo {
    private int idPrestamo;
    private int idSocio;
    private String isbn;
    private int nroEjemplar;
    private String fechaPrestamo;
    private String fechaDevolucionPrevista;
    private String fechaDevolucionReal;

    public Prestamo() {
    }
    
    
    public Prestamo(int idPrestamo, int idSocio, String isbn, int nroEjemplar,
                    String fechaPrestamo, String fechaDevolucionPrevista, String fechaDevolucionReal) {
        this.idPrestamo = idPrestamo;
        this.idSocio = idSocio;
        this.isbn = isbn;
        this.nroEjemplar = nroEjemplar;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaDevolucionPrevista = fechaDevolucionPrevista;
        this.fechaDevolucionReal = fechaDevolucionReal;
    }

    public int getIdPrestamo() {
        return idPrestamo;
    }

    public void setIdPrestamo(int idPrestamo) {
        this.idPrestamo = idPrestamo;
    }

    public int getIdSocio() {
        return idSocio;
    }

    public void setIdSocio(int idSocio) {
        this.idSocio = idSocio;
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

    public String getFechaPrestamo() {
        return fechaPrestamo;
    }

    public void setFechaPrestamo(String fechaPrestamo) {
        this.fechaPrestamo = fechaPrestamo;
    }

    public String getFechaDevolucionPrevista() {
        return fechaDevolucionPrevista;
    }

    public void setFechaDevolucionPrevista(String fechaDevolucionPrevista) {
        this.fechaDevolucionPrevista = fechaDevolucionPrevista;
    }

    public String getFechaDevolucionReal() {
        return fechaDevolucionReal;
    }

    public void setFechaDevolucionReal(String fechaDevolucionReal) {
        this.fechaDevolucionReal = fechaDevolucionReal;
    }
    
    
    public static void listarPrestamos() {
        String sql = "SELECT p.`id_prestamo`, p.`id_socio`, s.`nombre` AS `nombre_socio`, " +
                     "p.`ISBN`, l.`titulo`, p.`nro_ejemplar`, " +
                     "p.`fecha_prestamo`, p.`fecha_devolucion_prevista`, p.`fecha_devolucion_real` " +
                     "FROM `PRESTAMO` p " +
                     "JOIN `SOCIO` s ON p.`id_socio` = s.`id_socio` " +
                     "JOIN `LIBRO` l ON p.`ISBN` = l.`ISBN` " +
                     "ORDER BY p.`id_prestamo`";

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = Conexion.conectar();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();

            System.out.println("\n--- LISTADO DE PRESTAMOS ---");
            while (rs.next()) {
                String devReal = rs.getString("fecha_devolucion_real");
                if (devReal == null) {
                    devReal = "PENDIENTE";
                }
                System.out.println(
                    "#" + rs.getInt("id_prestamo") +
                    " | Socio: " + rs.getString("nombre_socio") + " (ID " + rs.getInt("id_socio") + ")" +
                    " | Libro: " + rs.getString("titulo") + " [" + rs.getString("ISBN") + " #" + rs.getInt("nro_ejemplar") + "]" +
                    " | Prestado: " + rs.getString("fecha_prestamo") +
                    " | Previsto: " + rs.getString("fecha_devolucion_prevista") +
                    " | Devuelto: " + devReal
                );
            }
        } catch (Exception e) {
            System.out.println("Error al listar prestamos: " + e.getMessage());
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

    public static void registrarPrestamo(int idSocio, String isbn, int nroEjemplar,
                                         String fechaPrestamo, String fechaPrevista) {
        if (!Socio.existeSocioPorId(idSocio)) {
            System.out.println("No existe el socio con ID: " + idSocio);
            return;
        }
        if (!Ejemplar.existeEjemplar(isbn, nroEjemplar)) {
            System.out.println("No existe el ejemplar #" + nroEjemplar + " del ISBN " + isbn);
            return;
        }

        String sqlInsert = "INSERT INTO `PRESTAMO` (`id_socio`, `ISBN`, `nro_ejemplar`, `fecha_prestamo`, `fecha_devolucion_prevista`, `fecha_devolucion_real`) " +
                           "VALUES (?, ?, ?, ?, ?, NULL)";

        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = Conexion.conectar();
            ps = con.prepareStatement(sqlInsert);

            ps.setInt(1, idSocio);
            ps.setString(2, isbn);
            ps.setInt(3, nroEjemplar);
            ps.setDate(4, Date.valueOf(fechaPrestamo));
            ps.setDate(5, Date.valueOf(fechaPrevista));

            int filas = ps.executeUpdate();
            if (filas > 0) {
                Ejemplar.actualizarEstado(isbn, nroEjemplar, "Prestado");
                System.out.println("Prestamo registrado correctamente.");
            }
        } catch (Exception e) {
            System.out.println("Error al registrar prestamo: " + e.getMessage());
        } finally {
            try {
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (Exception e) {
                System.out.println("Error al cerrar: " + e.getMessage());
            }
        }
    }

    public static void registrarDevolucion(int idPrestamo, String fechaDevolucionReal) {
        String sqlBuscar = "SELECT `ISBN`, `nro_ejemplar` FROM `PRESTAMO` WHERE `id_prestamo` = ?";
        String sqlUpdate = "UPDATE `PRESTAMO` SET `fecha_devolucion_real` = ? WHERE `id_prestamo` = ?";

        Connection con = null;
        PreparedStatement psBuscar = null;
        PreparedStatement psUpdate = null;
        ResultSet rs = null;

        try {
            con = Conexion.conectar();

            psBuscar = con.prepareStatement(sqlBuscar);
            psBuscar.setInt(1, idPrestamo);
            rs = psBuscar.executeQuery();

            if (!rs.next()) {
                System.out.println("No existe un prestamo con el ID: " + idPrestamo);
                return;
            }

            String isbn = rs.getString("ISBN");
            int nroEjemplar = rs.getInt("nro_ejemplar");

            psUpdate = con.prepareStatement(sqlUpdate);
            psUpdate.setDate(1, Date.valueOf(fechaDevolucionReal));
            psUpdate.setInt(2, idPrestamo);

            int filas = psUpdate.executeUpdate();
            if (filas > 0) {
                Ejemplar.actualizarEstado(isbn, nroEjemplar, "Disponible");
                System.out.println("Devolucion registrada correctamente.");
            }
        } catch (Exception e) {
            System.out.println("Error al registrar devolucion: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (psBuscar != null) psBuscar.close();
                if (psUpdate != null) psUpdate.close();
                if (con != null) con.close();
            } catch (Exception e) {
                System.out.println("Error al cerrar: " + e.getMessage());
            }
        }
    }
}