package controlador;

import modelo.entidad.Consumo;
import modelo.entidad.Producto;
import modelo.entidad.Usuario;
import servicio.BodegaService;
import util.AppLogger;
import vista.BodegaView;
import vista.CantidadView;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class BodegaControlador {
    private BodegaView view;
    private Long idHabitacion;
    private BodegaService bodegaService;

    private List<Producto> listaProductos;
    private List<Consumo> listaConsumos;

    public BodegaControlador(BodegaView view, Long idHabitacion) {
        this.view = view;
        this.idHabitacion = idHabitacion;
        this.bodegaService = new BodegaService();

        cargarProductos();
        initListeners();
        cargarTablaConsumos();
        calcularTotalGeneral();

        this.view.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                view.getProductField().requestFocusInWindow();
            }
        });
    }

    private void cargarProductos() {
        listaProductos = bodegaService.obtenerTodosLosProductos();
    }

    private void initListeners() {
        view.getProductField().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                verificarProducto(false);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                verificarProducto(false);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                verificarProducto(false);
            }
        });

        view.getProductField().addActionListener(e -> verificarProducto(true));
        view.getBtnEliminar().addActionListener(e -> eliminarConsumo());
        view.getBtnEditar().addActionListener(e -> editarConsumo());
        view.getBtnGuardar().addActionListener(e -> view.dispose());
    }

    private void editarConsumo() {
        int selectedRow = view.getTable().getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(view, "Seleccione un consumo para editar.");
            return;
        }

        if (listaConsumos == null || selectedRow >= listaConsumos.size()) {
            return;
        }

        Consumo consumo = listaConsumos.get(selectedRow);

        SwingUtilities.invokeLater(() -> {
            CantidadView cantidadView = new CantidadView(view);
            cantidadView.setProductName("Editar: " + consumo.getProducto().getNombre());
            cantidadView.getQuantityField().setText(String.valueOf(consumo.getCantidad()));
            cantidadView.setSubTotal(String.valueOf(consumo.getSubtotal()));

            cantidadView.getQuantityField().getDocument().addDocumentListener(new DocumentListener() {
                private void updateSubtotal() {
                    try {
                        int cant = Integer.parseInt(cantidadView.getQuantityField().getText());
                        double sub = cant * consumo.getPrecioUnitario();
                        cantidadView.setSubTotal(String.valueOf(sub));
                    } catch (NumberFormatException e) {
                        cantidadView.setSubTotal("0.0");
                    }
                }

                public void insertUpdate(DocumentEvent e) {
                    updateSubtotal();
                }

                public void removeUpdate(DocumentEvent e) {
                    updateSubtotal();
                }

                public void changedUpdate(DocumentEvent e) {
                    updateSubtotal();
                }
            });

            cantidadView.getBtnGuardar().addActionListener(e -> {
                try {
                    int nuevaCantidad = Integer.parseInt(cantidadView.getQuantityField().getText());
                    if (nuevaCantidad <= 0)
                        return;

                    String userId = "1";
                    String targetId = String.valueOf(consumo.getIdConsumo());
                    AppLogger.info("BodegaControlador", userId, "CLICK_EDIT_CONSUMPTION", targetId, "PENDING", "Intentando editar cantidad a " + nuevaCantidad + " para producto: " + consumo.getProducto().getNombre());

                    boolean exito = false;
                    try {
                        exito = bodegaService.actualizarConsumo(consumo, nuevaCantidad, idHabitacion);
                    } catch (IllegalArgumentException | IllegalStateException ex) {
                        AppLogger.warn("BodegaControlador", "Validación al editar consumo: " + ex.getMessage());
                        AppLogger.info("BodegaControlador", userId, "CLICK_EDIT_CONSUMPTION", targetId, "FAILED", "Validación: " + ex.getMessage());
                        JOptionPane.showMessageDialog(view, "Atención: " + ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
                        return;
                    } catch (Exception ex) {
                        AppLogger.error("BodegaControlador", "Excepción técnica al editar consumo", ex);
                        AppLogger.info("BodegaControlador", userId, "CLICK_EDIT_CONSUMPTION", targetId, "FAILED", "Error: " + ex.getMessage());
                        JOptionPane.showMessageDialog(view, "Error del sistema: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    if (exito) {
                        AppLogger.info("BodegaControlador", userId, "CLICK_EDIT_CONSUMPTION", targetId, "SUCCESS", "Consumo actualizado correctamente.");
                        cargarTablaConsumos();
                        calcularTotalGeneral();
                        cantidadView.dispose();
                    } else {
                        AppLogger.warn("BodegaControlador", "Intento de edición fallido en BodegaService.");
                        AppLogger.info("BodegaControlador", userId, "CLICK_EDIT_CONSUMPTION", targetId, "FAILED", "bodegaService devolvió false.");
                        JOptionPane.showMessageDialog(view, "Error al actualizar.");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(cantidadView, "Cantidad inválida.");
                }
            });

            cantidadView.getRootPane().setDefaultButton(cantidadView.getBtnGuardar());
            cantidadView.setVisible(true);
        });
    }

    private void eliminarConsumo() {
        int selectedRow = view.getTable().getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(view, "Seleccione un consumo para eliminar.");
            return;
        }

        if (listaConsumos == null || selectedRow >= listaConsumos.size()) {
            return;
        }

        Consumo consumo = listaConsumos.get(selectedRow);

        int confirm = JOptionPane.showConfirmDialog(view,
                "¿Seguro de eliminar el consumo de: " + consumo.getProducto().getNombre() + "?",
                "Eliminar Consumo",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String userId = "1";
            String targetId = consumo.getIdConsumo() != null ? String.valueOf(consumo.getIdConsumo()) : "N/A";
            AppLogger.info("BodegaControlador", userId, "CLICK_DELETE_BUTTON", targetId, "PENDING", "Inicio eliminación de consumo de: " + consumo.getProducto().getNombre());

            boolean exito = false;
            try {
                exito = bodegaService.eliminarConsumo(consumo, idHabitacion);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                AppLogger.warn("BodegaControlador", "Validación al eliminar consumo: " + ex.getMessage());
                AppLogger.info("BodegaControlador", userId, "CLICK_DELETE_BUTTON", targetId, "FAILED", "Validación: " + ex.getMessage());
                JOptionPane.showMessageDialog(view, "Atención: " + ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            } catch (Exception ex) {
                AppLogger.error("BodegaControlador", "Excepción técnica al eliminar consumo", ex);
                AppLogger.info("BodegaControlador", userId, "CLICK_DELETE_BUTTON", targetId, "FAILED", "Error: " + ex.getMessage());
                JOptionPane.showMessageDialog(view, "Error del sistema: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (exito) {
                AppLogger.info("BodegaControlador", userId, "CLICK_DELETE_BUTTON", targetId, "SUCCESS", "Consumo eliminado correctamente.");
                cargarTablaConsumos();
                calcularTotalGeneral();
            } else {
                AppLogger.warn("BodegaControlador", "Intento de eliminación fallido en BodegaService.");
                AppLogger.info("BodegaControlador", userId, "CLICK_DELETE_BUTTON", targetId, "FAILED", "bodegaService devolvió false.");
                JOptionPane.showMessageDialog(view, "Error al eliminar consumo.");
            }
        }
    }

    private void verificarProducto(boolean showNotFoundMessage) {
        String texto = view.getProductField().getText().trim();
        if (texto.isEmpty())
            return;

        String busqueda = texto.toLowerCase();

        for (Producto p : listaProductos) {
            String codigo = p.getCodigo() != null ? p.getCodigo().toLowerCase() : "";
            String nombre = p.getNombre() != null ? p.getNombre().toLowerCase() : "";

            if (codigo.equals(busqueda) || nombre.equals(busqueda)) {
                abrirCantidadView(p);
                return;
            }
        }

        if (showNotFoundMessage) {
            JOptionPane.showMessageDialog(view, "Producto no encontrado (debe ser exacto): " + texto, "Búsqueda Exacta",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void abrirCantidadView(Producto p) {
        SwingUtilities.invokeLater(() -> {
            view.getProductField().setText("");

            CantidadView cantidadView = new CantidadView(view);
            cantidadView.setProductName(p.getNombre());

            cantidadView.getQuantityField().getDocument().addDocumentListener(new DocumentListener() {
                private void updateSubtotal() {
                    try {
                        int cant = Integer.parseInt(cantidadView.getQuantityField().getText());
                        double sub = cant * p.getPrecioUni();
                        cantidadView.setSubTotal(String.valueOf(sub));
                    } catch (NumberFormatException e) {
                        cantidadView.setSubTotal("0.0");
                    }
                }

                @Override
                public void insertUpdate(DocumentEvent e) {
                    updateSubtotal();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    updateSubtotal();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    updateSubtotal();
                }
            });

            cantidadView.setSubTotal(String.valueOf(p.getPrecioUni()));

            cantidadView.getBtnGuardar().addActionListener(e -> {
                guardarConsumo(p, cantidadView.getQuantityField().getText());
                cantidadView.dispose();
            });

            cantidadView.getRootPane().setDefaultButton(cantidadView.getBtnGuardar());
            cantidadView.setVisible(true);
        });
    }

    private void guardarConsumo(Producto producto, String cantidadStr) {
        try {
            int cantidad = Integer.parseInt(cantidadStr);
            if (cantidad <= 0)
                return;

            Usuario usuarioActual = new Usuario(1L, "admin");

            String userId = String.valueOf(usuarioActual.getIdUsuario());
            String targetId = String.valueOf(producto.getIdProducto());
            AppLogger.info("BodegaControlador", userId, "CLICK_ADD_CONSUMPTION", targetId, "PENDING", "Agregando cantidad " + cantidad + " de producto: " + producto.getNombre());

            boolean exito = bodegaService.guardarConsumo(idHabitacion, producto, cantidad, usuarioActual);

            if (exito) {
                AppLogger.info("BodegaControlador", userId, "CLICK_ADD_CONSUMPTION", targetId, "SUCCESS", "Consumo agregado correctamente.");
                cargarTablaConsumos();
                calcularTotalGeneral();
            } else {
                AppLogger.warn("BodegaControlador", "Intento de agregar consumo fallido en BodegaService.");
                AppLogger.info("BodegaControlador", userId, "CLICK_ADD_CONSUMPTION", targetId, "FAILED", "bodegaService devolvió false.");
                JOptionPane.showMessageDialog(view, "Error al guardar el consumo.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(view, "Cantidad inválida.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            AppLogger.warn("BodegaControlador", "Validación al guardar consumo: " + e.getMessage());
            JOptionPane.showMessageDialog(view, "Atención: " + e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            AppLogger.error("BodegaControlador", "Excepción técnica al guardar consumo", e);
            JOptionPane.showMessageDialog(view, "Error del sistema: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarTablaConsumos() {
        DefaultTableModel model = view.getTableModel();
        model.setRowCount(0);

        this.listaConsumos = bodegaService.obtenerConsumosPorHabitacion(idHabitacion);

        if (this.listaConsumos == null)
            return;

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        for (Consumo c : listaConsumos) {
            String fechaStr = "";
            String horaStr = "";

            if (c.getFechaHora() != null) {
                fechaStr = c.getFechaHora().toLocalDate().format(dateFormatter);
                horaStr = c.getFechaHora().toLocalTime().format(timeFormatter);
            }

            Object[] row = {
                    c.getProducto().getNombre(),
                    c.getCantidad(),
                    c.getSubtotal(),
                    horaStr,
                    fechaStr
            };
            model.addRow(row);
        }
    }

    private void calcularTotalGeneral() {
        double total = bodegaService.calcularTotalGeneral(idHabitacion);
        view.setTotal(String.valueOf(total));
    }
}
