
package Biblioteca;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    //
    static final String DRIVER = "com.mysql.cj.jdbc.Driver";//MYSQL
    static final String URL = "jdbc:mysql://localhost:3306/Biblioteca_DB";
    static final String USER = "root";
    static final String PASS = "";

    public static Connection conectar() throws SQLException, ClassNotFoundException {
        //advertencia para el try de donde lo llame
        //base de datos MYSQL 
        Class.forName(DRIVER);
        //devuelve la conexion 
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
