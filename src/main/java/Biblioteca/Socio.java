package Biblioteca;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;

public class Socio {

    private int idSocio;
    private String nombre;
    private String dni;
    private String telefono;
    private String fechaAlta;

    public Socio() {
    }

    public Socio(int idSocio, String nombre, String dni, String telefono, String fechaAlta) {
        this.idSocio = idSocio;
        this.nombre = nombre;
        this.dni = dni;
        this.telefono = telefono;
        this.fechaAlta = fechaAlta;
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
        System.out.printf("%-5d | %-22s | %-10s | %-15s | %s%n",
                this.idSocio,
                this.nombre,
                this.dni,
                this.telefono,
                this.fechaAlta);
    }

    public static void listarSocios() {
        String sql = "SELECT `id_socio`, `nombre`, `DNI`, `telefono`, `fecha_alta` FROM `SOCIO` ORDER BY `id_socio`";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int cantColumnas = meta.getColumnCount();

            System.out.println("\n--- LISTADO DE SOCIOS ---");

            for (int i = 1; i <= cantColumnas; i++) {
                System.out.print(meta.getColumnLabel(i));
                if (i < cantColumnas) {
                    System.out.print(" | ");
                }
            }
            System.out.println("\n--------------------------------------------------------------------------");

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
                System.out.println("No hay socios registrados.");
            }
        } catch (SQLException e) {
            System.out.println("Error al listar socios: " + e.getMessage());
        }
    }

    public static void buscarPorDni(String dniBuscado) {
        String sql = "SELECT `id_socio`, `nombre`, `DNI`, `telefono`, `fecha_alta` FROM `SOCIO` WHERE `DNI` = ?";
        boolean puedeBuscar = true;

        if (dniBuscado == null || dniBuscado.isBlank()) {
            System.out.println("El DNI no puede estar vacío.");
            puedeBuscar = false;
        }

        if (puedeBuscar) {
            try (Connection con = Conexion.conectar();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, dniBuscado);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Socio s = new Socio(
                                rs.getInt("id_socio"),
                                rs.getString("nombre"),
                                rs.getString("DNI"),
                                rs.getString("telefono"),
                                rs.getString("fecha_alta")
                        );
                        System.out.println("\nSocio encontrado:");
                        System.out.println("ID:         " + s.getIdSocio());
                        System.out.println("Nombre:     " + s.getNombre());
                        System.out.println("DNI:        " + s.getDni());
                        System.out.println("Teléfono:   " + s.getTelefono());
                        System.out.println("Fecha alta: " + s.getFechaAlta());
                    } else {
                        System.out.println("No se encontró un socio con ese DNI.");
                    }
                }
            } catch (SQLException e) {
                System.out.println("Error al buscar socio: " + e.getMessage());
            }
        }
    }

    public static Socio obtenerPorId(int idSocio) {
        String sql = "SELECT `id_socio`, `nombre`, `DNI`, `telefono`, `fecha_alta` FROM `SOCIO` WHERE `id_socio` = ?";
        Socio socio = null;

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idSocio);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    socio = new Socio(
                            rs.getInt("id_socio"),
                            rs.getString("nombre"),
                            rs.getString("DNI"),
                            rs.getString("telefono"),
                            rs.getString("fecha_alta")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al consultar socio: " + e.getMessage());
        }

        return socio;
    }

    public static boolean existeSocioPorId(int idSocio) {
        String sql = "SELECT 1 FROM `SOCIO` WHERE `id_socio` = ?";
        boolean existe = false;

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idSocio);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    existe = true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al verificar socio: " + e.getMessage());
        }

        return existe;
    }

    public static boolean existeDni(String dni) {
        String sql = "SELECT 1 FROM `SOCIO` WHERE `DNI` = ?";
        boolean existe = false;

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, dni);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    existe = true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al verificar DNI: " + e.getMessage());
        }

        return existe;
    }

    public static boolean tienePrestamos(int idSocio) {
        String sql = "SELECT COUNT(*) FROM `PRESTAMO` WHERE `id_socio` = ?";
        boolean tiene = false;

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idSocio);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    tiene = rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al verificar préstamos del socio: " + e.getMessage());
            tiene = true;
        }

        return tiene;
    }

    public static void agregarSocio(Socio nuevo) {
        String sql = "INSERT INTO `SOCIO` (`nombre`, `DNI`, `telefono`, `fecha_alta`) VALUES (?, ?, ?, ?)";
        boolean datosValidos = true;
        Date fechaSql = null;

        if (nuevo == null) {
            System.out.println("El socio no puede ser nulo.");
            datosValidos = false;
        } else if (nuevo.getNombre() == null || nuevo.getNombre().isBlank()
                || nuevo.getDni() == null || nuevo.getDni().isBlank()
                || nuevo.getTelefono() == null || nuevo.getTelefono().isBlank()
                || nuevo.getFechaAlta() == null || nuevo.getFechaAlta().isBlank()) {
            System.out.println("Todos los campos del socio son obligatorios.");
            datosValidos = false;
        } else if (existeDni(nuevo.getDni())) {
            System.out.println("Ya existe un socio registrado con el DNI: " + nuevo.getDni());
            datosValidos = false;
        } else {
            try {
                fechaSql = Date.valueOf(nuevo.getFechaAlta());
            } catch (IllegalArgumentException e) {
                System.out.println("Formato de fecha inválido. Debe usar AAAA-MM-DD.");
                datosValidos = false;
            }
        }

        if (datosValidos) {
            try (Connection con = Conexion.conectar();
                 PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, nuevo.getNombre());
                ps.setString(2, nuevo.getDni());
                ps.setString(3, nuevo.getTelefono());
                ps.setDate(4, fechaSql);

                int filas = ps.executeUpdate();
                if (filas > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            System.out.println("Socio agregado correctamente con ID: " + keys.getInt(1));
                        } else {
                            System.out.println("Socio agregado correctamente.");
                        }
                    }
                } else {
                    System.out.println("No se pudo agregar el socio.");
                }
            } catch (SQLIntegrityConstraintViolationException e) {
                System.out.println("Ya existe un socio registrado con ese DNI.");
            } catch (SQLException e) {
                System.out.println("Error al agregar socio: " + e.getMessage());
            }
        }
    }

    public static void actualizarSocio(int idSocio, String nuevoNombre, String nuevoTelefono) {
        String sql = "UPDATE `SOCIO` SET `nombre` = ?, `telefono` = ? WHERE `id_socio` = ?";
        boolean datosValidos = true;

        if (nuevoNombre == null || nuevoNombre.isBlank()
                || nuevoTelefono == null || nuevoTelefono.isBlank()) {
            System.out.println("Nombre y teléfono son obligatorios.");
            datosValidos = false;
        }

        if (datosValidos) {
            try (Connection con = Conexion.conectar();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, nuevoNombre);
                ps.setString(2, nuevoTelefono);
                ps.setInt(3, idSocio);

                int filas = ps.executeUpdate();
                if (filas > 0) {
                    System.out.println("Socio actualizado correctamente.");
                } else {
                    System.out.println("No se encontró un socio con ese ID.");
                }
            } catch (SQLException e) {
                System.out.println("Error al actualizar socio: " + e.getMessage());
            }
        }
    }

    public static void eliminarSocio(int idSocio) {
        String sql = "DELETE FROM `SOCIO` WHERE `id_socio` = ?";
        boolean puedeEliminar = true;

        if (!existeSocioPorId(idSocio)) {
            System.out.println("No se encontró un socio con el ID: " + idSocio);
            puedeEliminar = false;
        } else if (tienePrestamos(idSocio)) {
            System.out.println("No se puede eliminar el socio porque posee préstamos asociados.");
            puedeEliminar = false;
        }

        if (puedeEliminar) {
            try (Connection con = Conexion.conectar();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, idSocio);

                int filas = ps.executeUpdate();
                if (filas > 0) {
                    System.out.println("Socio eliminado correctamente.");
                } else {
                    System.out.println("No se encontró un socio con ese ID.");
                }
            } catch (SQLIntegrityConstraintViolationException e) {
                System.out.println("No se puede eliminar el socio porque posee préstamos asociados.");
            } catch (SQLException e) {
                System.out.println("Error al eliminar socio: " + e.getMessage());
            }
        }
    }
}
