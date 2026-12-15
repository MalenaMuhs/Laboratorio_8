
package Biblioteca;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Socio {
    private int idSocio;
    private String nombre;
    private String dni;
    private String telefono;
    private String fechaAlta;

    public Socio(int idSocio, String nombre, String dni, String telefono, String fechaAlta) {
        this.idSocio = idSocio;
        this.nombre = nombre;
        this.dni = dni;
        this.telefono = telefono;
        this.fechaAlta = fechaAlta;
    }

    public Socio() {
    }
    
    
    public Socio(String nombre, String dni, String telefono, String fechaAlta) {
        this.nombre = nombre;
        this.dni = dni;
        this.telefono = telefono;
        this.fechaAlta = fechaAlta;
    }

    public int getIdSocio() {
        return idSocio;
    }

    public void setIdSocio(int idSocio) {
        this.idSocio = idSocio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(String fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    

    public void mostrarInfo() {
        System.out.println(
            this.idSocio + " | " +
            this.nombre + " | DNI: " +
            this.dni + " | Tel: " +
            this.telefono + " | Alta: " +
            this.fechaAlta
        );
    }

    public static void listarSocios() {
        String sql = "SELECT `id_socio`, `nombre`, `DNI`, `telefono`, `fecha_alta` FROM `SOCIO`";

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = Conexion.conectar();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();

            System.out.println("\n--- LISTADO DE SOCIOS ---");
            while (rs.next()) {
                Socio s = new Socio(
                    rs.getInt("id_socio"),
                    rs.getString("nombre"),
                    rs.getString("DNI"),
                    rs.getString("telefono"),
                    rs.getString("fecha_alta")
                );
                s.mostrarInfo();
            }
        } catch (Exception e) {
            System.out.println("Error al listar socios: " + e.getMessage());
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

    public static void buscarPorDni(String dniBuscado) {
        String sql = "SELECT `id_socio`, `nombre`, `DNI`, `telefono`, `fecha_alta` FROM `SOCIO` WHERE `DNI` = ?";

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = Conexion.conectar();
            ps = con.prepareStatement(sql);
            ps.setString(1, dniBuscado);
            rs = ps.executeQuery();

            if (rs.next()) {
                Socio s = new Socio(
                    rs.getInt("id_socio"),
                    rs.getString("nombre"),
                    rs.getString("DNI"),
                    rs.getString("telefono"),
                    rs.getString("fecha_alta")
                );
                System.out.println("\nSocio encontrado:");
                s.mostrarInfo();
            } else {
                System.out.println("No existe un socio con ese DNI.");
            }
        } catch (Exception e) {
            System.out.println("Error al buscar socio: " + e.getMessage());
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

    public static boolean existeSocioPorId(int idSocio) {
        String sql = "SELECT 1 FROM `SOCIO` WHERE `id_socio` = ?";

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = Conexion.conectar();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idSocio);
            rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            System.out.println("Error al verificar socio: " + e.getMessage());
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

    public static void agregarSocio(Socio nuevo) {
        String sql = "INSERT INTO `SOCIO` (`nombre`, `DNI`, `telefono`, `fecha_alta`) VALUES (?, ?, ?, ?)";

        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = Conexion.conectar();
            ps = con.prepareStatement(sql);

            ps.setString(1, nuevo.getNombre());
            ps.setString(2, nuevo.getDni());
            ps.setString(3, nuevo.getTelefono());
            ps.setDate(4, Date.valueOf(nuevo.getFechaAlta()));

            int filas = ps.executeUpdate();
            if (filas > 0) {
                System.out.println("Socio agregado correctamente.");
            } else {
                System.out.println("No se pudo agregar el socio.");
            }
        } catch (Exception e) {
            System.out.println("Error al agregar socio: " + e.getMessage());
        } finally {
            try {
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (Exception e) {
                System.out.println("Error al cerrar: " + e.getMessage());
            }
        }
    }

    public static void actualizarSocio(Socio s) {
        String sql = "UPDATE `SOCIO` SET `nombre` = ?, `DNI` = ?, `telefono` = ?, `fecha_alta` = ? WHERE `id_socio` = ?";

        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = Conexion.conectar();
            ps = con.prepareStatement(sql);

            ps.setString(1, s.getNombre());
            ps.setString(2, s.getDni());
            ps.setString(3, s.getTelefono());
            ps.setDate(4, Date.valueOf(s.getFechaAlta()));
            ps.setInt(5, s.getIdSocio());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                System.out.println("Socio actualizado correctamente.");
            } else {
                System.out.println("No se encontro un socio con ese ID.");
            }
        } catch (Exception e) {
            System.out.println("Error al actualizar socio: " + e.getMessage());
        } finally {
            try {
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (Exception e) {
                System.out.println("Error al cerrar: " + e.getMessage());
            }
        }
    }

    public static void eliminarSocio(int idSocio) {
        String sql = "DELETE FROM `SOCIO` WHERE `id_socio` = ?";

        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = Conexion.conectar();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idSocio);

            int filas = ps.executeUpdate();
            if (filas > 0) {
                System.out.println("Socio eliminado correctamente.");
            } else {
                System.out.println("No se encontro un socio con ese ID.");
            }
        } catch (Exception e) {
            System.out.println("Error al eliminar socio (puede tener prestamos asociados): " + e.getMessage());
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