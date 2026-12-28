package main;

import gui.Controlador;
import gui.Modelo;
import gui.Vista;
import util.Util;

import java.io.IOException;

public class Principal {
    public static void main(String[] args) {
        try {
            Modelo modelo = new Modelo();
            Vista vista = new Vista();
            Controlador controlador = new Controlador(modelo, vista);
        } catch (IOException e) {
            Util.showErrorAlert("No se pudo leer config.properties. Comprueba que esté en la carpeta del proyecto.");
        }
    }
}
