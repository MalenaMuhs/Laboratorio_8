package Biblioteca;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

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
        String sql = "SELECT `PRESTAMO`.`id_prestamo`, `SOCIO`.`nombre`, `LIBRO`.`titulo`, `PRESTAMO`.`nro_ejemplar`, `PRESTAMO`.`fecha_prestamo`, `PRESTAMO`.`fecha_devolucion_prevista`, `PRESTAMO`.`fecha_devolucion_real` FROM `PRESTAMO` JOIN `SOCIO` ON `PRESTAMO`.`id_socio` = `SOCIO`.`id_socio` JOIN `LIBRO` ON `PRESTAMO`.`ISBN` = `LIBRO`.`ISBN` ORDER BY `PRESTAMO`.`id_prestamo`";

        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int cantColumnas = meta.getColumnCount();

            System.out.println("\n--- LISTADO DE PRÉSTAMOS ---");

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
                    Object valor = rs.getObject(i);
                    if ("fecha_devolucion_real".equalsIgnoreCase(meta.getColumnName(i)) && valor == null) {
                        valor = "Pendiente";
                    }
                    System.out.print(valor);
                    if (i < cantColumnas) {
                        System.out.print(" | ");
                    }
                }
                System.out.println();
            }

            if (!hayRegistros) {
                System.out.println("No hay préstamos registrados.");
            }
        } catch (SQLException e) {
            System.out.println("Error al listar préstamos: " + e.getMessage());
        }
    }

    public static void registrarPrestamo(int idSocio, String isbn, int nroEjemplar, String fechaPrestamo, String fechaPrevista) {
        String sqlInsert = "INSERT INTO `PRESTAMO` (`id_socio`, `ISBN`, `nro_ejemplar`, `fecha_prestamo`, `fecha_devolucion_prevista`, `fecha_devolucion_real`) VALUES (?, ?, ?, ?, ?, NULL)";
        String sqlEstado = "UPDATE `EJEMPLAR` SET `estado` = 'Prestado' WHERE `ISBN` = ? AND `nro_ejemplar` = ?";

        boolean puedeRegistrar = true;
        Date sqlFechaPrestamo = null;
        Date sqlFechaPrevista = null;

        if (isbn == null || isbn.isBlank()) {
            System.out.println("El ISBN no puede estar vacío.");
            puedeRegistrar = false;
        } else if (!Socio.existeSocioPorId(idSocio)) {
            System.out.println("No existe un socio con el ID: " + idSocio);
            puedeRegistrar = false;
        } else if (!Libro.existeIsbn(isbn)) {
            System.out.println("No se encontró un libro con ese ISBN.");
            puedeRegistrar = false;
        } else {
            String estadoActual = Ejemplar.obtenerEstado(isbn, nroEjemplar);
            if (estadoActual == null) {
                System.out.println("No existe el ejemplar #" + nroEjemplar + " del ISBN " + isbn + ".");
                puedeRegistrar = false;
            } else if (!"Disponible".equalsIgnoreCase(estadoActual)) {
                System.out.println("El ejemplar #" + nroEjemplar + " no está disponible (estado actual: " + estadoActual + ").");
                puedeRegistrar = false;
            }
        }

        if (puedeRegistrar) {
            try {
                DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                LocalDate ldPrestamo = LocalDate.parse(fechaPrestamo, formato);
                LocalDate ldPrevista = LocalDate.parse(fechaPrevista, formato);

                sqlFechaPrestamo = Date.valueOf(ldPrestamo);//tipo fecha
                sqlFechaPrevista = Date.valueOf(ldPrevista);

                if (sqlFechaPrevista.before(sqlFechaPrestamo)) {
                    System.out.println("La fecha prevista de devolución no puede ser anterior a la fecha del préstamo.");
                    puedeRegistrar = false;
                }
            } catch (DateTimeParseException e) {
                System.out.println("Formato de fecha inválido. Debe usar DD/MM/AAAA (ejemplo: 17/12/2026).");
                puedeRegistrar = false;
            }
        }

        if (puedeRegistrar) {
            try (Connection con = Conexion.conectar(); PreparedStatement psInsert = con.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS); PreparedStatement psEstado = con.prepareStatement(sqlEstado)) {

                psInsert.setInt(1, idSocio);
                psInsert.setString(2, isbn);
                psInsert.setInt(3, nroEjemplar);
                psInsert.setDate(4, sqlFechaPrestamo);
                psInsert.setDate(5, sqlFechaPrevista);

                int filas = psInsert.executeUpdate();
                if (filas == 0) {
                    System.out.println("No se pudo registrar el préstamo.");
                } else {
                    psEstado.setString(1, isbn);
                    psEstado.setInt(2, nroEjemplar);
                    psEstado.executeUpdate();

                    try (ResultSet keys = psInsert.getGeneratedKeys()) {
                        if (keys.next()) {
                            System.out.println("Préstamo registrado correctamente con ID: " + keys.getInt(1));
                        } else {
                            System.out.println("Préstamo registrado correctamente.");
                        }
                    }
                }
            } catch (SQLIntegrityConstraintViolationException e) {
                System.out.println("No se pudo registrar el préstamo por una restricción de integridad en la base.");
            } catch (SQLException e) {
                System.out.println("Error al registrar préstamo: " + e.getMessage());
            }
        }
    }

    public static void registrarDevolucion(int idPrestamo) {
        String sqlBuscar = "SELECT `ISBN`, `nro_ejemplar`, `fecha_devolucion_real` FROM `PRESTAMO` WHERE `id_prestamo` = ?";
        String sqlUpdatePrestamo = "UPDATE `PRESTAMO` SET `fecha_devolucion_real` = ? WHERE `id_prestamo` = ?";
        String sqlUpdateEjemplar = "UPDATE `EJEMPLAR` SET `estado` = 'Disponible' WHERE `ISBN` = ? AND `nro_ejemplar` = ?";

        String isbn = null;
        int nroEjemplar = 0;
        boolean puedeDevolver = true;

        try (Connection con = Conexion.conectar()) {
            try (PreparedStatement psBuscar = con.prepareStatement(sqlBuscar)) {
                psBuscar.setInt(1, idPrestamo);

                try (ResultSet rs = psBuscar.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("No existe un préstamo con el ID: " + idPrestamo);
                        puedeDevolver = false;
                    } else {
                        Date fechaRealExistente = rs.getDate("fecha_devolucion_real");
                        if (fechaRealExistente != null) {
                            System.out.println("El préstamo #" + idPrestamo + " ya fue devuelto el " + fechaRealExistente + ".");
                            puedeDevolver = false;
                        } else {
                            isbn = rs.getString("ISBN");
                            nroEjemplar = rs.getInt("nro_ejemplar");
                        }
                    }
                }
            }

            if (puedeDevolver) {
                Date fechaActual = Date.valueOf(LocalDate.now());
                con.setAutoCommit(false);

                try (PreparedStatement psUpdatePrestamo = con.prepareStatement(sqlUpdatePrestamo); PreparedStatement psUpdateEjemplar = con.prepareStatement(sqlUpdateEjemplar)) {

                    psUpdatePrestamo.setDate(1, fechaActual);
                    psUpdatePrestamo.setInt(2, idPrestamo);
                    psUpdatePrestamo.executeUpdate();

                    psUpdateEjemplar.setString(1, isbn);
                    psUpdateEjemplar.setInt(2, nroEjemplar);
                    psUpdateEjemplar.executeUpdate();

                    con.commit();
                    System.out.println("Devolución registrada correctamente (fecha: " + fechaActual + ").");
                } catch (SQLIntegrityConstraintViolationException e) {
                    con.rollback();
                    System.out.println("No se pudo registrar la devolución por una restricción de integridad en la base.");
                } catch (SQLException e) {
                    con.rollback();
                    System.out.println("Error al registrar devolución: " + e.getMessage());
                } finally {
                    con.setAutoCommit(true);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al consultar o registrar devolución: " + e.getMessage());
        }
    }
}
