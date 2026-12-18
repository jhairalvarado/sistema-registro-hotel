package vista;

import com.formdev.flatlaf.FlatClientProperties;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class CobroView extends JDialog {
    private JTextField amountField;
    private JComboBox<String> paymentMethodCombo;
    private JButton saveButton;

    public CobroView(Window owner) {
        super(owner, "Cobro", ModalityType.APPLICATION_MODAL);
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setTitle("Cobro");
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
        gbc.insets = new Insets(0, 0, 5, 0);

        Font mainFont = new Font("Segoe UI", Font.PLAIN, 14);

        JLabel amountLabel = new JLabel("Monto");
        amountLabel.setFont(mainFont);
        mainPanel.add(amountLabel, gbc);

        gbc.insets = new Insets(0, 0, 15, 0);
        amountField = new JTextField("");
        amountField.setFont(mainFont);
        amountField.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 1; borderColor: #808080");
        amountField.setPreferredSize(new Dimension(250, 42));
        mainPanel.add(amountField, gbc);

        gbc.insets = new Insets(0, 0, 5, 0);
        JLabel paymentLabel = new JLabel("Metodo de Pago");
        paymentLabel.setFont(mainFont);
        mainPanel.add(paymentLabel, gbc);

        gbc.insets = new Insets(0, 0, 25, 0);
        paymentMethodCombo = new JComboBox<>(new String[] { "Efectivo", "Tarjeta", "Yape", "Plin" });
        paymentMethodCombo.setFont(mainFont);
        paymentMethodCombo.putClientProperty(FlatClientProperties.STYLE,
                "arc: 12; borderWidth: 1; borderColor: #808080");
        paymentMethodCombo.setPreferredSize(new Dimension(250, 42));
        paymentMethodCombo.setBackground(Color.WHITE);
        mainPanel.add(paymentMethodCombo, gbc);

        gbc.insets = new Insets(10, 0, 0, 0);
        saveButton = new JButton("Guardar");
        saveButton.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        saveButton.setForeground(Color.WHITE);
        saveButton.setBackground(Color.BLACK);
        saveButton.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0; focusWidth: 0");
        saveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveButton.setPreferredSize(new Dimension(250, 50));
        mainPanel.add(saveButton, gbc);

        add(mainPanel, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                amountField.requestFocusInWindow();
            }
        });

        pack();
        setLocationRelativeTo(getOwner());
    }

    public JTextField getAmountField() {
        return amountField;
    }

    public JComboBox<String> getPaymentMethodCombo() {
        return paymentMethodCombo;
    }

    public JButton getSaveButton() {
        return saveButton;
    }
}
