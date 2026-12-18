package vista;

import com.formdev.flatlaf.FlatClientProperties;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class CantidadView extends JDialog {
    private JLabel titleLabel;
    private JTextField quantityField;
    private JLabel subTotalLabel;
    private JButton btnGuardar;

    public CantidadView(Window owner) {
        super(owner, "Cantidad", ModalityType.APPLICATION_MODAL);
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setTitle("Cantidad");
        setModal(true);
        setResizable(false);
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(20, 40, 20, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 15, 0);

        titleLabel = new JLabel("Producto");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(titleLabel, gbc);

        quantityField = new JTextField("1");
        quantityField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        quantityField.setHorizontalAlignment(SwingConstants.CENTER);
        quantityField.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 1; borderColor: #808080");
        quantityField.setPreferredSize(new Dimension(200, 50));
        mainPanel.add(quantityField, gbc);

        JPanel subTotalPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        subTotalPanel.setOpaque(false);
        JLabel lblSub = new JLabel("SubTotal: ");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subTotalLabel = new JLabel("0.0");
        subTotalLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        subTotalPanel.add(lblSub);
        subTotalPanel.add(subTotalLabel);
        mainPanel.add(subTotalPanel, gbc);

        gbc.insets = new Insets(10, 0, 0, 0);
        btnGuardar = new JButton("Guardar");
        btnGuardar.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setBackground(Color.BLACK);
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0; focusWidth: 0");
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGuardar.setPreferredSize(new Dimension(200, 50));

        mainPanel.add(btnGuardar, gbc);

        add(mainPanel, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                quantityField.requestFocusInWindow();
            }
        });

        pack();
        setLocationRelativeTo(getOwner());
    }

    @Override
    public void addNotify() {
        super.addNotify();
        SwingUtilities.invokeLater(() -> quantityField.requestFocusInWindow());
    }

    public void setProductName(String name) {
        titleLabel.setText(name);
    }

    public JTextField getQuantityField() {
        return quantityField;
    }

    public void setSubTotal(String subtotal) {
        subTotalLabel.setText(subtotal);
    }

    public JButton getBtnGuardar() {
        return btnGuardar;
    }
}
