package controlador;

import config.ConexionDB;
import modelo.dao.ApuestaMundialDAO;
import modelo.entidad.ApuestaMundial;
import modelo.entidad.Cliente;
import modelo.entidad.PaisMundial;
import servicio.PromocionService;
import util.AppLogger;
import vista.FormularioView;
import vista.MundialPromotionPanel;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class PromocionControlador {
    private FormularioView view;
    private PromocionService promocionService;
    private Runnable onPromotionsChanged;

    public PromocionControlador(FormularioView view, Runnable onPromotionsChanged) {
        this.view = view;
        this.promocionService = new PromocionService();
        this.onPromotionsChanged = onPromotionsChanged;

        this.view.getPromotionButton().addActionListener(e -> togglePromocionesPanel());
    }

    private boolean isPromotionsShowing = false;

    private ImageIcon createPillIcon(boolean isCheck, boolean isSelected) {
        int w = 35;
        int h = 25;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (isSelected) {
            if (isCheck) {
                g2.setColor(new Color(46, 204, 113));
            } else {
                g2.setColor(new Color(231, 76, 60));
            }
            g2.fillRoundRect(1, 1, w - 3, h - 3, 16, 16);
            g2.setColor(Color.WHITE);
        } else {
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(1, 1, w - 3, h - 3, 16, 16);
            g2.setColor(Color.BLACK);
        }

        g2.setStroke(new BasicStroke(isSelected ? 2 : 1));
        g2.drawRoundRect(1, 1, w - 3, h - 3, 16, 16);

        g2.setStroke(new BasicStroke(2));
        if (isCheck) {
            g2.drawLine(10, 13, 15, 18);
            g2.drawLine(15, 18, 25, 8);
        } else {
            g2.drawLine(12, 8, 23, 19);
            g2.drawLine(23, 8, 12, 19);
        }
        g2.dispose();
        return new ImageIcon(img);
    }

    private void togglePromocionesPanel() {
        if (isPromotionsShowing) {
            view.showButtonsPanel();
            isPromotionsShowing = false;
            return;
        }

        String numDocumento = view.getNumDocumentoField().getText();
        String tipoDocumento = (String) view.getTipoDocumentoComboBox().getSelectedItem();
        boolean numValido = false;

        if ("DNI".equals(tipoDocumento) && numDocumento != null && numDocumento.matches("\\d{8}")) {
            numValido = true;
        } else if ("EXTRANJERO".equals(tipoDocumento) && numDocumento != null && numDocumento.matches("[a-zA-Z0-9]{5,20}")) {
            numValido = true;
        }

        if (!numValido) {
            JOptionPane.showMessageDialog(view, "Primero debe ingresar y guardar un documento válido.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Cliente cliente = promocionService.buscarClientePorNumDocumento(numDocumento);
        if (cliente == null) {
            JOptionPane.showMessageDialog(view, "El cliente no existe o hubo un error al buscarlo.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JPanel mainPromoPanel = new JPanel(new BorderLayout());
        mainPromoPanel.setBackground(Color.WHITE);
        mainPromoPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        mainPromoPanel.setPreferredSize(new Dimension(800, 230));

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setBorder(new EmptyBorder(5, 5, 5, 5));

        CardLayout rightCardLayout = new CardLayout();
        JPanel rightPanel = new JPanel(rightCardLayout);
        rightPanel.setBackground(new Color(240, 240, 240));
        rightPanel.setPreferredSize(new Dimension(300, 0));

        JTextArea infoArea = new JTextArea("");
        infoArea.setLineWrap(true);
        infoArea.setWrapStyleWord(true);
        infoArea.setEditable(false);
        infoArea.setFocusable(false);
        infoArea.setBackground(new Color(240, 240, 240));
        infoArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        infoArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.add(infoArea, BorderLayout.CENTER);

        MundialPromotionPanel mundialPanel = new MundialPromotionPanel();

        long activeStayId = -1L;
        try (Connection conn = ConexionDB.getConnection()) {
            String sql = "SELECT e.id_estadia FROM estadias e JOIN habitaciones h ON e.id_habitacion = h.id_habitacion WHERE e.id_cliente = ? AND h.numero = ? AND e.estado = 'ACTIVA'";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setLong(1, cliente.getIdCliente());
                pstmt.setString(2, view.getRoomNumberLabel().getText());
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        activeStayId = rs.getLong(1);
                    }
                }
            }

            ApuestaMundialDAO apuestaDAO = new ApuestaMundialDAO();
            List<ApuestaMundial> apuestas = apuestaDAO.obtenerApuestasPorCliente(conn, cliente.getIdCliente());

            if (!apuestas.isEmpty()) {
                ApuestaMundial ultimaApuesta = apuestas.get(apuestas.size() - 1);
                try {
                    PaisMundial pais = PaisMundial.valueOf(ultimaApuesta.getCodigoPais());
                    mundialPanel.setAutocompleteCountry(pais);
                } catch (IllegalArgumentException e) {
                    System.err.println("Código de país no válido en la última apuesta: " + ultimaApuesta.getCodigoPais());
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        final long finalActiveStayId = activeStayId;

        rightPanel.add(infoPanel, "INFO");
        rightPanel.add(mundialPanel, "MUNDIAL");

        JPanel emptyRightPanel = new JPanel();
        emptyRightPanel.setBackground(new Color(240, 240, 240));
        rightPanel.add(emptyRightPanel, "EMPTY");

        rightCardLayout.show(rightPanel, "EMPTY");

        List<PromocionService.PromocionClienteDTO> detalles = promocionService
                .obtenerPromocionesConEstado(cliente.getIdCliente());

        double precioHabitacionActual = 0.0;
        try {
            String precioTexto = view.getRoomPriceField().getText().trim();
            if (!precioTexto.isEmpty()) {
                precioHabitacionActual = Double.parseDouble(precioTexto);
            }
        } catch (NumberFormatException ignore) {
        }
        final double precioHab = precioHabitacionActual;

        final Set<Double> PRECIOS_PROMO_PRIMERA_VISITA = new HashSet<>(
                Arrays.asList(25.0, 30.0, 35.0));

        if (detalles.isEmpty()) {
            JLabel emptyLabel = new JLabel("No hay promociones activas.");
            emptyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            emptyLabel.setBorder(new EmptyBorder(15, 15, 15, 15));
            leftPanel.add(emptyLabel);
        } else {
            for (PromocionService.PromocionClienteDTO dto : detalles) {
                // El descuento de 5 soles solo se ofrece en habitaciones de 25, 30 o 35 soles.
                if ("PRIMERA_VISITA_5S".equals(dto.getPromocion().getCodigo())) {
                    boolean precioValido = PRECIOS_PROMO_PRIMERA_VISITA.stream()
                            .anyMatch(p -> Math.abs(precioHab - p) < 0.01);
                    if (!precioValido) {
                        continue;
                    }
                }

                JPanel rowPanel = new JPanel(new BorderLayout());
                rowPanel.setBackground(Color.WHITE);
                rowPanel.setBorder(new EmptyBorder(4, 10, 4, 10));
                rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

                JLabel titleLabel = new JLabel(dto.getPromocion().getNombre());
                titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

                JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
                buttonsPanel.setBackground(Color.WHITE);

                JToggleButton btnCheck = new JToggleButton();
                JToggleButton btnCross = new JToggleButton();

                btnCheck.setPreferredSize(new Dimension(35, 25));
                btnCheck.setContentAreaFilled(false);
                btnCheck.setFocusPainted(false);
                btnCheck.setBorderPainted(false);
                btnCheck.setCursor(new Cursor(Cursor.HAND_CURSOR));

                btnCross.setPreferredSize(new Dimension(35, 25));
                btnCross.setContentAreaFilled(false);
                btnCross.setFocusPainted(false);
                btnCross.setBorderPainted(false);
                btnCross.setCursor(new Cursor(Cursor.HAND_CURSOR));

                String estadoActual = dto.getEstado();
                boolean isMundialPromo = "MUNDIAL".equals(dto.getPromocion().getCodigo());

                if ("aceptado".equals(estadoActual)) {
                    btnCheck.setSelected(true);
                    if (isMundialPromo) {
                        rightCardLayout.show(rightPanel, "MUNDIAL");
                    } else {
                        String motivo = promocionService.obtenerMotivoSiAplica(cliente.getIdCliente(), dto.getPromocion());
                        infoArea.setText(motivo != null ? motivo : dto.getPromocion().getDescripcion());
                        rightCardLayout.show(rightPanel, "INFO");
                    }
                } else if ("rechazado".equals(estadoActual)) {
                    btnCross.setSelected(true);
                }

                if (isMundialPromo) {
                    mundialPanel.getBtnGuardar().addActionListener(ev -> {
                        if (mundialPanel.isValidCountry() && mundialPanel.getSelectedCountry() != null) {
                            try (Connection conn = ConexionDB.getConnection()) {
                                ApuestaMundialDAO apuestaDAO = new ApuestaMundialDAO();
                                List<ApuestaMundial> listaApuestas = apuestaDAO.obtenerApuestasPorCliente(conn, cliente.getIdCliente());
                                String seleccionadoCodigo = mundialPanel.getSelectedCountry().getCodigo();

                                boolean alreadyExistsForThisStay = listaApuestas.stream().anyMatch(a ->
                                    a.getCodigoPais().equals(seleccionadoCodigo) &&
                                    (finalActiveStayId != -1L && a.getIdEstadia() == finalActiveStayId)
                                );

                                if (!alreadyExistsForThisStay) {
                                    ApuestaMundial apuesta = new ApuestaMundial(
                                        cliente.getIdCliente(),
                                        finalActiveStayId != -1L ? finalActiveStayId : 0L,
                                        dto.getPromocion().getIdPromocion(),
                                        seleccionadoCodigo
                                    );
                                    apuestaDAO.insertar(conn, apuesta);
                                }
                                mundialPanel.blockInputWithText("Guardado.");
                            } catch (Exception ex) {
                                ex.printStackTrace();
                            }
                        } else {
                            JOptionPane.showMessageDialog(view, "El nombre del país no es correcto.", "Aviso", JOptionPane.WARNING_MESSAGE);
                        }
                    });

                    mundialPanel.getBtnVerLista().addActionListener(ev -> {
                        mostrarListaPaisesMundial(cliente.getIdCliente());
                    });
                }

                Runnable seleccionarFila = () -> {
                    for (Component comp : leftPanel.getComponents()) {
                        if (comp instanceof JPanel) {
                            comp.setBackground(Color.WHITE);
                            for (Component inner : ((JPanel)comp).getComponents()) {
                                if (inner instanceof JPanel) {
                                    inner.setBackground(Color.WHITE);
                                }
                            }
                        }
                    }
                    Color selectedColor = new Color(220, 235, 255);

                    if (isMundialPromo) {
                        if (btnCheck.isSelected()) {
                            rowPanel.setBackground(selectedColor);
                            buttonsPanel.setBackground(selectedColor);
                            rightCardLayout.show(rightPanel, "MUNDIAL");
                        } else {
                            rightCardLayout.show(rightPanel, "EMPTY");
                        }
                    } else {
                        if (btnCheck.isSelected()) {
                            rowPanel.setBackground(selectedColor);
                            buttonsPanel.setBackground(selectedColor);

                            String motivo = promocionService.obtenerMotivoSiAplica(cliente.getIdCliente(), dto.getPromocion());
                            infoArea.setText(motivo != null ? motivo : dto.getPromocion().getDescripcion());
                            rightCardLayout.show(rightPanel, "INFO");
                        } else {
                            rightCardLayout.show(rightPanel, "EMPTY");
                        }
                    }
                };

                rowPanel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        seleccionarFila.run();
                    }

                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (btnCheck.isSelected() && promocionService.obtenerMotivoSiAplica(cliente.getIdCliente(), dto.getPromocion()) != null) {
                            rowPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));
                        } else {
                            rowPanel.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                        }
                    }
                });

                Runnable updateRowState = () -> {
                    btnCheck.setIcon(createPillIcon(true, btnCheck.isSelected()));
                    btnCross.setIcon(createPillIcon(false, btnCross.isSelected()));

                    if (btnCheck.isSelected() && promocionService.obtenerMotivoSiAplica(cliente.getIdCliente(), dto.getPromocion()) != null) {
                        rowPanel.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 0, 4, new Color(241, 196, 15)),
                            new EmptyBorder(4, 10, 4, 6)
                        ));
                    } else {
                        rowPanel.setBorder(new EmptyBorder(4, 10, 4, 10));
                    }
                };

                updateRowState.run();

                final Long clipromId = dto.getIdCliprom();

                btnCheck.addActionListener(e -> {
                    if (btnCheck.isSelected()) {
                        btnCross.setSelected(false);
                    }
                    updateRowState.run();

                    String userId = "1";
                    String targetId = String.valueOf(clipromId);

                    if (btnCheck.isSelected()) {
                        AppLogger.info("PromocionControlador", userId, "CLICK_ACCEPT_PROMO", targetId, "PENDING", "Aceptando promoción: " + dto.getPromocion().getNombre());
                        promocionService.actualizarEstadoPromocion(clipromId, "aceptado");
                        AppLogger.info("PromocionControlador", userId, "CLICK_ACCEPT_PROMO", targetId, "SUCCESS", "Estado actualizado a aceptado.");
                    } else {
                        AppLogger.info("PromocionControlador", userId, "CLICK_UNDO_PROMO_ACCEPT", targetId, "PENDING", "Revirtiendo aceptación de promoción: " + dto.getPromocion().getNombre());
                        promocionService.actualizarEstadoPromocion(clipromId, "pendiente");
                        AppLogger.info("PromocionControlador", userId, "CLICK_UNDO_PROMO_ACCEPT", targetId, "SUCCESS", "Estado revertido a pendiente.");
                    }
                    seleccionarFila.run();
                    if (onPromotionsChanged != null)
                        onPromotionsChanged.run();
                });

                btnCross.addActionListener(e -> {
                    if (btnCross.isSelected()) {
                        btnCheck.setSelected(false);
                    }
                    updateRowState.run();

                    String userId = "1";
                    String targetId = String.valueOf(clipromId);

                    if (btnCross.isSelected()) {
                        AppLogger.info("PromocionControlador", userId, "CLICK_REJECT_PROMO", targetId, "PENDING", "Rechazando promoción: " + dto.getPromocion().getNombre());
                        promocionService.actualizarEstadoPromocion(clipromId, "rechazado");
                        AppLogger.info("PromocionControlador", userId, "CLICK_REJECT_PROMO", targetId, "SUCCESS", "Estado actualizado a rechazado.");
                    } else {
                        AppLogger.info("PromocionControlador", userId, "CLICK_UNDO_PROMO_REJECT", targetId, "PENDING", "Revirtiendo rechazo de promoción: " + dto.getPromocion().getNombre());
                        promocionService.actualizarEstadoPromocion(clipromId, "pendiente");
                        AppLogger.info("PromocionControlador", userId, "CLICK_UNDO_PROMO_REJECT", targetId, "SUCCESS", "Estado revertido a pendiente.");
                    }
                    seleccionarFila.run();
                    if (onPromotionsChanged != null)
                        onPromotionsChanged.run();
                });

                buttonsPanel.add(btnCheck);
                buttonsPanel.add(btnCross);

                rowPanel.add(titleLabel, BorderLayout.CENTER);
                rowPanel.add(buttonsPanel, BorderLayout.EAST);

                leftPanel.add(rowPanel);
                leftPanel.add(Box.createVerticalStrut(2));
            }
            leftPanel.add(Box.createVerticalGlue());
        }

        JScrollPane scrollPane = new JScrollPane(leftPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        mainPromoPanel.add(scrollPane, BorderLayout.CENTER);
        mainPromoPanel.add(rightPanel, BorderLayout.EAST);

        view.setPromotionsContent(mainPromoPanel);
        isPromotionsShowing = true;
    }

    private void mostrarListaPaisesMundial(Long idCliente) {
        try (Connection conn = ConexionDB.getConnection()) {
            ApuestaMundialDAO apuestaDAO = new ApuestaMundialDAO();
            List<ApuestaMundial> apuestas = apuestaDAO.obtenerApuestasPorCliente(conn, idCliente);

            JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(view), "Países Agregados", Dialog.ModalityType.APPLICATION_MODAL);
            dialog.setSize(400, 300);
            dialog.setLocationRelativeTo(view);
            dialog.setLayout(new BorderLayout());

            if (apuestas.isEmpty()) {
                JPanel emptyPanel = new JPanel(new BorderLayout());
                emptyPanel.setBackground(Color.WHITE);
                JLabel emptyLabel = new JLabel("No hay países agregados aún.", SwingConstants.CENTER);
                emptyPanel.add(emptyLabel, BorderLayout.CENTER);
                dialog.add(emptyPanel, BorderLayout.CENTER);
            } else {
                String[] columnNames = {"Nro", "País", "Hora", "Fecha"};
                DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };

                int count = 1;
                for (ApuestaMundial apuesta : apuestas) {
                    String name = PaisMundial.valueOf(apuesta.getCodigoPais()).getNombre();
                    String hora = apuesta.getFechaApuesta() != null ?
                            apuesta.getFechaApuesta().format(DateTimeFormatter.ofPattern("HH:mm")) : "";
                    String fecha = apuesta.getFechaApuesta() != null ?
                            apuesta.getFechaApuesta().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "";

                    model.addRow(new Object[]{count, name, hora, fecha});
                    count++;
                }

                JTable table = new JTable(model);
                table.getTableHeader().setReorderingAllowed(false);
                table.setRowHeight(25);

                table.getColumnModel().getColumn(0).setPreferredWidth(40);
                table.getColumnModel().getColumn(1).setPreferredWidth(150);
                table.getColumnModel().getColumn(2).setPreferredWidth(60);
                table.getColumnModel().getColumn(3).setPreferredWidth(90);

                JScrollPane scrollPane = new JScrollPane(table);
                scrollPane.getViewport().setBackground(Color.WHITE);
                dialog.add(scrollPane, BorderLayout.CENTER);
            }

            dialog.setVisible(true);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
