package app;

import com.formdev.flatlaf.FlatLightLaf;
import modelo.dao.ApuestaMundialDAO;
import modelo.dao.ClientePromocionDAO;
import modelo.dao.PromocionDAO;
import util.AppLogger;
import vista.PanelHabitacionesView;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class Main {
    public static void main(String[] args) {
        Thread.setDefaultUncaughtExceptionHandler(
                (t, e) -> AppLogger.fatal("Main", "Excepción no manejada en el hilo " + t.getName(), e));

        AppLogger.info("Main", "Sistema", "APP_STARTUP", "N/A", "SUCCESS",
                "Aplicación iniciada correctamente.");

        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (UnsupportedLookAndFeelException e) {
            AppLogger.warn("Main", "No se pudo cargar FlatLaf. Usando tema por defecto: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            new ClientePromocionDAO().crearTablaSiNoExiste();
            new ApuestaMundialDAO().crearTablaSiNoExiste();
            new PromocionDAO().insertarPromoMundialSiNoExiste();
            new PromocionDAO().insertarPromoPrimeraVisita5SSiNoExiste();

            PanelHabitacionesView panel = new PanelHabitacionesView();
            panel.setVisible(true);
        });
    }
}
