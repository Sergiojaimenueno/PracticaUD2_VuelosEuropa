package gui;

import javax.swing.*;
import java.awt.*;

public class OptionDialog extends JDialog {
    private JPanel panel1;
    JTextField txtIP;
    JTextField txtUsuario;
    JPasswordField pfPass;
    JPasswordField pfAdmin;
    JButton btnOpcionesGuardar;
    private Frame owner;

    public OptionDialog(Frame owner) {
        // true = modal: mientras esta abierto no deja tocar la ventana principal
        super(owner, "Opciones", true);
        this.owner = owner;
        initDialog();
    }

    private void initDialog() {
        this.setContentPane(panel1);
        this.panel1.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        this.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        this.pack();
        this.setSize(this.getWidth() + 200, this.getHeight());
        this.setLocationRelativeTo(owner);
    }
}
