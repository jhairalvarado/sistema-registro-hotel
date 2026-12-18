package vista;

import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class CuadreView extends JPanel {
    private JTextField dateField;
    private JButton btnBuscar;

    private DefaultTableModel modeloEstadias;
    private DefaultTableModel modeloBodega;
    private DefaultTableModel modeloPagos;

    private JLabel lblTotalEstadias;
    private JLabel lblTotalBodega;
    private JLabel lblTotalPagos;
    private JLabel lblTotalHabitacionCalculado;

    public CuadreView() {
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 245));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(new LineBorder(new Color(230, 230, 230), 1, true));

        JLabel lblFecha = new JLabel("FECHA (YYYY-MM-DD):");
        lblFecha.setFont(new Font("Segoe UI", Font.BOLD, 14));

        dateField = new JTextField(LocalDate.now().toString(), 10);
        dateField.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        btnBuscar = new JButton("Actualizar");
        styleButton(btnBuscar);

        headerPanel.add(lblFecha);
        headerPanel.add(dateField);
        headerPanel.add(btnBuscar);

        add(headerPanel, BorderLayout.NORTH);

        JPanel panelEstadias = createSectionPanel(new Color(255, 182, 193), "REPORTE DE ESTADIAS");

        String[] colsEstadias = { "Habitacion", "DNI", "Pago Total", "Monto", "Bodega", "Descuento", "Extra", "Vuelto",
                "Ingreso", "Salida" };
        modeloEstadias = new DefaultTableModel(colsEstadias, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tableEstadias = createTable(modeloEstadias);
        JScrollPane scrollEstadias = new JScrollPane(tableEstadias);
        scrollEstadias.getViewport().setBackground(Color.WHITE);

        panelEstadias.add(scrollEstadias, BorderLayout.CENTER);

        JPanel footerEstadias = new JPanel(new BorderLayout());
        footerEstadias.setBackground(new Color(0, 51, 102));
        footerEstadias.setBorder(new EmptyBorder(5, 10, 5, 10));

        lblTotalHabitacionCalculado = new JLabel("TOTAL DE HABITACIONES: S/ 0.00");
        styleFooterLabel(lblTotalHabitacionCalculado);
        footerEstadias.add(lblTotalHabitacionCalculado, BorderLayout.WEST);

        lblTotalEstadias = new JLabel("TOTAL EN CAJA: S/ 0.00");
        styleFooterLabel(lblTotalEstadias);
        footerEstadias.add(lblTotalEstadias, BorderLayout.EAST);

        panelEstadias.add(footerEstadias, BorderLayout.SOUTH);

        JPanel panelBodega = createSectionPanel(new Color(160, 82, 45), "CONSUMOS DE BODEGA");

        String[] colsBodega = { "Producto", "Cantidad", "Precio U.", "Subtotal", "Hora" };
        modeloBodega = new DefaultTableModel(colsBodega, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tableBodega = createTable(modeloBodega);
        JScrollPane scrollBodega = new JScrollPane(tableBodega);

        panelBodega.add(scrollBodega, BorderLayout.CENTER);

        JPanel footerBodega = createFooterPanel();
        lblTotalBodega = new JLabel("Total de Bodega: S/ 0.00");
        styleFooterLabel(lblTotalBodega);
        footerBodega.add(lblTotalBodega);
        panelBodega.add(footerBodega, BorderLayout.SOUTH);

        JPanel panelPagos = createSectionPanel(Color.GRAY, "TRANSFERENCIAS Y PAGOS");

        String[] colsPagos = { "Cantidad", "Metodo", "Hora" };
        modeloPagos = new DefaultTableModel(colsPagos, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tablePagos = createTable(modeloPagos);
        JScrollPane scrollPagos = new JScrollPane(tablePagos);

        panelPagos.add(scrollPagos, BorderLayout.CENTER);

        JPanel footerPagos = createFooterPanel();
        lblTotalPagos = new JLabel("Efectivo: S/ 0.00 | Yape: S/ 0.00");
        styleFooterLabel(lblTotalPagos);
        footerPagos.add(lblTotalPagos);
        panelPagos.add(footerPagos, BorderLayout.SOUTH);

        JPanel bottomPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        bottomPanel.setOpaque(false);
        bottomPanel.add(panelBodega);
        bottomPanel.add(panelPagos);

        JSplitPane splitMain = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelEstadias, bottomPanel);
        splitMain.setResizeWeight(0.6);
        splitMain.setDividerSize(5);
        splitMain.setOpaque(false);
        splitMain.setBorder(null);

        add(splitMain, BorderLayout.CENTER);
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public JButton getBtnBuscar() {
        return btnBuscar;
    }

    public JTextField getDateField() {
        return dateField;
    }

    public DefaultTableModel getModeloEstadias() {
        return modeloEstadias;
    }

    public DefaultTableModel getModeloBodega() {
        return modeloBodega;
    }

    public DefaultTableModel getModeloPagos() {
        return modeloPagos;
    }

    public JLabel getLblTotalEstadias() {
        return lblTotalEstadias;
    }

    public JLabel getLblTotalBodega() {
        return lblTotalBodega;
    }

    public JLabel getLblTotalPagos() {
        return lblTotalPagos;
    }

    public JLabel getLblTotalHabitacionCalculado() {
        return lblTotalHabitacionCalculado;
    }

    private JPanel createSectionPanel(Color headerColor, String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new LineBorder(headerColor, 2, true));
        panel.setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("  " + title);
        lblTitle.setOpaque(true);
        lblTitle.setBackground(headerColor);
        lblTitle.setForeground(Color.BLACK);
        if (headerColor.equals(Color.GRAY) || headerColor.equals(new Color(160, 82, 45))) {
            lblTitle.setForeground(Color.WHITE);
        }
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setPreferredSize(new Dimension(50, 30));

        panel.add(lblTitle, BorderLayout.NORTH);
        return panel;
    }

    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(new Color(0, 51, 102));
        return footer;
    }

    private void styleFooterLabel(JLabel label) {
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(25);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setFillsViewportHeight(true);
        table.setGridColor(new Color(230, 230, 230));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(245, 245, 245));
        header.setForeground(Color.DARK_GRAY);

        return table;
    }

    private void styleButton(JButton btn) {
        btn.setBackground(new Color(50, 50, 50));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}
