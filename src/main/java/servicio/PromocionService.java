package servicio;

import modelo.dao.ClienteDAO;
import modelo.dao.ClientePromocionDAO;
import modelo.dao.PromocionDAO;
import modelo.entidad.Cliente;
import modelo.entidad.ClientePromocion;
import modelo.entidad.Promocion;
import servicio.estrategias.IPromocionStrategy;
import servicio.estrategias.PromocionEstandarStrategy;
import servicio.estrategias.PromocionFidelidadStrategy;
import servicio.estrategias.PromocionHab25;
import servicio.estrategias.PromocionMundialStrategy;
import servicio.estrategias.PromocionPrimeraVisita5Soles;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PromocionService {
    private ClienteDAO clienteDAO;
    private PromocionDAO promocionDAO;
    private ClientePromocionDAO clientePromocionDAO;

    public PromocionService() {
        this.clienteDAO = new ClienteDAO();
        this.promocionDAO = new PromocionDAO();
        this.clientePromocionDAO = new ClientePromocionDAO();
    }

    public static class PromocionClienteDTO {
        private Long idCliprom;
        private Promocion promocion;
        private String estado;

        public PromocionClienteDTO(Long idCliprom, Promocion promocion, String estado) {
            this.idCliprom = idCliprom;
            this.promocion = promocion;
            this.estado = estado;
        }

        public Long getIdCliprom() {
            return idCliprom;
        }

        public Promocion getPromocion() {
            return promocion;
        }

        public String getEstado() {
            return estado;
        }
    }

    public Cliente buscarClientePorNumDocumento(String numDocumento) {
        if (numDocumento == null || numDocumento.isEmpty()) {
            return null;
        }
        return clienteDAO.buscarPorNumDocumento(numDocumento);
    }

    public List<PromocionClienteDTO> obtenerPromocionesConEstado(Long idCliente) {
        List<PromocionClienteDTO> detalles = new ArrayList<>();
        List<Promocion> vigentes = promocionDAO.listarVigentes();

        for (Promocion promo : vigentes) {
            ClientePromocion cp = clientePromocionDAO.buscar(idCliente, promo.getIdPromocion());
            String estadoActual = "pendiente";

            if (cp == null) {
                ClientePromocion nuevoCp = new ClientePromocion(idCliente, promo.getIdPromocion(), "pendiente");
                clientePromocionDAO.guardar(nuevoCp);
                cp = clientePromocionDAO.buscar(idCliente, promo.getIdPromocion());
            } else {
                estadoActual = cp.getEstado();
            }

            if (cp != null) {
                detalles.add(new PromocionClienteDTO(cp.getIdCliprom(), promo, estadoActual));
            }
        }
        return detalles;
    }

    public boolean actualizarEstadoPromocion(Long idCliprom, String estado) {
        return clientePromocionDAO.actualizarEstado(idCliprom, estado, LocalDateTime.now().toString());
    }

    private Map<String, IPromocionStrategy> estrategiasProcesador;

    private void inicializarEstrategias() {
        // Cada código de promoción tiene su propia regla de negocio.
        estrategiasProcesador = new HashMap<>();
        estrategiasProcesador.put("FRECUENTE", new PromocionFidelidadStrategy());
        estrategiasProcesador.put("HAB25", new PromocionHab25());
        estrategiasProcesador.put("MUNDIAL", new PromocionMundialStrategy());
        estrategiasProcesador.put("PRIMERA_VISITA_5S", new PromocionPrimeraVisita5Soles());
        estrategiasProcesador.put("DEFAULT", new PromocionEstandarStrategy());
    }

    public String obtenerMotivoSiAplica(Long idCliente, Promocion promocion) {
        if (promocion == null) return null;

        if (estrategiasProcesador == null) {
            inicializarEstrategias();
        }

        IPromocionStrategy estrategia = estrategiasProcesador.get(promocion.getCodigo());

        if (estrategia == null) {
            estrategia = estrategiasProcesador.get("DEFAULT");
        }

        if (estrategia != null && estrategia.esAplicable(idCliente, promocion)) {
            return estrategia.obtenerMotivoBeneficio(promocion);
        }

        return null;
    }
}
