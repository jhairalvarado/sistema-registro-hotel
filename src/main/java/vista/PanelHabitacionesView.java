package vista;

import controlador.CuadreControlador;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class PanelHabitacionesView extends JFrame {
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private HabitacionesPanel habitacionesPanel;
    private CuadreView cuadrePanel;
    private CuadreControlador cuadreControlador;

    public PanelHabitacionesView() {
        initUI();
    }

    private void initUI() {
        setTitle("Control de Habitaciones");
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(245, 245, 245));

        habitacionesPanel = new HabitacionesPanel(this);
        cuadrePanel = new CuadreView();
        cuadreControlador = new CuadreControlador(cuadrePanel);
        cuadreControlador.cargarDatos();

        JPanel sidebar = new JPanel();
        sidebar.setBackground(Color.BLACK);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(20, getHeight()));

        JButton btnGeneral = new JButton("Panel General");
        JButton btnCuadre = new JButton("Cuadre");

        styleSidebarButton(btnGeneral);
        styleSidebarButton(btnCuadre);

        btnGeneral.setText("");
        btnCuadre.setText("");

        sidebar.add(Box.createVerticalStrut(50));
        sidebar.add(btnGeneral);
        sidebar.add(Box.createVerticalStrut(20));
        sidebar.add(btnCuadre);

        MouseAdapter sidebarHover = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                sidebar.setPreferredSize(new Dimension(130, getHeight()));
                btnGeneral.setText("Panel General");
                btnCuadre.setText("Cuadre");
                sidebar.revalidate();
                sidebar.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!sidebar.getVisibleRect().contains(e.getPoint())) {
                    sidebar.setPreferredSize(new Dimension(20, getHeight()));
                    btnGeneral.setText("");
                    btnCuadre.setText("");
                    sidebar.revalidate();
                    sidebar.repaint();
                }
            }
        };
        sidebar.addMouseListener(sidebarHover);

        btnGeneral.addMouseListener(sidebarHover);
        btnCuadre.addMouseListener(sidebarHover);

        btnGeneral.addActionListener(e -> {
            cardLayout.show(contentPanel, "HABITACIONES");
        });

        btnCuadre.addActionListener(e -> {
            cardLayout.show(contentPanel, "CUADRE");
        });

        add(sidebar, BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        contentPanel.add(habitacionesPanel, "HABITACIONES");
        contentPanel.add(cuadrePanel, "CUADRE");

        add(contentPanel, BorderLayout.CENTER);

        setSize(1280, 720);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
    }

    public void refrescarData() {
        if (habitacionesPanel != null) {
            habitacionesPanel.refrescar();
        }
    }

    private void styleSidebarButton(JButton btn) {
        btn.setForeground(Color.WHITE);
        btn.setBackground(Color.BLACK);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    }
}
