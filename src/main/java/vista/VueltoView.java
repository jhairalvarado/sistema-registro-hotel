package vista;

import com.formdev.flatlaf.FlatClientProperties;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class VueltoView extends JDialog {
    private JLabel montoVueltoLabel;
    private JButton confirmarButton;
    private double montoVuelto;

    public VueltoView(Window owner, double monto) {
        super(owner, "Entregar Vuelto", ModalityType.APPLICATION_MODAL);
        this.montoVuelto = monto;
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);

        mainPanel.setBorder(new EmptyBorder(40, 50, 40, 50));
        mainPanel.putClientProperty(FlatClientProperties.STYLE, "arc: 20; background: #FFFFFF");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.fill = GridBagConstraints.CENTER;
        gbc.insets = new Insets(0, 0, 30, 0);

        montoVueltoLabel = new JLabel(String.format("Vuelto: %.2f", montoVuelto));
        montoVueltoLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        montoVueltoLabel.setForeground(Color.BLACK);
        mainPanel.add(montoVueltoLabel, gbc);

        gbc.insets = new Insets(10, 0, 0, 0);
        confirmarButton = new JButton("Vuelto Entregado");
        confirmarButton.setFont(new Font("Segoe UI", Font.BOLD, 24));
        confirmarButton.setForeground(Color.WHITE);
        confirmarButton.setBackground(Color.BLACK);
        confirmarButton.putClientProperty(FlatClientProperties.STYLE, "arc: 15; borderWidth: 0; focusWidth: 0");
        confirmarButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        confirmarButton.setPreferredSize(new Dimension(300, 60));
        mainPanel.add(confirmarButton, gbc);

        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setBackground(Color.WHITE);
        contentPane.add(mainPanel, BorderLayout.CENTER);

        add(contentPane, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(getOwner());
    }

    public JButton getConfirmarButton() {
        return confirmarButton;
    }
}
