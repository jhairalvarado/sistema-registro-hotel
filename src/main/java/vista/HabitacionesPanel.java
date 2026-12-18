package vista;

import com.formdev.flatlaf.FlatClientProperties;
import controlador.EstadiaControlador;
import modelo.dao.EstadiaDAO;
import modelo.dao.HabitacionDAO;
import modelo.entidad.Estadia;
import modelo.entidad.Habitacion;
import servicio.EstadiaService;
import util.AppLogger;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class HabitacionesPanel extends JPanel {
    private JPanel mainContentPanel;
    private HabitacionDAO habitacionDAO;
    private EstadiaDAO estadiaDAO;
    private Map<Long, JLabel> timerLabels = new HashMap<>();
    private Map<Long, JPanel> roomCards = new HashMap<>();
    private PanelHabitacionesView mainFrame;
    private boolean isFormularioOpen = false;

    public HabitacionesPanel(PanelHabitacionesView mainFrame) {
        this.mainFrame = mainFrame;
        this.habitacionDAO = new HabitacionDAO();
        this.estadiaDAO = new EstadiaDAO();
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        mainContentPanel = new JPanel();
        mainContentPanel.setLayout(new BoxLayout(mainContentPanel, BoxLayout.Y_AXIS));
        mainContentPanel.setBackground(Color.WHITE);
        mainContentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JScrollPane scrollPane = new JScrollPane(mainContentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        add(scrollPane, BorderLayout.CENTER);

        cargarHabitaciones();

        Timer timer = new Timer(1000, e -> actualizarTiempos());
        timer.start();
    }

    public void cargarHabitaciones() {
        mainContentPanel.removeAll();
        timerLabels.clear();
        roomCards.clear();

        List<Habitacion> habitaciones = habitacionDAO.listarTodas();

        Map<Integer, List<Habitacion>> habitacionesPorPiso = habitaciones.stream()
                .collect(Collectors.groupingBy(Habitacion::getPiso));

        List<Integer> pisos = new ArrayList<>(habitacionesPorPiso.keySet());
        Collections.sort(pisos, Collections.reverseOrder());

        for (Integer piso : pisos) {
            mainContentPanel.add(crearPanelPiso(piso, habitacionesPorPiso.get(piso)));
            mainContentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        }

        mainContentPanel.revalidate();
        mainContentPanel.repaint();
    }

    private JPanel crearPanelPiso(Integer piso, List<Habitacion> habitacionesDelPiso) {
        JPanel floorPanel = new JPanel(new GridBagLayout());
        floorPanel.setBackground(new Color(17, 0, 51));
        floorPanel.putClientProperty(FlatClientProperties.STYLE, "arc: 30");
        floorPanel.setBorder(new EmptyBorder(10, 40, 10, 10));

        JPanel contentPanel = new JPanel(new BorderLayout(40, 0));
        contentPanel.setOpaque(false);

        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setOpaque(false);
        leftPanel.setPreferredSize(new Dimension(120, 200));

        JLabel pisoLabel = new JLabel(String.valueOf(piso));
        pisoLabel.setFont(new Font("Serif", Font.PLAIN, 70));
        pisoLabel.setForeground(Color.WHITE);

        JLabel textoPiso = new JLabel("PISO");
        textoPiso.setFont(new Font("Serif", Font.PLAIN, 16));
        textoPiso.setForeground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.PAGE_END;
        gbc.insets = new Insets(15, 0, 25, 5);
        leftPanel.add(textoPiso, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.PAGE_END;
        gbc.insets = new Insets(15, 0, 0, 0);
        leftPanel.add(pisoLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.weighty = 1.0;
        leftPanel.add(Box.createVerticalGlue(), gbc);

        contentPanel.add(leftPanel, BorderLayout.WEST);

        JPanel roomsGrid = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 10));
        roomsGrid.setOpaque(false);

        habitacionesDelPiso.sort(Comparator.comparing(Habitacion::getNumero));

        for (Habitacion hab : habitacionesDelPiso) {
            roomsGrid.add(crearTarjetaHabitacion(hab));
        }

        contentPanel.add(roomsGrid, BorderLayout.CENTER);

        GridBagConstraints gbcOuter = new GridBagConstraints();
        gbcOuter.gridx = 0;
        gbcOuter.gridy = 0;
        gbcOuter.weightx = 1.0;
        gbcOuter.fill = GridBagConstraints.HORIZONTAL;
        floorPanel.add(contentPanel, gbcOuter);

        return floorPanel;
    }

    private JPanel crearTarjetaHabitacion(Habitacion hab) {
        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(100, 250));

        card.putClientProperty(FlatClientProperties.STYLE, "arc: 15");
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        String estado = hab.getEstado();
        Color bgColor;
        Color textColor = Color.BLACK;

        if ("OCUPADA".equals(estado)) {
            bgColor = new Color(67, 255, 189);
        } else if ("RESERVADA".equals(estado)) {
            bgColor = new Color(74, 71, 71);
            textColor = Color.WHITE;
        } else {
            bgColor = Color.WHITE;
        }

        card.setBackground(bgColor);
        card.putClientProperty("baseColor", bgColor);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        topPanel.setOpaque(false);
        topPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        if ("OCUPADA".equals(estado)) {
            JPanel timersContainer = new JPanel();
            timersContainer.setLayout(new BoxLayout(timersContainer, BoxLayout.Y_AXIS));
            timersContainer.setOpaque(false);

            JLabel timeLabel = new JLabel("00:00:00");
            timeLabel.setFont(new Font("Monospaced", Font.BOLD, 15));
            timeLabel.setForeground(textColor);
            timeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            timersContainer.add(timeLabel);

            topPanel.add(timersContainer);

            timerLabels.put(hab.getIdHabitacion(), timeLabel);
            roomCards.put(hab.getIdHabitacion(), card);

            actualizarTiempoIndividual(hab.getIdHabitacion(), timeLabel);
        }
        card.add(topPanel, BorderLayout.NORTH);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(new EmptyBorder(0, 5, 15, 5));

        JLabel priceLabel = new JLabel(String.valueOf((int) hab.getPrecio().doubleValue()));
        priceLabel.setFont(new Font("Serif", Font.PLAIN, 30));
        priceLabel.setForeground(textColor);
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JSeparator separator = new JSeparator();
        separator.setForeground(textColor);
        separator.setBackground(textColor);
        separator.setMaximumSize(new Dimension(50, 2));

        JLabel numberLabel = new JLabel(hab.getNumero());
        numberLabel.setFont(new Font("Serif", Font.BOLD, 30));
        numberLabel.setForeground(textColor);
        numberLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        bottomPanel.add(priceLabel);
        bottomPanel.add(Box.createVerticalStrut(5));
        bottomPanel.add(separator);
        bottomPanel.add(Box.createVerticalStrut(5));
        bottomPanel.add(numberLabel);

        card.add(bottomPanel, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                e.consume();
                AppLogger.info("HabitacionesPanel", "1", "CLICK_ROOM_CARD", String.valueOf(hab.getIdHabitacion()), "SUCCESS", "Abriendo formulario para habitación: " + hab.getNumero());
                SwingUtilities.invokeLater(() -> abrirFormulario(hab));
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                Color base = (Color) card.getClientProperty("baseColor");
                if (base != null) {
                    card.setBackground(base.darker());
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                Color base = (Color) card.getClientProperty("baseColor");
                if (base != null) {
                    card.setBackground(base);
                }
            }
        });

        return card;
    }

    private void abrirFormulario(Habitacion hab) {
        if (isFormularioOpen)
            return;
        isFormularioOpen = true;

        FormularioView formularioView = new FormularioView(mainFrame);
        EstadiaService estadiaService = new EstadiaService();
        EstadiaControlador controlador = new EstadiaControlador(formularioView, estadiaService);
        controlador.setPanelHabitaciones(mainFrame);
        controlador.iniciar(Math.toIntExact(hab.getIdHabitacion()));

        isFormularioOpen = false;
        refrescar();
    }

    private void actualizarTiempos() {
        for (Map.Entry<Long, JLabel> entry : timerLabels.entrySet()) {
            actualizarTiempoIndividual(entry.getKey(), entry.getValue());
        }
    }

    private void actualizarTiempoIndividual(Long idHabitacion, JLabel label) {
        Estadia estadia = estadiaDAO.obtenerEstadiaActivaPorHabitacion(idHabitacion);
        if (estadia != null && estadia.getCheckIn() != null) {
            JPanel card = roomCards.get(idHabitacion);
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime checkOut = estadia.getCheckOutPrevisto();

            Duration dur;
            boolean isOvertime = false;

            if (checkOut != null) {
                dur = Duration.between(now, checkOut);
                if (dur.isNegative() || dur.isZero()) {
                    isOvertime = true;
                }
            } else {
                dur = Duration.between(estadia.getCheckIn(), now);
            }

            long seconds = dur.getSeconds();
            long absSeconds = Math.abs(seconds);
            long h = absSeconds / 3600;
            long m = (absSeconds % 3600) / 60;
            long s = absSeconds % 60;

            String timeText = String.format("%02d:%02d:%02d", h, m, s);

            if (isOvertime) {
                label.setText("-" + timeText);
                if (card != null) {
                    Color overtimeColor = new Color(255, 111, 49);
                    card.setBackground(overtimeColor);
                    card.putClientProperty("baseColor", overtimeColor);
                    label.setForeground(Color.WHITE);
                }
            } else {
                label.setText(timeText);
                if (card != null) {
                    Color occupiedColor = new Color(67, 255, 189);
                    card.setBackground(occupiedColor);
                    card.putClientProperty("baseColor", occupiedColor);
                    label.setForeground(Color.BLACK);
                }
            }
        }
    }

    public void refrescar() {
        cargarHabitaciones();
    }

    private class WrapLayout extends FlowLayout {
        public WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            Dimension minimum = layoutSize(target, false);
            minimum.width -= (getHgap() + 1);
            return minimum;
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getSize().width;
                if (targetWidth == 0)
                    targetWidth = Integer.MAX_VALUE;

                int hgap = getHgap();
                int vgap = getVgap();
                Insets insets = target.getInsets();
                int horizontalInsetsAndGap = insets.left + insets.right + (hgap * 2);
                int maxWidth = targetWidth - horizontalInsetsAndGap;

                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0;
                int rowHeight = 0;

                int nmembers = target.getComponentCount();

                for (int i = 0; i < nmembers; i++) {
                    Component m = target.getComponent(i);
                    if (m.isVisible()) {
                        Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();

                        if (rowWidth + d.width > maxWidth) {
                            addRow(dim, rowWidth, rowHeight);
                            rowWidth = 0;
                            rowHeight = 0;
                        }

                        if (rowWidth != 0) {
                            rowWidth += hgap;
                        }

                        rowWidth += d.width;
                        rowHeight = Math.max(rowHeight, d.height);
                    }
                }
                addRow(dim, rowWidth, rowHeight);

                dim.width += horizontalInsetsAndGap;
                dim.height += insets.top + insets.bottom + vgap * 2;

                return dim;
            }
        }

        private void addRow(Dimension dim, int rowWidth, int rowHeight) {
            dim.width = Math.max(dim.width, rowWidth);
            if (dim.height > 0) {
                dim.height += getVgap();
            }
            dim.height += rowHeight;
        }
    }
}
