package org.example;

import java.net.IDN;
import java.sql.*;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main{
    static Scanner sc = new Scanner(System.in);
    static Connection conn;
    static {
        try {
            conn = DriverManager.getConnection("jdbc:sqlite:miBD.db");
            String SQLcreate = """
                CREATE TABLE IF NOT EXISTS USUARIOS(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT,
                edad INTEGER,
                correo TEXT
                );
                """;
            conn.createStatement().execute(SQLcreate);
            System.out.println("Se ha conectado con la base de datos");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) throws SQLException {
        mostrarMenu();
    }

    public static void mostrarMenu() throws SQLException{
        int opcion = 0;
        System.out.println("Elije una opcion:");
        System.out.print("""
                    Salir(0)
                    Mostrar usuarios(1)
                    Insertar usuarios(2)
                    Actualizar usuarios(3)
                    Eliminar usuarios(4)
                    Opcion:
                    """);
        opcion = sc.nextInt();
        if (opcion<0 || opcion>4){
            System.out.println("Elije una opcion correcta");
            mostrarMenu();
        }
        switch (opcion){
            case 0:
                System.out.println("Ha salido del menu. Fin de la operacion");
                break;
            case 1:
                mostrarUsuarios();
                mostrarMenu();
                break;
            case 2:
                insertarUsuarios();
                mostrarMenu();
                break;
            case 3:
                actualizarUsuarios();
                mostrarMenu();
                break;
            case 4:
                eliminarUsuarios();
                mostrarMenu();
                break;
            default:
                System.out.println("Elije una opcion correcta.");
                mostrarMenu();
                break;

        }

    }

    public static void mostrarUsuarios() throws SQLException {
        ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM USUARIOS");
        while (rs.next()){
            System.out.println(
                    rs.getInt("id")+ " - "+
                    rs.getString("nombre")+
                    " - "+rs.getInt("edad")+
                    " - "+rs.getString("correo"));
        }
    }
    public static void insertarUsuarios() throws SQLException{
        sc.nextLine();
        System.out.println("INSERTAR USUARIO");
        System.out.print("Nombre: ");
        String nombre = sc.next();

        System.out.print("Edad: ");
        int edad = sc.nextInt();

        System.out.print("Correo: ");
        String correo =sc.next();

        String SQLinsert = "INSERT INTO USUARIOS (nombre, edad, correo) VALUES (?,?,?)";

        PreparedStatement ps = conn.prepareStatement(SQLinsert);
        ps.setString(1, nombre);
        ps.setInt(2, edad);
        ps.setString(3, correo);
        ps.executeUpdate();

    }
    public static void actualizarUsuarios(){
        sc.nextLine();
        System.out.println("ACTUALIZAR USUARIO");
        System.out.print("Escribe el ID del usuario que deseas actualizar: ");
        int buscarUsuario = sc.nextInt();

        System.out.println("Escribe los nuevos datos");

        System.out.print("Nombre: ");
        String nombre =sc.next();

        System.out.print("Edad: ");
        int edad = sc.nextInt();

        System.out.print("Correo: ");
        String correo =sc.next();

        String SQLupdate = "UPDATE USUARIOS SET nombre=?, edad=?, correo=? WHERE id = ?";
        try(PreparedStatement ps = conn.prepareStatement(SQLupdate);){
            ps.setString(1, nombre);
            ps.setInt(2, edad);
            ps.setString(3, correo);
            ps.setInt(4, buscarUsuario);
            ps.executeUpdate();
        }catch (SQLException sqlException){
            System.out.println("Error en el sql");
        }
    }
    public static void eliminarUsuarios() throws SQLException{
        sc.nextLine();
        System.out.println("ELIMINAR USUARIO");
        System.out.print("Escribe el ID del usuario que deseas eliminar: ");
        int idUsuario = sc.nextInt();
        String SQLselect = "SELECT nombre FROM USUARIOS WHERE id=?";
        PreparedStatement pselect = conn.prepareStatement(SQLselect);
        pselect.setInt(1, idUsuario);
        pselect.executeQuery();

        ResultSet rs = conn.createStatement().executeQuery(SQLselect);
        while (rs.next()){
            System.out.println(rs.getString("nombre"));
        }

        String SQLdelete = "DELETE FROM USUARIOS WHERE id = ?";
        try(PreparedStatement ps = conn.prepareStatement(SQLdelete);){
            ps.setInt(1, idUsuario);
            ps.executeUpdate();
//            System.out.println("Usuario con nombre: "+rs.getString("nombre")+" ha sido eliminado");
        }catch (SQLException sqlException){
            System.out.println("Error en el sql");
        }
    }
}