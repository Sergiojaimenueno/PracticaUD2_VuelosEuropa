package gui;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Properties;

public class Modelo {
    private Connection conexion;
    private String puerto;
    private String ip;
    private String user;
    private String password;
    private String adminPassword;

    public Modelo() throws IOException {
        getPropValues();
    }

    private void getPropValues() throws IOException {
        Properties prop = new Properties();
        try (FileInputStream inputStream = new FileInputStream("config.properties")) {
            prop.load(inputStream);
        }
        ip = prop.getProperty("ip");
        puerto = prop.getProperty("puerto", "3306");
        user = prop.getProperty("user");
        password = prop.getProperty("pass");
        adminPassword = prop.getProperty("admin");
    }

    public String getIp() {
        return ip;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }

    public String getAdminPassword() {
        return adminPassword;
    }

    void setPropValues(String ip, String user, String pass, String adminPass) throws IOException {
        // Guardamos en config.properties lo que el usuario ha escrito en el cuadro de Opciones
        Properties prop = new Properties();
        prop.setProperty("ip", ip);
        prop.setProperty("puerto", puerto);   // Elena no tiene puerto: lo conservamos para no perderlo
        prop.setProperty("user", user);
        prop.setProperty("pass", pass);
        prop.setProperty("admin", adminPass);
        try (FileOutputStream out = new FileOutputStream("config.properties")) {
            prop.store(out, null);
        }
        this.ip = ip;
        this.user = user;
        this.password = pass;
        this.adminPassword = adminPass;
    }

    void conectar() throws SQLException, IOException {
        try {
            // Si la base agenciavuelos ya existe, conectamos directamente a ella
            conexion = DriverManager.getConnection(
                    "jdbc:mysql://" + ip + ":" + puerto + "/agenciavuelos", user, password);
        } catch (SQLException e) {
            // Si no existe, conectamos al servidor SIN base de datos
            // (Elena vuelve a poner /mibase aqui y por eso su base nunca se crea)
            conexion = DriverManager.getConnection(
                    "jdbc:mysql://" + ip + ":" + puerto + "/", user, password);
            // y ejecutamos el script, que hace CREATE DATABASE y USE agenciavuelos
            crearBaseDatos();
        }
    }

    private void crearBaseDatos() throws IOException, SQLException {
        // Leo el fichero entero y lo separo por las lineas que solo tienen --
        String[] consultas = leerFichero().split("(?m)^--\\s*$");
        // Ejecuto una a una las sentencias
        for (String consulta : consultas) {
            if (!consulta.trim().isEmpty()) {
                PreparedStatement sentencia = conexion.prepareStatement(consulta);
                sentencia.executeUpdate();
                sentencia.close();
            }
        }
    }

    private String leerFichero() throws IOException {
        byte[] datos = Files.readAllBytes(Paths.get("basedatos_java.sql"));
        return new String(datos, StandardCharsets.UTF_8);
    }

    void desconectar() throws SQLException {
        if (conexion != null) {
            conexion.close();
            conexion = null;
        }
    }
}
