package vista;

import com.formdev.flatlaf.FlatClientProperties;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class CambioHabitacionView extends JDialog {
    private JTextField roomNumberField;
    private JButton changeButton;

    public CambioHabitacionView(Window owner) {
        super(owner, "Cambio de habitación", ModalityType.APPLICATION_MODAL);
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        JLabel titleLabel = new JLabel("Cambio de habitacion");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        roomNumberField = new JTextField();
        roomNumberField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        roomNumberField.setHorizontalAlignment(JTextField.CENTER);
        roomNumberField.putClientProperty(FlatClientProperties.STYLE, "arc: 5; borderWidth: 1; borderColor: #A0A0A0; margin: 2, 2, 2, 2");
        roomNumberField.setMaximumSize(new Dimension(280, 45));
        roomNumberField.setPreferredSize(new Dimension(280, 45));
        roomNumberField.setAlignmentX(Component.CENTER_ALIGNMENT);

        changeButton = new JButton("Realizar cambio");
        changeButton.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        changeButton.setForeground(Color.WHITE);
        changeButton.setBackground(Color.BLACK);
        changeButton.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0; focusWidth: 0");
        changeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        changeButton.setMaximumSize(new Dimension(280, 50));
        changeButton.setPreferredSize(new Dimension(280, 50));
        changeButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(roomNumberField);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(changeButton);

        add(mainPanel, BorderLayout.CENTER);

        JPanel sidePanel = new JPanel();
        sidePanel.setBackground(Color.BLACK);
        sidePanel.setPreferredSize(new Dimension(40, 0));
        add(sidePanel, BorderLayout.WEST);

        pack();
        setLocationRelativeTo(getOwner());
        setResizable(false);
    }

    public JTextField getRoomNumberField() {
        return roomNumberField;
    }

    public JButton getChangeButton() {
        return changeButton;
    }
}
