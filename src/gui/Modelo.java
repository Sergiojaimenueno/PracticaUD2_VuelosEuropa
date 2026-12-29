package gui;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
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

    void conectar() throws SQLException, IOException {
        if (conexion != null && !conexion.isClosed()) {
            return;
        }

        // Primero conectamos al servidor, porque la base puede no existir todavía.
        String url = "jdbc:mysql://" + ip + ":" + puerto
                + "/?useUnicode=true&characterEncoding=UTF-8&connectTimeout=5000";
        conexion = DriverManager.getConnection(url, user, password);
        try {
            int tablas = contarTablas();
            if (tablas < 5) {
                crearBaseDatos(tablas == 0);
            }
            conexion.setCatalog("agenciavuelos");
        } catch (SQLException | IOException e) {
            desconectar();
            throw e;
        }
    }

    private int contarTablas() throws SQLException {
        String sql = "SELECT COUNT(*) FROM information_schema.tables "
                + "WHERE table_schema = 'agenciavuelos' AND table_name IN "
                + "('ciudades', 'aerolineas', 'vuelos', 'pasajeros', 'reservas')";
        try (Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {
            resultado.next();
            return resultado.getInt(1);
        }
    }

    private void crearBaseDatos(boolean nueva) throws IOException, SQLException {
        // Solo una línea con -- separa sentencias. Las funciones contienen varios ; internos.
        String[] consultas = leerFichero().split("(?m)^--\\s*$");
        try (Statement sentencia = conexion.createStatement()) {
            for (String consulta : consultas) {
                String sql = consulta.trim();
                // En una base parcial solo se recuperan las tablas que faltan.
                if (!sql.isEmpty() && (nueva || sql.startsWith("USE ") || sql.startsWith("CREATE TABLE"))) {
                    sentencia.execute(sql);
                }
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
