package vista;

import com.formdev.flatlaf.FlatClientProperties;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class BodegaView extends JDialog {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField productField;
    private JLabel totalLabel;
    private JButton btnEditar;
    private JButton btnEliminar;
    private JButton btnGuardar;

    public BodegaView(Window owner) {
        super(owner, "Bodega", ModalityType.APPLICATION_MODAL);
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setTitle("Bodega");
        setModal(true);
        setResizable(false);
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(20, 40, 20, 40));

        JPanel headerPanel = new JPanel(new GridBagLayout());
        headerPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 5, 0);

        JLabel productLabel = new JLabel("Producto / Codigo");
        productLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        headerPanel.add(productLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 15, 0);
        productField = new JTextField();
        productField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        productField.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 1; borderColor: #808080");
        productField.setPreferredSize(new Dimension(200, 42));
        headerPanel.add(productField, gbc);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        String[] columnNames = { "Producto", "Cantidad", "Subtotal", "Hora", "Fecha" };
        Object[][] data = {};

        tableModel = new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(240, 240, 240));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setSelectionBackground(new Color(220, 220, 220));
        table.setSelectionForeground(Color.BLACK);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new GridBagLayout());
        footerPanel.setOpaque(false);
        footerPanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        GridBagConstraints fgbc = new GridBagConstraints();
        fgbc.fill = GridBagConstraints.HORIZONTAL;
        fgbc.weightx = 1.0;
        fgbc.gridx = 0;

        JPanel totalPanel = new JPanel(new BorderLayout());
        totalPanel.setOpaque(false);
        JLabel lblTotalText = new JLabel("Total: ");
        lblTotalText.setFont(new Font("Segoe UI", Font.BOLD, 16));
        totalLabel = new JLabel("0.0");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        totalPanel.add(lblTotalText, BorderLayout.WEST);
        totalPanel.add(totalLabel, BorderLayout.EAST);

        footerPanel.add(totalPanel, fgbc);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(15, 0, 0, 0));

        btnEditar = createButton("Editar");
        btnEliminar = createButton("Eliminar");
        btnGuardar = createButton("Guardar");

        buttonPanel.add(btnEditar);
        buttonPanel.add(btnEliminar);
        buttonPanel.add(btnGuardar);

        fgbc.gridy = 1;
        footerPanel.add(buttonPanel, fgbc);

        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        add(mainPanel);

        SwingUtilities.invokeLater(() -> productField.requestFocusInWindow());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                productField.requestFocusInWindow();
            }
        });

        productField.addActionListener(e -> btnGuardar.doClick());

        setSize(500, 600);
        setLocationRelativeTo(getOwner());
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        button.setForeground(Color.WHITE);
        button.setBackground(Color.BLACK);
        button.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0; focusWidth: 0");
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(100, 45));
        return button;
    }

    public JTable getTable() {
        return table;
    }

    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    public JButton getBtnEditar() {
        return btnEditar;
    }

    public JButton getBtnEliminar() {
        return btnEliminar;
    }

    public JButton getBtnGuardar() {
        return btnGuardar;
    }

    public void setTotal(String total) {
        totalLabel.setText(total);
    }

    public JTextField getProductField() {
        return productField;
    }
}
