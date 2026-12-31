package gui;

import util.Util;

import javax.swing.*;
import java.io.IOException;
import java.sql.SQLException;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.TableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.time.LocalDate;
import java.util.Objects;

public class Controlador implements ActionListener, ListSelectionListener, WindowListener {
    private Modelo modelo;
    private Vista vista;

    public Controlador(Modelo modelo, Vista vista) {
        this.modelo = modelo;
        this.vista = vista;
        setOptions();
        addActionListeners(this);
        addWindowListeners(this);
        try {
            modelo.conectar();
            iniciar();
        } catch (SQLException e) {
            // No cerramos la ventana: asi se puede corregir la conexion desde Archivo > Opciones
            Util.showErrorAlert("No se pudo iniciar agenciavuelos. Comprueba MySQL en XAMPP.\n"
                    + e.getMessage());
        } catch (IOException e) {
            Util.showErrorAlert("No se pudo leer basedatos_java.sql en la carpeta del proyecto.");
            vista.dispose();
        }
    }

    private void setOptions() {
        // Rellenamos el cuadro de Opciones con lo que hay en config.properties
        vista.optionDialog.txtIP.setText(modelo.getIp());
        vista.optionDialog.txtUsuario.setText(modelo.getUser());
        vista.optionDialog.pfPass.setText(modelo.getPassword());
        vista.optionDialog.pfAdmin.setText(modelo.getAdminPassword());
    }

    private void addActionListeners(ActionListener listener) {
        // Botones de las pestañas
        vista.btnCiudadesAnadir.addActionListener(listener);
        vista.btnCiudadesModificar.addActionListener(listener);
        vista.btnCiudadesEliminar.addActionListener(listener);
        vista.btnAerolineasAnadir.addActionListener(listener);
        vista.btnAerolineasModificar.addActionListener(listener);
        vista.btnAerolineasEliminar.addActionListener(listener);
        vista.btnVuelosAnadir.addActionListener(listener);
        vista.btnVuelosModificar.addActionListener(listener);
        vista.btnVuelosEliminar.addActionListener(listener);
        vista.btnPasajerosAnadir.addActionListener(listener);
        vista.btnPasajerosModificar.addActionListener(listener);
        vista.btnPasajerosEliminar.addActionListener(listener);
        vista.btnReservasAnadir.addActionListener(listener);
        vista.btnReservasModificar.addActionListener(listener);
        vista.btnReservasEliminar.addActionListener(listener);
        // Menú y cuadros de diálogo
        vista.itemOpciones.addActionListener(listener);
        vista.itemDesconectar.addActionListener(listener);
        vista.itemSalir.addActionListener(listener);
        vista.btnValidate.addActionListener(listener);
        vista.optionDialog.btnOpcionesGuardar.addActionListener(listener);
    }

    private void addWindowListeners(WindowListener listener) {
        vista.addWindowListener(listener);
    }

    private void iniciar() {
        configurarTabla(vista.ciudadesTabla);
        configurarTabla(vista.aerolineasTabla);
        configurarTabla(vista.vuelosTabla);
        configurarTabla(vista.pasajerosTabla);
        configurarTabla(vista.reservasTabla);
    }

    private void configurarTabla(JTable tabla) {
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();
        try {
            switch (command) {
                case "Opciones":
                    vista.adminPasswordDialog.setVisible(true);
                    break;
                case "Desconectar":
                    modelo.desconectar();
                    break;
                case "Salir":
                    System.exit(0);
                    break;
                case "abrirOpciones":
                    if (String.valueOf(vista.adminPassword.getPassword()).equals(modelo.getAdminPassword())) {
                        vista.adminPassword.setText("");
                        vista.adminPasswordDialog.dispose();
                        vista.optionDialog.setVisible(true);
                    } else {
                        Util.showErrorAlert("La contraseña introducida no es correcta");
                    }
                    break;
                case "guardarOpciones":
                    modelo.setPropValues(vista.optionDialog.txtIP.getText(),
                            vista.optionDialog.txtUsuario.getText(),
                            String.valueOf(vista.optionDialog.pfPass.getPassword()),
                            String.valueOf(vista.optionDialog.pfAdmin.getPassword()));
                    modelo.desconectar();
                    vista.optionDialog.dispose();
                    vista.dispose();
                    // Volvemos a arrancar la aplicacion con la configuracion nueva
                    new Controlador(new Modelo(), new Vista());
                    break;
                // Los casos anadirCiudad, modificarCiudad, eliminarCiudad... van en los siguientes commits
            }
        } catch (SQLException | IOException ex) {
            Util.showErrorAlert("Error: " + ex.getMessage());
        }
    }

    @Override
    public void valueChanged(ListSelectionEvent e) {
        ListSelectionModel seleccion = (ListSelectionModel) e.getSource();
        if (e.getValueIsAdjusting() || seleccion.isSelectionEmpty()) {
            return;
        }

        // Usamos las columnas del modelo aunque el usuario las mueva en la vista.
        int fila = seleccion.getMinSelectionIndex();
        if (seleccion == vista.ciudadesTabla.getSelectionModel()) {
            int filaModelo = vista.ciudadesTabla.convertRowIndexToModel(fila);
            TableModel tabla = vista.ciudadesTabla.getModel();
            vista.txtNombreCiudad.setText(texto(tabla, filaModelo, 1));
            vista.txtPaisCiudad.setText(texto(tabla, filaModelo, 2));
            vista.txtPoblacion.setText(texto(tabla, filaModelo, 3));
            vista.txtCodigoAeropuerto.setText(texto(tabla, filaModelo, 4));
            vista.comboZonaHoraria.setSelectedItem(valorCombo(tabla, filaModelo, 5));
        } else if (seleccion == vista.aerolineasTabla.getSelectionModel()) {
            int filaModelo = vista.aerolineasTabla.convertRowIndexToModel(fila);
            TableModel tabla = vista.aerolineasTabla.getModel();
            vista.txtNombreAerolinea.setText(texto(tabla, filaModelo, 1));
            vista.txtCodigoIATA.setText(texto(tabla, filaModelo, 2));
            vista.txtPaisAerolinea.setText(texto(tabla, filaModelo, 3));
            vista.fechaFundacion.setDate(fecha(tabla, filaModelo, 4));
            vista.txtValoracion.setText(texto(tabla, filaModelo, 5));
        } else if (seleccion == vista.vuelosTabla.getSelectionModel()) {
            int filaModelo = vista.vuelosTabla.convertRowIndexToModel(fila);
            TableModel tabla = vista.vuelosTabla.getModel();
            vista.txtCodigoVuelo.setText(texto(tabla, filaModelo, 1));
            vista.comboAerolinea.setSelectedItem(valorCombo(tabla, filaModelo, 2));
            vista.comboOrigen.setSelectedItem(valorCombo(tabla, filaModelo, 3));
            vista.comboDestino.setSelectedItem(valorCombo(tabla, filaModelo, 4));
            vista.fechaSalida.setDate(fecha(tabla, filaModelo, 5));
            vista.txtDuracion.setText(texto(tabla, filaModelo, 6));
            vista.txtPrecio.setText(texto(tabla, filaModelo, 7));
            vista.txtPlazas.setText(texto(tabla, filaModelo, 8));
        } else if (seleccion == vista.pasajerosTabla.getSelectionModel()) {
            int filaModelo = vista.pasajerosTabla.convertRowIndexToModel(fila);
            TableModel tabla = vista.pasajerosTabla.getModel();
            vista.txtNombrePasajero.setText(texto(tabla, filaModelo, 1));
            vista.txtApellidos.setText(texto(tabla, filaModelo, 2));
            vista.txtEmail.setText(texto(tabla, filaModelo, 3));
            vista.txtTelefono.setText(texto(tabla, filaModelo, 4));
            vista.fechaNacimiento.setDate(fecha(tabla, filaModelo, 5));
            vista.txtNacionalidad.setText(texto(tabla, filaModelo, 6));
        } else if (seleccion == vista.reservasTabla.getSelectionModel()) {
            int filaModelo = vista.reservasTabla.convertRowIndexToModel(fila);
            TableModel tabla = vista.reservasTabla.getModel();
            vista.comboPasajero.setSelectedItem(valorCombo(tabla, filaModelo, 1));
            vista.comboVuelo.setSelectedItem(valorCombo(tabla, filaModelo, 2));
            vista.fechaReserva.setDate(fecha(tabla, filaModelo, 3));
            vista.txtAsientos.setText(texto(tabla, filaModelo, 4));
            vista.comboCabina.setSelectedItem(valorCombo(tabla, filaModelo, 5));
            vista.comboTarifa.setSelectedItem(valorCombo(tabla, filaModelo, 6));
            vista.txtPrecioTotal.setText(texto(tabla, filaModelo, 7));
            vista.comboMetodoPago.setSelectedItem(valorCombo(tabla, filaModelo, 8));
        }
    }

    private String texto(TableModel tabla, int fila, int columna) {
        return Objects.toString(tabla.getValueAt(fila, columna), "");
    }

    private String valorCombo(TableModel tabla, int fila, int columna) {
        return Objects.toString(tabla.getValueAt(fila, columna), null);
    }

    private LocalDate fecha(TableModel tabla, int fila, int columna) {
        String valor = texto(tabla, fila, columna);
        return valor.isEmpty() ? null : LocalDate.parse(valor);
    }

    @Override
    public void windowClosing(WindowEvent e) {
        int respuesta = JOptionPane.showConfirmDialog(vista,
                "¿Quieres salir de Vuelos Europa?", "Salir", JOptionPane.YES_NO_OPTION);
        if (respuesta == JOptionPane.YES_OPTION) {
            try {
                modelo.desconectar();
            } catch (SQLException ex) {
                Util.showErrorAlert("Error al cerrar la conexión: " + ex.getMessage());
            }
            vista.dispose();
        }
    }

    @Override
    public void windowOpened(WindowEvent e) {

    }

    @Override
    public void windowClosed(WindowEvent e) {

    }

    @Override
    public void windowIconified(WindowEvent e) {

    }

    @Override
    public void windowDeiconified(WindowEvent e) {

    }

    @Override
    public void windowActivated(WindowEvent e) {

    }

    @Override
    public void windowDeactivated(WindowEvent e) {

    }
}
