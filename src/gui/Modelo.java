package gui;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class Modelo {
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
}
