package gui;

import base.enums.*;
import com.github.lgooddatepicker.components.DatePicker;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.Dimension;

public class Vista extends JFrame {
    JPanel panel1;
    JTabbedPane tabbedPane1;

    // Ciudades
    JPanel JPanelCiudad;
    JTextField txtNombreCiudad;
    JTextField txtPaisCiudad;
    JTextField txtPoblacion;
    JTextField txtCodigoAeropuerto;
    JComboBox<String> comboZonaHoraria;
    JButton btnCiudadesAnadir;
    JButton btnCiudadesModificar;
    JButton btnCiudadesEliminar;
    JTable ciudadesTabla;
    DefaultTableModel dtmCiudades;

    // Aerolíneas
    JPanel JPanelAerolinea;
    JTextField txtNombreAerolinea;
    JTextField txtCodigoIATA;
    JTextField txtPaisAerolinea;
    DatePicker fechaFundacion;
    JTextField txtValoracion;
    JButton btnAerolineasAnadir;
    JButton btnAerolineasModificar;
    JButton btnAerolineasEliminar;
    JTable aerolineasTabla;
    DefaultTableModel dtmAerolineas;

    // Vuelos
    JPanel JPanelVuelo;
    JTextField txtCodigoVuelo;
    JComboBox<String> comboAerolinea;
    JComboBox<String> comboOrigen;
    JComboBox<String> comboDestino;
    DatePicker fechaSalida;
    JTextField txtDuracion;
    JTextField txtPrecio;
    JTextField txtPlazas;
    JButton btnVuelosAnadir;
    JButton btnVuelosModificar;
    JButton btnVuelosEliminar;
    JTable vuelosTabla;
    DefaultTableModel dtmVuelos;

    // Pasajeros
    JPanel JPanelPasajero;
    JTextField txtNombrePasajero;
    JTextField txtApellidos;
    JTextField txtEmail;
    JTextField txtTelefono;
    DatePicker fechaNacimiento;
    JTextField txtNacionalidad;
    JButton btnPasajerosAnadir;
    JButton btnPasajerosModificar;
    JButton btnPasajerosEliminar;
    JTable pasajerosTabla;
    DefaultTableModel dtmPasajeros;

    // Reservas
    JPanel JPanelReserva;
    JComboBox<String> comboPasajero;
    JComboBox<String> comboVuelo;
    DatePicker fechaReserva;
    JTextField txtAsientos;
    JComboBox<String> comboCabina;
    JComboBox<String> comboTarifa;
    JTextField txtPrecioTotal;
    JComboBox<String> comboMetodoPago;
    JButton btnReservasAnadir;
    JButton btnReservasModificar;
    JButton btnReservasEliminar;
    JTable reservasTabla;
    DefaultTableModel dtmReservas;

    // Menú
    JMenuItem itemOpciones;
    JMenuItem itemDesconectar;
    JMenuItem itemSalir;
    OptionDialog optionDialog;

    // Cuadro de diálogo de la contraseña de administrador
    JDialog adminPasswordDialog;
    JButton btnValidate;
    JPasswordField adminPassword;

    public Vista() {
        super("Vuelos Europa");
        initFrame();
    }

    private void initFrame() {
        setContentPane(panel1);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        optionDialog = new OptionDialog(this);
        setMenu();
        setAdminDialog();
        setEnumComboBox();
        setTableModels();
        pack();
        setSize(Math.max(980, getWidth()), Math.max(650, getHeight()));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void setEnumComboBox() {
        for (ZonasHorarias valor : ZonasHorarias.values()) {
            comboZonaHoraria.addItem(valor.getValor());
        }
        comboZonaHoraria.setSelectedIndex(-1);

        for (Cabinas valor : Cabinas.values()) {
            comboCabina.addItem(valor.getValor());
        }
        comboCabina.setSelectedIndex(-1);

        for (Tarifas valor : Tarifas.values()) {
            comboTarifa.addItem(valor.getValor());
        }
        comboTarifa.setSelectedIndex(-1);

        for (MetodosPago valor : MetodosPago.values()) {
            comboMetodoPago.addItem(valor.getValor());
        }
        comboMetodoPago.setSelectedIndex(-1);
    }

    private void setTableModels() {
        dtmCiudades = new DefaultTableModel(new String[]{
                "ID", "Nombre", "País", "Población", "Código de aeropuerto", "Zona horaria"
        }, 0);
        ciudadesTabla.setModel(dtmCiudades);
        ciudadesTabla.setDefaultEditor(Object.class, null);

        dtmAerolineas = new DefaultTableModel(new String[]{
                "ID", "Nombre", "Código de aerolínea", "País", "Fundación", "Valoración"
        }, 0);
        aerolineasTabla.setModel(dtmAerolineas);
        aerolineasTabla.setDefaultEditor(Object.class, null);

        dtmVuelos = new DefaultTableModel(new String[]{
                "ID", "Código de vuelo", "Aerolínea", "Origen", "Destino", "Salida", "Duración (min)", "Precio (€)", "Plazas disponibles"
        }, 0);
        vuelosTabla.setModel(dtmVuelos);
        vuelosTabla.setDefaultEditor(Object.class, null);

        dtmPasajeros = new DefaultTableModel(new String[]{
                "ID", "Nombre", "Apellidos", "Correo electrónico", "Teléfono", "Nacimiento", "Nacionalidad"
        }, 0);
        pasajerosTabla.setModel(dtmPasajeros);
        pasajerosTabla.setDefaultEditor(Object.class, null);

        dtmReservas = new DefaultTableModel(new String[]{
                "ID", "Pasajero", "Vuelo", "Fecha de reserva", "Asientos", "Cabina", "Tarifa", "Precio total (€)", "Método de pago"
        }, 0);
        reservasTabla.setModel(dtmReservas);
        reservasTabla.setDefaultEditor(Object.class, null);
    }

    private void setMenu() {
        JMenuBar barra = new JMenuBar();
        JMenu menu = new JMenu("Archivo");
        itemOpciones = new JMenuItem("Opciones");
        itemOpciones.setActionCommand("Opciones");
        itemDesconectar = new JMenuItem("Desconectar");
        itemDesconectar.setActionCommand("Desconectar");
        itemSalir = new JMenuItem("Salir");
        itemSalir.setActionCommand("Salir");
        menu.add(itemOpciones);
        menu.add(itemDesconectar);
        menu.add(itemSalir);
        barra.add(menu);
        this.setJMenuBar(barra);
    }

    private void setAdminDialog() {
        btnValidate = new JButton("Validar");
        btnValidate.setActionCommand("abrirOpciones");
        adminPassword = new JPasswordField();
        adminPassword.setPreferredSize(new Dimension(100, 26));
        // El JOptionPane muestra el campo de contraseña y el botón Validar
        Object[] options = new Object[]{adminPassword, btnValidate};
        JOptionPane jop = new JOptionPane("Introduce la contraseña",
                JOptionPane.WARNING_MESSAGE, JOptionPane.YES_NO_OPTION, null, options);
        // JDialog modal que contiene ese JOptionPane
        adminPasswordDialog = new JDialog(this, "Opciones", true);
        adminPasswordDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        adminPasswordDialog.setContentPane(jop);
        adminPasswordDialog.pack();
        adminPasswordDialog.setLocationRelativeTo(this);
    }
}
