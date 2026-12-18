package Biblioteca;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL = "jdbc:mysql://localhost:3306/Biblioteca_DB";
    private static final String USER = "root";
    private static final String PASS = "";

    public static Connection conectar() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontro: " + e.getMessage(), e);
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static boolean probarConexion() {
        try (Connection con = conectar()) {
            if (con != null && !con.isClosed()) {
                System.out.println("Conexion exitosa a la base de datos Biblioteca_DB.");
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Error al conectar con la base de datos: " + e.getMessage());
        }
        return false;
    }
}
