package controlador;

import util.AppLogger;
import vista.CobroView;

import java.util.function.BiConsumer;
import javax.swing.JOptionPane;

public class CobroControlador {
    private CobroView view;
    private BiConsumer<Double, String> onSaveCallback;

    public CobroControlador(CobroView view, BiConsumer<Double, String> onSaveCallback) {
        this.view = view;
        this.onSaveCallback = onSaveCallback;
        initListeners();
    }

    private void initListeners() {
        view.getRootPane().setDefaultButton(view.getSaveButton());
        view.getSaveButton().addActionListener(e -> guardarCobro());
    }

    private void guardarCobro() {
        String amountStr = view.getAmountField().getText();
        String method = (String) view.getPaymentMethodCombo().getSelectedItem();

        if (amountStr == null || amountStr.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Ingrese un monto válido.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String userId = "1";
        AppLogger.info("CobroControlador", userId, "CLICK_SAVE_PAYMENT", "N/A", "PENDING", "Intentando guardar cobro por monto: " + amountStr + " mediante " + method);

        try {
            Double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                AppLogger.info("CobroControlador", userId, "CLICK_SAVE_PAYMENT", "N/A", "FAILED", "Validación fallida: El monto debe ser mayor a 0.");
                JOptionPane.showMessageDialog(view, "El monto debe ser mayor a 0.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (onSaveCallback != null) {
                onSaveCallback.accept(amount, method);
            }

            AppLogger.info("CobroControlador", userId, "CLICK_SAVE_PAYMENT", "N/A", "SUCCESS", "Validación enviada al callback exitosamente.");
            view.dispose();
        } catch (NumberFormatException e) {
            AppLogger.info("CobroControlador", userId, "CLICK_SAVE_PAYMENT", "N/A", "FAILED", "Validación fallida: " + e.getMessage());
            JOptionPane.showMessageDialog(view, "El monto debe ser un número válido.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
