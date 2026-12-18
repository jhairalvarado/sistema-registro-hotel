package controlador;

import modelo.dto.ClienteDTO;
import modelo.dto.ClienteVerificadoDTO;
import modelo.dto.DetalleCuentaDTO;
import modelo.dto.EstadiaDTO;
import modelo.dto.HabitacionDTO;
import modelo.dto.TotalesEstadiaDTO;
import modelo.entidad.Usuario;
import servicio.EstadiaService;
import util.AppLogger;
import vista.BodegaView;
import vista.CambioHabitacionView;
import vista.CobroView;
import vista.FormularioView;
import vista.HistorialPagosView;
import vista.PanelHabitacionesView;
import vista.VueltoView;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.util.Optional;

public class EstadiaControlador {
    private FormularioView view;
    private EstadiaService estadiaService;
    private boolean isLoading = false;
    private Timer timer;

    private boolean isRoomOccupied = false;
    private String originalDni = "";
    private String originalNames = "";
    private String originalBirth = "";
    private String originalAddress = "";
    private String originalPhone = "";

    private PanelHabitacionesView panelHabitaciones;

    public EstadiaControlador(FormularioView view, EstadiaService service) {
        this.view = view;

        new PromocionControlador(view, () -> {
            try {
                String numHabitacionStr = view.getRoomNumberLabel().getText();
                HabitacionDTO hab = estadiaService.obtenerHabitacionPorNumero(numHabitacionStr);
                if (hab != null) {
                    actualizarTotales(hab.getIdHabitacion());
                }
            } catch (Exception ex) {
            }
        });

        this.estadiaService = service;
        initListeners();
    }

    public void setPanelHabitaciones(PanelHabitacionesView panel) {
        this.panelHabitaciones = panel;
    }

    private void initListeners() {
        view.getSaveButton().addActionListener(e -> guardarCambios());
        view.getDeleteButton().addActionListener(e -> eliminarEstadia());
        view.getReserveButton().addActionListener(e -> reservarEstadia());
        view.getRevertButton().addActionListener(e -> revertirCambios());
        view.getRegisterButton().addActionListener(e -> finalizarEstadia());
        view.getStoreButton().addActionListener(e -> abrirBodega());
        view.getChargeButton().addActionListener(e -> abrirCobro());
        view.getChangeDeliverButton().addActionListener(e -> abrirEntregaVuelto());
        view.getPaidButton().addActionListener(e -> abrirHistorialPagos());

        view.getRoomNumberLabel().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (isRoomOccupied) {
                    abrirCambioHabitacion();
                }
            }
        });

        view.getIncreaseField().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarDuracionExtendida();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarDuracionExtendida();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarDuracionExtendida();
            }
        });

        view.getDiscountField().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarDescuentoManual();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarDescuentoManual();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarDescuentoManual();
            }
        });

        view.getNumDocumentoField().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                verificarDniYContarVisitas();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                verificarDniYContarVisitas();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                verificarDniYContarVisitas();
            }
        });

        DocumentListener changeListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                checkForChanges();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                checkForChanges();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                checkForChanges();
            }
        };

        view.getNumDocumentoField().getDocument().addDocumentListener(changeListener);
        view.getTipoDocumentoComboBox().addActionListener(e -> {
            verificarDniYContarVisitas();
            checkForChanges();
        });
        view.getNamesField().getDocument().addDocumentListener(changeListener);
        view.getBirthDateField().getDocument().addDocumentListener(changeListener);
        view.getAddressField().getDocument().addDocumentListener(changeListener);
        view.getPhoneField().getDocument().addDocumentListener(changeListener);

        view.getCheckOutTimeField().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                checkExitTimeAndColorButton();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                checkExitTimeAndColorButton();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                checkExitTimeAndColorButton();
            }
        });

        view.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        view.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (hasUnsavedChanges()) {
                    JOptionPane.showMessageDialog(view, "Tiene cambios pendientes. Guarde antes de cerrar.", "Aviso",
                            JOptionPane.WARNING_MESSAGE);
                } else {
                    stopTimer();
                    view.dispose();
                }
            }
        });
    }

    private void captureState() {
        originalDni = view.getNumDocumentoField().getText();
        originalNames = view.getNamesField().getText();
        originalBirth = view.getBirthDateField().getText();
        originalAddress = view.getAddressField().getText();
        originalPhone = view.getPhoneField().getText();

        view.setSaveButtonSuccess(false);
        checkForChanges();
    }

    private boolean hasUnsavedChanges() {
        String currentDni = view.getNumDocumentoField().getText();
        String currentNames = view.getNamesField().getText();
        String currentBirth = view.getBirthDateField().getText();
        String currentAddress = view.getAddressField().getText();
        String currentPhone = view.getPhoneField().getText();

        return !currentDni.equals(originalDni) ||
                !currentNames.equals(originalNames) ||
                !currentBirth.equals(originalBirth) ||
                !currentAddress.equals(originalAddress) ||
                !currentPhone.equals(originalPhone);
    }

    private void checkForChanges() {
        String currentDni = view.getNumDocumentoField().getText();
        String tipoDoc = (String) view.getTipoDocumentoComboBox().getSelectedItem();
        boolean isDniValid = false;

        if (currentDni != null) {
            if ("DNI".equals(tipoDoc)) {
                isDniValid = currentDni.matches("\\d{8}");
            } else if ("EXTRANJERO".equals(tipoDoc)) {
                isDniValid = currentDni.matches("[a-zA-Z0-9]{5,20}");
            }
        }

        boolean hasUnsaved = hasUnsavedChanges();
        boolean hasFormChanges = isDniValid && hasUnsaved;

        boolean isBalanceNegative = false;
        try {
            String text = view.getBalanceLabel().getText().trim().replace(",", ".");
            double val = Double.parseDouble(text);
            if (val < -0.01) {
                isBalanceNegative = true;
            }
        } catch (Exception ignored) {
        }

        view.setSaveButtonSuccess(hasFormChanges);

        if (isRoomOccupied) {
            if (hasUnsaved) {
                view.showRevertButton();
            } else {
                view.hideReserveAndRevert();
            }
        } else {
            view.showReserveButton();
        }

        if (isBalanceNegative) {
            view.getChargeButton().setBackground(new Color(255, 102, 102));
            view.getBalanceLabel().setForeground(new Color(255, 102, 102));
        } else {
            view.getChargeButton().setBackground(Color.BLACK);
            view.getBalanceLabel().setForeground(Color.BLACK);
        }

        boolean hasVueltoPendiente = tieneVueltoPendiente();

        if (hasVueltoPendiente) {
            view.getChangeDeliverButton().setBackground(new Color(255, 193, 7));
            view.getChangeDeliverButton().setForeground(Color.BLACK);
        } else {
            view.getChangeDeliverButton().setBackground(Color.BLACK);
            view.getChangeDeliverButton().setForeground(Color.WHITE);
        }
    }

    private boolean tieneVueltoPendiente() {
        try {
            if (view.getChangeLabel() == null || view.getChangeLabel().getText() == null)
                return false;
            String text = view.getChangeLabel().getText().trim().replace(",", ".");
            double val = Double.parseDouble(text);
            return val > 0.01;
        } catch (Exception e) {
            return false;
        }
    }

    private void revertirCambios() {
        if (isLoading)
            return;
        boolean wasLoading = isLoading;
        isLoading = true;
        try {
            view.getNumDocumentoField().setText(originalDni);
            view.getNamesField().setText(originalNames);
            view.getBirthDateField().setText(originalBirth);
            view.getAddressField().setText(originalAddress);
            view.getPhoneField().setText(originalPhone);
        } finally {
            isLoading = wasLoading;
            checkForChanges();
        }
    }

    private void checkExitTimeAndColorButton() {
        String timeStr = view.getCheckOutTimeField().getText();
        boolean isValid = false;

        if (timeStr != null && !timeStr.trim().isEmpty()) {
            if (timeStr.matches("^([0-9]|0[0-9]|1[0-9]|2[0-3]):[0-5][0-9]$")) {
                isValid = true;
            }
        }

        if (isValid) {
            view.getRegisterButton().setBackground(new Color(46, 204, 113));
        } else {
            view.getRegisterButton().setBackground(Color.BLACK);
        }
    }

    private void actualizarDuracionExtendida() {
        if (isLoading)
            return;
        String aumentoStr = view.getIncreaseField().getText();

        double montoAumento = 0.0;
        if (aumentoStr != null && !aumentoStr.isEmpty()) {
            try {
                montoAumento = Double.parseDouble(aumentoStr);
            } catch (NumberFormatException e) {
                montoAumento = 0.0;
            }
        }

        try {
            String numHabitacionStr = view.getRoomNumberLabel().getText();

            HabitacionDTO hab = estadiaService.obtenerHabitacionPorNumero(numHabitacionStr);
            if (hab != null) {
                EstadiaDTO estadia = estadiaService.obtenerEstadiaActivaPorHabitacion(hab.getIdHabitacion());
                if (estadia != null && estadia.getCheckIn() != null) {
                    estadiaService.actualizarAumentoCuenta(hab.getIdHabitacion(), montoAumento);
                    actualizarTotales(hab.getIdHabitacion());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void actualizarDescuentoManual() {
        if (isLoading)
            return;
        String descuentoStr = view.getDiscountField().getText();

        double montoDescuento = 0.0;
        if (descuentoStr != null && !descuentoStr.isEmpty()) {
            try {
                montoDescuento = Double.parseDouble(descuentoStr);
            } catch (NumberFormatException e) {
                montoDescuento = 0.0;
            }
        }

        try {
            String numHabitacionStr = view.getRoomNumberLabel().getText();
            HabitacionDTO hab = estadiaService.obtenerHabitacionPorNumero(numHabitacionStr);
            if (hab != null) {
                EstadiaDTO estadia = estadiaService.obtenerEstadiaActivaPorHabitacion(hab.getIdHabitacion());
                if (estadia != null && estadia.getCheckIn() != null) {
                    estadiaService.actualizarDescuentoCuenta(hab.getIdHabitacion(), montoDescuento);
                }
                actualizarTotales(hab.getIdHabitacion());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void aplicarEstiloVisitas(ClienteVerificadoDTO verificadoDTO, String dni, String tipoDoc) {
        JTextField visitField = view.getVisitorsField();

        Color COLOR_VERDE_NUEVO = new Color(200, 247, 197);
        Color COLOR_AMARILLO_PENDIENTE = new Color(254, 240, 138);
        Color COLOR_ROJO_BEBE = new Color(255, 205, 210);

        if (verificadoDTO != null && verificadoDTO.isExiste()) {
            int visitas = verificadoDTO.getVisitasFinalizadas();
            visitField.setText(String.valueOf(visitas));
            visitField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            visitField.setForeground(Color.BLACK);

            if (visitas == 0) {
                visitField.setBackground(COLOR_VERDE_NUEVO);
                visitField.setToolTipText(null);
            } else if (verificadoDTO.isHaRecibidoDescuento5Soles()) {
                visitField.setBackground(COLOR_ROJO_BEBE);
                visitField.setToolTipText("Este cliente ya aceptó y usó la promoción del descuento de 5 soles.");
            } else if (verificadoDTO.isTieneDescuentoPendiente() && !verificadoDTO.isEsClientePreExistente()) {
                visitField.setBackground(COLOR_AMARILLO_PENDIENTE);
                visitField.setToolTipText("¡Atención! Este cliente tiene S/ 5.00 de descuento pendiente por reclamar.");
            } else {
                visitField.setBackground(Color.WHITE);
                visitField.setToolTipText(null);
            }
        } else {
            boolean docValido = estadiaService.esDocumentoValido(dni, tipoDoc);
            if (docValido) {
                visitField.setText("0");
                visitField.setBackground(COLOR_VERDE_NUEVO);
            } else {
                visitField.setText("");
                visitField.setBackground(Color.WHITE);
            }
            visitField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            visitField.setForeground(Color.BLACK);
            visitField.setToolTipText(null);
        }
    }

    private void verificarDniYContarVisitas() {
        if (isLoading)
            return;

        String dni = view.getNumDocumentoField().getText();
        String tipoDoc = (String) view.getTipoDocumentoComboBox().getSelectedItem();

        ClienteVerificadoDTO verificadoDTO = estadiaService.verificarDni(dni, tipoDoc);

        if (verificadoDTO.isExiste()) {
            ClienteDTO cliente = verificadoDTO.getCliente();
            view.getNamesField().setText(cliente.getNombres());
            view.getBirthDateField().setText(
                    cliente.getFechaNac() != null ? String.valueOf(cliente.getFechaNac().getYear()) : "");
            view.getAddressField().setText(cliente.getUbicacion());
            view.getPhoneField().setText(cliente.getTelefono());

            aplicarEstiloVisitas(verificadoDTO, dni, tipoDoc);

            view.getPromotionButton().setEnabled(true);

            try {
                String numHabitacionStr = view.getRoomNumberLabel().getText();
                HabitacionDTO hab = estadiaService.obtenerHabitacionPorNumero(numHabitacionStr);
                if (hab != null) {
                    actualizarTotales(hab.getIdHabitacion());
                }
            } catch (Exception ex) {
            }
        } else {
            view.getPromotionButton().setEnabled(false);
            view.getNamesField().setText("");
            view.getBirthDateField().setText("");
            view.getAddressField().setText("");
            view.getPhoneField().setText("");

            aplicarEstiloVisitas(verificadoDTO, dni, tipoDoc);

            try {
                String numHabitacionStr = view.getRoomNumberLabel().getText();
                HabitacionDTO hab = estadiaService.obtenerHabitacionPorNumero(numHabitacionStr);
                if (hab != null) {
                    actualizarTotales(hab.getIdHabitacion());
                }
            } catch (Exception ex) {
            }

            // Fallback REST: si no existe en BD local, se consulta la API externa pasandp
            // el DNI
            autocompletarNombrePorApi(dni, tipoDoc);
        }
    }

    private void autocompletarNombrePorApi(String dni, String tipoDoc) {
        if (!"DNI".equals(tipoDoc) || !estadiaService.esDocumentoValido(dni, tipoDoc)) {
            return;
        }

        final String dniConsultado = dni.trim();
        new SwingWorker<Optional<String>, Void>() {
            @Override
            protected Optional<String> doInBackground() {
                return estadiaService.consultarNombrePorApi(dniConsultado, tipoDoc);
            }

            @Override
            protected void done() {
                try {
                    Optional<String> nombreOpt = get();
                    if (!nombreOpt.isPresent()) {
                        return;
                    }

                    String dniActual = view.getNumDocumentoField().getText().trim();
                    String nombreActual = view.getNamesField().getText();
                    if (dniConsultado.equals(dniActual)
                            && (nombreActual == null || nombreActual.trim().isEmpty())) {
                        view.getNamesField().setText(nombreOpt.get());
                    }
                } catch (Exception ex) {
                    AppLogger.warn("EstadiaControlador",
                            "Error al aplicar autocompletado por API DNI: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void abrirHistorialPagos() {
        String numHabitacionStr = view.getRoomNumberLabel().getText();
        if (numHabitacionStr == null || numHabitacionStr.isEmpty())
            return;

        HabitacionDTO hab = estadiaService.obtenerHabitacionPorNumero(numHabitacionStr);
        if (hab == null)
            return;

        DetalleCuentaDTO detalle = estadiaService
                .obtenerDetalleCuentaPorHabitacion(hab.getIdHabitacion());
        if (detalle == null || detalle.getIdCuenta() == null)
            return;

        HistorialPagosView historyView = new HistorialPagosView(view);
        new HistorialPagosControlador(historyView, detalle.getIdCuenta(), () -> {
            actualizarTotales(hab.getIdHabitacion());
        });
        historyView.setVisible(true);
    }

    private void abrirCobro() {
        String numHabitacionStr = view.getRoomNumberLabel().getText();
        if (numHabitacionStr == null || numHabitacionStr.isEmpty())
            return;

        HabitacionDTO hab = estadiaService.obtenerHabitacionPorNumero(numHabitacionStr);
        if (hab == null)
            return;

        String userId = "1";
        String targetId = String.valueOf(hab.getIdHabitacion());
        AppLogger.info("EstadiaControlador", userId, "CLICK_CHARGE_BUTTON", targetId, "PENDING",
                "Abriendo vista de cobro para habitación: " + numHabitacionStr);

        CobroView cobroView = new CobroView(view);
        new CobroControlador(cobroView, (monto, metodo) -> {
            try {
                boolean exito = estadiaService.registrarPago(hab.getIdHabitacion(), monto, metodo);
                if (exito) {
                    AppLogger.info("EstadiaControlador", userId, "CLICK_CHARGE_BUTTON", targetId, "SUCCESS",
                            "Pago registrado por monto: " + monto);
                    refrescarEstadoYVista(hab);
                } else {
                    AppLogger.warn("EstadiaControlador", "Intento de registrar pago fallido.");
                    AppLogger.info("EstadiaControlador", userId, "CLICK_CHARGE_BUTTON", targetId, "FAILED",
                            "estadiaService devolvió false al registrar pago.");
                    JOptionPane.showMessageDialog(view, "Error al registrar pago.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                AppLogger.warn("EstadiaControlador", "Validación al registrar pago: " + e.getMessage());
                AppLogger.info("EstadiaControlador", userId, "CLICK_CHARGE_BUTTON", targetId, "FAILED",
                        "Validación: " + e.getMessage());
                JOptionPane.showMessageDialog(view, "Atención: " + e.getMessage(), "Aviso",
                        JOptionPane.WARNING_MESSAGE);
            } catch (Exception e) {
                AppLogger.error("EstadiaControlador", "Excepción técnica al registrar pago", e);
                AppLogger.info("EstadiaControlador", userId, "CLICK_CHARGE_BUTTON", targetId, "FAILED",
                        "Error del sistema: " + e.getMessage());
                JOptionPane.showMessageDialog(view, "Error: " + e.getMessage(), "Error Crítico",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
        cobroView.setVisible(true);
    }

    private void abrirEntregaVuelto() {
        String numHabitacionStr = view.getRoomNumberLabel().getText();
        if (numHabitacionStr == null || numHabitacionStr.isEmpty())
            return;

        HabitacionDTO hab = estadiaService.obtenerHabitacionPorNumero(numHabitacionStr);
        if (hab == null)
            return;

        DetalleCuentaDTO detalle = estadiaService
                .obtenerDetalleCuentaPorHabitacion(hab.getIdHabitacion());
        if (detalle == null || detalle.getIdCuenta() == null)
            return;

        double vueltoPendiente = detalle.getSaldo();

        if (vueltoPendiente <= 0.01) {
            JOptionPane.showMessageDialog(view, "No hay vuelto pendiente para entregar.", "Aviso",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String userId = "1";
        String targetId = String.valueOf(detalle.getIdCuenta());
        AppLogger.info("EstadiaControlador", userId, "CLICK_CHANGE_DELIVER_BUTTON", targetId, "PENDING",
                "Abriendo entrega de vuelto pendiente: " + vueltoPendiente);

        VueltoView vueltoView = new VueltoView(view, vueltoPendiente);
        vueltoView.getConfirmarButton().addActionListener(e -> {
            try {
                boolean exito = estadiaService.registrarEntregaVuelto(detalle.getIdCuenta(), vueltoPendiente,
                        "Efectivo", 1L);
                if (exito) {
                    AppLogger.info("EstadiaControlador", userId, "CLICK_CHANGE_DELIVER_BUTTON", targetId,
                            "SUCCESS", "Vuelto entregado correctamente.");
                    vueltoView.dispose();
                    refrescarEstadoYVista(hab);
                } else {
                    AppLogger.warn("EstadiaControlador", "Fallo al intentar registrar la entrega de vuelto.");
                    AppLogger.info("EstadiaControlador", userId, "CLICK_CHANGE_DELIVER_BUTTON", targetId, "FAILED",
                            "estadiaService devolvió false.");
                    JOptionPane.showMessageDialog(vueltoView, "Error al guardar la entrega del vuelto.", "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                AppLogger.warn("EstadiaControlador", "Validación al entregar vuelto: " + ex.getMessage());
                AppLogger.info("EstadiaControlador", userId, "CLICK_CHANGE_DELIVER_BUTTON", targetId, "FAILED",
                        "Validación: " + ex.getMessage());
            } catch (Exception ex) {
                AppLogger.error("EstadiaControlador", "Excepción técnica al entregar vuelto", ex);
                AppLogger.info("EstadiaControlador", userId, "CLICK_CHANGE_DELIVER_BUTTON", targetId, "FAILED",
                        "Error del sistema: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
        vueltoView.setVisible(true);
    }

    private void abrirBodega() {
        String numHabitacionStr = view.getRoomNumberLabel().getText();
        if (numHabitacionStr == null || numHabitacionStr.isEmpty())
            return;

        HabitacionDTO hab = estadiaService.obtenerHabitacionPorNumero(numHabitacionStr);
        if (hab == null)
            return;

        AppLogger.info("EstadiaControlador", "1", "CLICK_STORE_BUTTON", String.valueOf(hab.getIdHabitacion()),
                "SUCCESS", "Abriendo Bodega para habitación: " + numHabitacionStr);

        BodegaView bodegaView = new BodegaView(view);
        new BodegaControlador(bodegaView, hab.getIdHabitacion());
        bodegaView.setVisible(true);

        refrescarEstadoYVista(hab);
    }

    private void abrirCambioHabitacion() {
        String numHabitacionStr = view.getRoomNumberLabel().getText();
        if (numHabitacionStr == null || numHabitacionStr.isEmpty())
            return;

        HabitacionDTO hab = estadiaService.obtenerHabitacionPorNumero(numHabitacionStr);
        if (hab == null)
            return;

        CambioHabitacionView cambioView = new CambioHabitacionView(view);
        cambioView.getChangeButton().addActionListener(e -> {
            String nuevoNum = cambioView.getRoomNumberField().getText().trim();
            if (nuevoNum.isEmpty()) {
                JOptionPane.showMessageDialog(cambioView, "Ingrese un número de habitación válido.");
                return;
            }

            String userId = "1";
            String targetId = String.valueOf(hab.getIdHabitacion());
            AppLogger.info("EstadiaControlador", userId, "CLICK_CHANGE_ROOM_BUTTON", targetId, "PENDING",
                    "Intentando cambiar habitación de " + numHabitacionStr + " a " + nuevoNum);

            try {
                boolean exito = estadiaService.cambiarHabitacion(hab.getIdHabitacion(), nuevoNum);
                if (exito) {
                    AppLogger.info("EstadiaControlador", userId, "CLICK_CHANGE_ROOM_BUTTON", targetId, "SUCCESS",
                            "Cambio de habitación realizado a: " + nuevoNum);
                    JOptionPane.showMessageDialog(cambioView, "Cambio de habitación realizado con éxito.", "Éxito",
                            JOptionPane.INFORMATION_MESSAGE);
                    cambioView.dispose();
                    if (panelHabitaciones != null) {
                        panelHabitaciones.refrescarData();
                    }
                    view.dispose();
                } else {
                    AppLogger.info("EstadiaControlador", userId, "CLICK_CHANGE_ROOM_BUTTON", targetId, "FAILED",
                            "estadiaService devolvió false al intentar cambiar habitación.");
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                AppLogger.warn("EstadiaControlador", "Validación al cambiar habitación: " + ex.getMessage());
                AppLogger.info("EstadiaControlador", userId, "CLICK_CHANGE_ROOM_BUTTON", targetId, "FAILED",
                        "Validación: " + ex.getMessage());
                JOptionPane.showMessageDialog(cambioView, "Atención: " + ex.getMessage(), "Aviso",
                        JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                AppLogger.error("EstadiaControlador", "Excepción técnica al cambiar habitación", ex);
                AppLogger.info("EstadiaControlador", userId, "CLICK_CHANGE_ROOM_BUTTON", targetId, "FAILED",
                        "Error del sistema: " + ex.getMessage());
                JOptionPane.showMessageDialog(cambioView, "Error: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
        cambioView.setVisible(true);
    }

    private void refrescarEstadoYVista(HabitacionDTO hab) {
        if (hab == null)
            return;

        if (panelHabitaciones != null) {
            panelHabitaciones.refrescarData();
        }

        HabitacionDTO habActualizada = estadiaService.obtenerHabitacionPorId(hab.getIdHabitacion());
        if (habActualizada != null) {
            if ("OCUPADA".equals(habActualizada.getEstado())) {
                isRoomOccupied = true;
                view.hideReserveAndRevert();
                cargarDatosEstadiaActiva(habActualizada.getIdHabitacion(), false);
            } else {
                isRoomOccupied = false;
                view.showReserveButton();
                actualizarTotales(habActualizada.getIdHabitacion());
            }
        }
    }

    public void iniciar(int idHabitacion) {
        isLoading = true;

        try {
            limpiarFormulario();

            HabitacionDTO habitacion = estadiaService.obtenerHabitacionPorId((long) idHabitacion);
            if (habitacion != null) {
                view.getRoomNumberLabel().setText(habitacion.getNumero());
                view.getRoomPriceField().setText(habitacion.getPrecio().toString());

                if ("OCUPADA".equals(habitacion.getEstado())) {
                    isRoomOccupied = true;
                    view.hideReserveAndRevert();
                    view.setTimesPanelVisible(true);
                    cargarDatosEstadiaActiva((long) idHabitacion, true);
                } else {
                    isRoomOccupied = false;

                    double precio = habitacion.getPrecio();
                    view.getBalanceLabel().setText(String.format("-%.1f", precio));
                    view.showReserveButton();
                    view.setTimesPanelVisible(false);
                }
            }
        } finally {
            isLoading = false;
        }

        view.setVisible(true);
    }

    private void limpiarFormulario() {
        view.getNumDocumentoField().setText("");
        view.getTipoDocumentoComboBox().setSelectedIndex(0);
        view.getNamesField().setText("");
        view.getBirthDateField().setText("");
        view.getAddressField().setText("");
        view.getPhoneField().setText("");
        view.getCheckOutTimeField().setText("");
        view.getVisitorsField().setText("");
        view.getVisitorsField().setBackground(Color.WHITE);
        view.getVisitorsField().setToolTipText(null);
        view.getPromotionButton().setEnabled(false);

        stopTimer();
        view.setCheckInTimeText("--:--");
        view.setCheckInDateText("");
        view.setExpectedTimeText("--:--");
        view.setExpectedDateText("");
        view.setElapsedTimeText("--:--:--");
        view.getIncreaseField().setText("0.0");
        view.getDiscountField().setText("0.0");

        limpiarTotales();
        captureState();
        view.getRegisterButton().setBackground(Color.BLACK);
    }

    private void cargarDatosEstadiaActiva(Long idHabitacion, boolean updateStateBaseline) {
        boolean wasLoading = isLoading;
        isLoading = true;
        try {
            EstadiaDTO estadia = estadiaService.obtenerEstadiaActivaPorHabitacion(idHabitacion);
            if (estadia != null) {
                view.setTimesPanelVisible(true);
                ClienteDTO cliente = estadia.getCliente();

                if (!"00000000".equals(cliente.getDni())) {
                    if (updateStateBaseline) {
                        view.getNumDocumentoField().setText(cliente.getDni());
                        view.getTipoDocumentoComboBox().setSelectedItem(
                                cliente.getTipoDocumento() != null ? cliente.getTipoDocumento() : "DNI");
                        view.getNamesField().setText(cliente.getNombres());
                        view.getBirthDateField().setText(
                                cliente.getFechaNac() != null ? String.valueOf(cliente.getFechaNac().getYear()) : "");
                        view.getAddressField().setText(cliente.getUbicacion());
                        view.getPhoneField().setText(cliente.getTelefono());
                        view.getCheckOutTimeField().setText("");
                    }
                    view.getPromotionButton().setEnabled(true);
                }

                DetalleCuentaDTO cuenta = estadiaService.obtenerDetalleCuentaPorHabitacion(idHabitacion);
                if (cuenta != null) {
                    view.getIncreaseField().setText(String.valueOf(cuenta.getAumento()));
                    view.getDiscountField().setText(String.valueOf(cuenta.getDescuento()));
                } else {
                    view.getIncreaseField().setText("0.0");
                    view.getDiscountField().setText("0.0");
                }

                if (!"00000000".equals(cliente.getDni())) {
                    String tipoDoc = cliente.getTipoDocumento() != null ? cliente.getTipoDocumento() : "DNI";
                    ClienteVerificadoDTO verificado = estadiaService.verificarDni(cliente.getNumDocumento(), tipoDoc);
                    aplicarEstiloVisitas(verificado, cliente.getNumDocumento(), tipoDoc);
                }

                actualizarTotales(idHabitacion);

                if (estadia.getCheckIn() != null) {
                    DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
                    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

                    view.setCheckInTimeText(estadia.getCheckIn().toLocalTime().format(timeFormatter));
                    view.setCheckInDateText(estadia.getCheckIn().toLocalDate().format(dateFormatter));

                    if (estadia.getCheckOutPrevisto() != null) {
                        view.setExpectedTimeText(estadia.getCheckOutPrevisto().toLocalTime().format(timeFormatter));
                        view.setExpectedDateText(estadia.getCheckOutPrevisto().toLocalDate().format(dateFormatter));
                    } else {
                        view.setExpectedTimeText("--:--");
                        view.setExpectedDateText("--/--/----");
                    }

                    startTimer(estadia.getCheckIn());
                }
            }

            if (updateStateBaseline) {
                captureState();
            } else {
                checkForChanges();
            }
        } finally {
            isLoading = wasLoading;
        }
    }

    private void actualizarTotales(Long idHabitacion) {
        String dni = view.getNumDocumentoField().getText();
        String tipoDoc = (String) view.getTipoDocumentoComboBox().getSelectedItem();
        TotalesEstadiaDTO totales = estadiaService.actualizarYObtenerTotales(idHabitacion, dni, tipoDoc);

        double descuentoIngresado = 0.0;
        try {
            String descStr = view.getDiscountField().getText();
            if (descStr != null && !descStr.trim().isEmpty()) {
                descuentoIngresado = Double.parseDouble(descStr.trim());
            }
        } catch (NumberFormatException e) {
            descuentoIngresado = 0.0;
        }

        if (totales.isEstadiaActiva()) {
            view.getStoreButton().setText("Bodega: " + totales.getTotalBodega());
            view.getPaidButton().setText("Pagado: " + totales.getTotalPagado());

            double saldoNetoCalculado = totales.getSaldoNeto();
            if (Math.abs(totales.getDescuento() - descuentoIngresado) > 0.001) {
                saldoNetoCalculado = totales.getSaldoNeto() + totales.getDescuento() - descuentoIngresado;
            }

            view.getBalanceLabel().setText(String.format("%.1f", saldoNetoCalculado));

            if (totales.getVueltoPendiente() > 0) {
                view.getChangeLabel().setText(String.format("%.1f", totales.getVueltoPendiente()));
            } else {
                view.getChangeLabel().setText("0.0");
            }

            checkForChanges();
        } else {
            limpiarTotales();
            if (totales.isDeudaProvisional()) {
                double saldoNetoCalculado = totales.getSaldoNeto();
                if (descuentoIngresado > 0) {
                    saldoNetoCalculado = totales.getSaldoNeto() + descuentoIngresado;
                }
                view.getBalanceLabel().setText(String.format("%.1f", saldoNetoCalculado));
                checkForChanges();
            }
        }
    }

    private void limpiarTotales() {
        view.getStoreButton().setText("Bodega: 0.0");
        view.getPaidButton().setText("Pagado: 0.0");
        view.getBalanceLabel().setText("0.0");
        if (view.getChangeLabel() != null)
            view.getChangeLabel().setText("0.0");
    }

    private void startTimer(LocalDateTime checkIn) {
        stopTimer();
        timer = new Timer(1000, e -> {
            Duration duration = Duration.between(checkIn, LocalDateTime.now());
            long seconds = duration.getSeconds();
            long h = seconds / 3600;
            long m = (seconds % 3600) / 60;
            long s = seconds % 60;
            view.setElapsedTimeText(String.format("%02d:%02d:%02d", h, m, s));
        });
        timer.start();
    }

    private void stopTimer() {
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
        timer = null;
    }

    private void eliminarEstadia() {
        String numHabitacionStr = view.getRoomNumberLabel().getText();
        HabitacionDTO habitacion = estadiaService.obtenerHabitacionPorNumero(numHabitacionStr);
        if (habitacion == null)
            return;

        int confirm = JOptionPane.showConfirmDialog(view, "¿Estás seguro de ELIMINAR/CANCELAR esta estadía?",
                "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String userId = "1";
            String targetId = String.valueOf(habitacion.getIdHabitacion());
            AppLogger.info("EstadiaControlador", userId, "CLICK_DELETE_ESTADIA", targetId, "PENDING",
                    "Iniciando cancelación de estadía para habitación: " + numHabitacionStr);

            try {
                estadiaService.eliminarEstadia(habitacion.getIdHabitacion());

                AppLogger.info("EstadiaControlador", userId, "CLICK_DELETE_ESTADIA", targetId, "SUCCESS",
                        "Estadía eliminada correctamente.");
                isRoomOccupied = false;
                limpiarFormulario();

                if (panelHabitaciones != null) {
                    panelHabitaciones.refrescarData();
                }
                stopTimer();
                view.dispose();
            } catch (IllegalArgumentException | IllegalStateException e) {
                AppLogger.warn("EstadiaControlador", "Validación al cancelar estadía: " + e.getMessage());
                AppLogger.info("EstadiaControlador", userId, "CLICK_DELETE_ESTADIA", targetId, "FAILED",
                        "Validación: " + e.getMessage());
                JOptionPane.showMessageDialog(view, "Atención: " + e.getMessage(), "Aviso",
                        JOptionPane.WARNING_MESSAGE);
            } catch (Exception e) {
                AppLogger.error("EstadiaControlador", "Excepción técnica al cancelar estadía", e);
                AppLogger.info("EstadiaControlador", userId, "CLICK_DELETE_ESTADIA", targetId, "FAILED",
                        "Error del sistema: " + e.getMessage());
                JOptionPane.showMessageDialog(view, "Error: " + e.getMessage());
            }
        }
    }

    private void finalizarEstadia() {
        String numHabitacionStr = view.getRoomNumberLabel().getText();
        if (numHabitacionStr == null || numHabitacionStr.isEmpty())
            return;

        HabitacionDTO habitacion = estadiaService.obtenerHabitacionPorNumero(numHabitacionStr);
        if (habitacion == null)
            return;

        if (hasUnsavedChanges()) {
            JOptionPane.showMessageDialog(view, "Debe guardar los cambios antes de finalizar la estadía.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (tieneVueltoPendiente()) {
            JOptionPane.showMessageDialog(view,
                    "Tiene un vuelto pendiente por entregar. Entregue el vuelto antes de finalizar la estadía.",
                    "Vuelto Pendiente", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String dni = view.getNumDocumentoField().getText();
        String tipoDoc = (String) view.getTipoDocumentoComboBox().getSelectedItem();

        if (!estadiaService.esDocumentoValido(dni, tipoDoc)) {
            String msgError = "DNI".equals(tipoDoc) ? "El DNI debe tener estrictamente 8 dígitos numéricos."
                    : "El documento extranjero debe tener entre 5 y 20 caracteres alfanuméricos.";
            JOptionPane.showMessageDialog(view, msgError,
                    "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(view,
                "¿Confirmar finalización de estadía?\nSe liberará la habitación y marcará la cuenta como PAGADA.",
                "Finalizar Estadía", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String userId = "1";
            String targetId = String.valueOf(habitacion.getIdHabitacion());
            AppLogger.info("EstadiaControlador", userId, "CLICK_FINISH_ESTADIA", targetId, "PENDING",
                    "Iniciando finalización de estadía para habitación: " + numHabitacionStr);

            try {
                String horaSalidaStr = view.getCheckOutTimeField().getText();
                boolean success = estadiaService.finalizarEstadia(habitacion.getIdHabitacion(), horaSalidaStr);

                if (success) {
                    AppLogger.info("EstadiaControlador", userId, "CLICK_FINISH_ESTADIA", targetId, "SUCCESS",
                            "Estadía finalizada correctamente.");
                    isRoomOccupied = false;
                    limpiarFormulario();
                    if (panelHabitaciones != null) {
                        panelHabitaciones.refrescarData();
                    }
                    stopTimer();
                    view.dispose();
                } else {
                    AppLogger.warn("EstadiaControlador", "Intento de finalizacion fallido en EstadiaService.");
                    AppLogger.info("EstadiaControlador", userId, "CLICK_FINISH_ESTADIA", targetId, "FAILED",
                            "estadiaService devolvió false.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                AppLogger.warn("EstadiaControlador", "Validación al finalizar estadía: " + e.getMessage());
                AppLogger.info("EstadiaControlador", userId, "CLICK_FINISH_ESTADIA", targetId, "FAILED",
                        "Validación falló: " + e.getMessage());
                JOptionPane.showMessageDialog(view, e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
            } catch (Exception e) {
                AppLogger.error("EstadiaControlador", "Excepción técnica al finalizar estadía", e);
                AppLogger.info("EstadiaControlador", userId, "CLICK_FINISH_ESTADIA", targetId, "FAILED",
                        "Error del sistema: " + e.getMessage());
                JOptionPane.showMessageDialog(view, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void guardarCambios() {
        if (isLoading)
            return;

        String numHabitacionStr = view.getRoomNumberLabel().getText();

        if (numHabitacionStr == null || numHabitacionStr.isEmpty()) {
            JOptionPane.showMessageDialog(view, "No se ha especificado un número de habitación.", "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String dni = view.getNumDocumentoField().getText();
        String tipoDoc = (String) view.getTipoDocumentoComboBox().getSelectedItem();
        String nombres = view.getNamesField().getText();
        String nacimientoStr = view.getBirthDateField().getText();
        String direccion = view.getAddressField().getText();
        String celular = view.getPhoneField().getText();
        String horaSalidaStr = view.getCheckOutTimeField().getText();
        String codPromocion = "";

        if (dni.isEmpty()) {
            JOptionPane.showMessageDialog(view, "El número de documento es obligatorio.", "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!estadiaService.esDocumentoValido(dni, tipoDoc)) {
            String msgError = "DNI".equals(tipoDoc)
                    ? "El DNI debe tener estrictamente 8 dígitos numéricos (Formato Perú)."
                    : "El documento extranjero debe tener entre 5 y 20 caracteres alfanuméricos.";
            JOptionPane.showMessageDialog(view, msgError,
                    "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String userId = "1";
        AppLogger.info("EstadiaControlador", userId, "CLICK_SAVE_BUTTON", "N/A", "PENDING",
                "Guardando cambios para habitación: " + numHabitacionStr);

        isLoading = true;
        view.getSaveButton().setEnabled(false);

        try {
            HabitacionDTO habitacion = estadiaService.obtenerHabitacionPorNumero(numHabitacionStr);
            if (habitacion == null) {
                AppLogger.warn("EstadiaControlador",
                        "Habitación no encontrada al intentar guardar: " + numHabitacionStr);
                AppLogger.info("EstadiaControlador", userId, "CLICK_SAVE_BUTTON", "N/A", "FAILED",
                        "Habitación no existe.");
                JOptionPane.showMessageDialog(view, "La habitación especificada no existe.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            String targetId = String.valueOf(habitacion.getIdHabitacion());
            Usuario usuario = new Usuario(1L, "admin");

            estadiaService.guardarCambiosEstadia(
                    habitacion.getIdHabitacion(), dni, tipoDoc, nombres, nacimientoStr,
                    direccion, celular, horaSalidaStr, codPromocion, usuario.getIdUsuario());

            AppLogger.info("EstadiaControlador", userId, "CLICK_SAVE_BUTTON", targetId, "SUCCESS",
                    "Cambios guardados correctamente.");
            view.getPromotionButton().setEnabled(true);

            if (panelHabitaciones != null) {
                panelHabitaciones.refrescarData();
            }

            captureState();
        } catch (IllegalArgumentException | IllegalStateException e) {
            AppLogger.warn("EstadiaControlador", "Validación al guardar cambios: " + e.getMessage());
            AppLogger.info("EstadiaControlador", userId, "CLICK_SAVE_BUTTON", "N/A", "FAILED",
                    "Validación falló: " + e.getMessage());
            JOptionPane.showMessageDialog(view, e.getMessage(), "Error de Validación", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            AppLogger.error("EstadiaControlador", "Excepción técnica al guardar cambios", e);
            AppLogger.info("EstadiaControlador", userId, "CLICK_SAVE_BUTTON", "N/A", "FAILED",
                    "Error del sistema: " + e.getMessage());
            JOptionPane.showMessageDialog(view, "Error al guardar cambios:\n" + e.getMessage(), "Error Crítico",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } finally {
            isLoading = false;
            checkForChanges();
        }
    }

    private void reservarEstadia() {
        String numHabitacionStr = view.getRoomNumberLabel().getText();
        if (numHabitacionStr == null || numHabitacionStr.isEmpty())
            return;

        HabitacionDTO habitacion = estadiaService.obtenerHabitacionPorNumero(numHabitacionStr);
        if (habitacion == null)
            return;

        String userId = "1";
        String targetId = String.valueOf(habitacion.getIdHabitacion());
        AppLogger.info("EstadiaControlador", userId, "CLICK_RESERVE_BUTTON", targetId, "PENDING",
                "Iniciando reserva rápida para habitación: " + numHabitacionStr);

        try {
            Usuario usuario = new Usuario(1L, "admin");
            boolean success = estadiaService.reservarEstadia(habitacion.getIdHabitacion(), usuario.getIdUsuario());

            if (success) {
                AppLogger.info("EstadiaControlador", userId, "CLICK_RESERVE_BUTTON", targetId, "SUCCESS",
                        "Reserva creada correctamente.");

                if (panelHabitaciones != null) {
                    panelHabitaciones.refrescarData();
                }
                view.dispose();
            } else {
                AppLogger.warn("EstadiaControlador", "Intento de reserva fallido en EstadiaService.");
                AppLogger.info("EstadiaControlador", userId, "CLICK_RESERVE_BUTTON", targetId, "FAILED",
                        "estadiaService devolvió false.");
                JOptionPane.showMessageDialog(view, "Error al crear la reserva.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            AppLogger.warn("EstadiaControlador", "Validación al crear reserva: " + e.getMessage());
            AppLogger.info("EstadiaControlador", userId, "CLICK_RESERVE_BUTTON", targetId, "FAILED",
                    "Validación falló: " + e.getMessage());
            JOptionPane.showMessageDialog(view, e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            AppLogger.error("EstadiaControlador", "Excepción técnica al crear reserva", e);
            AppLogger.info("EstadiaControlador", userId, "CLICK_RESERVE_BUTTON", targetId, "FAILED",
                    "Error del sistema: " + e.getMessage());
            JOptionPane.showMessageDialog(view, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
