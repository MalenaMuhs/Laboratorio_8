package Biblioteca;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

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
        System.out.println(
                this.isbn + " | "
                + this.titulo + " | "
                + this.autor + " | "
                + this.editorial + " | "
                + this.anioPublicacion
        );
    }

    public static void listarLibros() {
        String sql = "SELECT ISBN, titulo, autor, editorial, anio_publicacion FROM LIBRO";

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = Conexion.conectar();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();

            System.out.println("\n--- CATALOGO DE LIBROS ---");
            while (rs.next()) {
                Libro l = new Libro(
                        rs.getString("ISBN"),
                        rs.getString("titulo"),
                        rs.getString("autor"),
                        rs.getString("editorial"),
                        rs.getInt("anio_publicacion")
                );
                l.mostrarInfo();
            }
        } catch (Exception e) {
            System.out.println("Error al listar libros: " + e.getMessage());
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
                if (con != null) {
                    con.close();
                }
            } catch (Exception e) {
                System.out.println("Error al cerrar: " + e.getMessage());
            }
        }
    }

    public static void buscarPorIsbn(String isbnBuscado) {
        String sql = "SELECT ISBN, titulo, autor, editorial, anio_publicacion FROM LIBRO WHERE ISBN = ?";

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = Conexion.conectar();
            ps = con.prepareStatement(sql);
            ps.setString(1, isbnBuscado);
            rs = ps.executeQuery();

            if (rs.next()) {
                Libro l = new Libro(
                        rs.getString("ISBN"),
                        rs.getString("titulo"),
                        rs.getString("autor"),
                        rs.getString("editorial"),
                        rs.getInt("anio_publicacion")
                );
                System.out.println("\nLibro encontrado:");
                l.mostrarInfo();
            } else {
                System.out.println("No existe un libro con ese ISBN.");
            }
        } catch (Exception e) {
            System.out.println("Error al buscar libro: " + e.getMessage());
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
                if (con != null) {
                    con.close();
                }
            } catch (Exception e) {
                System.out.println("Error al cerrar: " + e.getMessage());
            }
        }
    }

    public static void agregarLibro(Libro nuevoLibro) {
        String sql = "INSERT INTO LIBRO (ISBN, titulo, autor, editorial, anio_publicacion) VALUES (?, ?, ?, ?, ?)";

        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = Conexion.conectar();
            ps = con.prepareStatement(sql);

            // Rellenamos cada ? en el orden en que aparece en la consulta SQL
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
        } catch (Exception e) {
            System.out.println("Error al agregar libro: " + e.getMessage());
        } finally {
            try {
                if (ps != null) {
                    ps.close();
                }
                if (con != null) {
                    con.close();
                }
            } catch (Exception e) {
                System.out.println("Error al cerrar: " + e.getMessage());
            }
        }
    }

    public static void actualizarLibro(Libro libroActualizado) {
       String sql = "UPDATE `LIBRO` SET `titulo` = ?, `autor` = ?, `editorial` = ?, `anio_publicacion` = ? WHERE `ISBN` = ?";

        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = Conexion.conectar();
            ps = con.prepareStatement(sql);

            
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
        } catch (Exception e) {
            System.out.println("Error al actualizar libro: " + e.getMessage());
        } finally {
            try {
                if (ps != null) {
                    ps.close();
                }
                if (con != null) {
                    con.close();
                }
            } catch (Exception e) {
                System.out.println("Error al cerrar: " + e.getMessage());
            }
        }
    }

    public static void eliminarLibro(String isbn) {
        String sql = "DELETE FROM LIBRO WHERE ISBN = ?";

        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = Conexion.conectar();
            ps = con.prepareStatement(sql);

            ps.setString(1, isbn);

            int filas = ps.executeUpdate();
            if (filas > 0) {
                System.out.println("Libro eliminado correctamente.");
            } else {
                System.out.println("No se encontró un libro con ese ISBN.");
            }
        } catch (Exception e) {
            System.out.println("Error al eliminar libro: " + e.getMessage());
        } finally {
            try {
                if (ps != null) {
                    ps.close();
                }
                if (con != null) {
                    con.close();
                }
            } catch (Exception e) {
                System.out.println("Error al cerrar: " + e.getMessage());
            }
        }
    }
    
    public static boolean existeIsbn(String isbn) {
        String sql = "SELECT 1 FROM `LIBRO` WHERE `ISBN` = ?";
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = Conexion.conectar();
            ps = con.prepareStatement(sql);
            ps.setString(1, isbn);
            rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            System.out.println("Error al verificar ISBN: " + e.getMessage());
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
        return "Libro{" + "isbn=" + isbn + ", titulo=" + titulo + ", autor=" + autor + ", editorial=" + editorial + ", anioPublicacion=" + anioPublicacion + '}';
    }

}
