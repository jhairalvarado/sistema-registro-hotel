package servicio;

import modelo.dao.ClienteDAO;
import modelo.dao.ConsumoDAO;
import modelo.dao.CuentaEstadiaDAO;
import modelo.dao.EstadiaDAO;
import modelo.dao.HabitacionDAO;
import modelo.dao.ProductoDAO;
import modelo.entidad.Cliente;
import modelo.entidad.Consumo;
import modelo.entidad.CuentaEstadia;
import modelo.entidad.Estadia;
import modelo.entidad.Habitacion;
import modelo.entidad.Producto;
import modelo.entidad.Usuario;

import java.time.LocalDateTime;
import java.util.List;

public class BodegaService {
    private ProductoDAO productoDAO;
    private EstadiaDAO estadiaDAO;
    private ClienteDAO clienteDAO;
    private CuentaEstadiaDAO cuentaEstadiaDAO;
    private ConsumoDAO consumoDAO;
    private HabitacionDAO habitacionDAO;

    public BodegaService() {
        this.productoDAO = new ProductoDAO();
        this.estadiaDAO = new EstadiaDAO();
        this.clienteDAO = new ClienteDAO();
        this.cuentaEstadiaDAO = new CuentaEstadiaDAO();
        this.consumoDAO = new ConsumoDAO();
        this.habitacionDAO = new HabitacionDAO();
    }

    public List<Producto> obtenerTodosLosProductos() {
        return productoDAO.listarTodos();
    }

    public List<Consumo> obtenerConsumosPorHabitacion(Long idHabitacion) {
        Estadia estadia = estadiaDAO.obtenerEstadiaActivaPorHabitacion(idHabitacion);
        if (estadia == null)
            return null;

        CuentaEstadia cuenta = cuentaEstadiaDAO.obtenerCuenta(estadia.getIdEstadia());
        if (cuenta == null)
            return null;

        return consumoDAO.listarPorCuenta(cuenta.getIdCuenta());
    }

    public double calcularTotalGeneral(Long idHabitacion) {
        Estadia estadia = estadiaDAO.obtenerEstadiaActivaPorHabitacion(idHabitacion);
        if (estadia != null) {
            CuentaEstadia cuenta = cuentaEstadiaDAO.obtenerCuenta(estadia.getIdEstadia());
            if (cuenta != null) {
                return cuenta.getTotalConsumos();
            }
        }
        return 0.0;
    }

    public boolean guardarConsumo(Long idHabitacion, Producto producto, int cantidad, Usuario usuarioLogueado)
            throws Exception {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }

        Estadia estadia = estadiaDAO.obtenerEstadiaActivaPorHabitacion(idHabitacion);

        if (estadia == null) {
            Cliente clienteGenerico = clienteDAO.buscarPorNumDocumento("00000000");
            if (clienteGenerico == null) {
                clienteGenerico = new Cliente("DNI", "00000000", "CLIENTE GENERICO");
                clienteGenerico.setUbicacion("-");
                clienteGenerico.setTelefono("-");
                clienteDAO.guardar(clienteGenerico);
                clienteGenerico = clienteDAO.buscarPorNumDocumento("00000000");
            }

            estadia = new Estadia();
            estadia.setCliente(clienteGenerico);
            Habitacion hab = habitacionDAO.obtenerPorId(idHabitacion);
            if (hab == null)
                throw new Exception("Habitación no encontrada");

            estadia.setHabitacion(hab);
            estadia.setUsuario(usuarioLogueado);
            estadia.setCheckIn(LocalDateTime.now());
            estadia.setCheckOutPrevisto(LocalDateTime.now().plusHours(24));
            estadia.setDuracionContratada(1);
            estadia.setEstado("ACTIVA");

            Long idEstadia = estadiaDAO.guardar(estadia);
            if (idEstadia != -1) {
                estadia.setIdEstadia(idEstadia);
                habitacionDAO.actualizarEstado(idHabitacion, "OCUPADA");
            } else {
                throw new Exception("Error al crear la estadía automática.");
            }
        }

        CuentaEstadia cuenta = cuentaEstadiaDAO.obtenerCuenta(estadia.getIdEstadia());
        if (cuenta == null) {
            cuenta = new CuentaEstadia(estadia);
            Habitacion habInfo = habitacionDAO.obtenerPorId(idHabitacion);
            if (habInfo != null) {
                cuenta.setTotalHabitacion(habInfo.getPrecio());
            }
            Long idCuenta = cuentaEstadiaDAO.guardar(cuenta);
            cuenta.setIdCuenta(idCuenta);
        }

        Consumo consumo = new Consumo(cuenta, producto, cantidad, usuarioLogueado);
        consumoDAO.guardar(consumo);

        double nuevoTotalConsumo = cuenta.getTotalConsumos() + consumo.getSubtotal();
        cuenta.setTotalConsumos(nuevoTotalConsumo);
        return cuentaEstadiaDAO.actualizar(cuenta);
    }

    public boolean actualizarConsumo(Consumo consumo, int nuevaCantidad, Long idHabitacion) throws Exception {
        if (nuevaCantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }

        double subtotalAnterior = consumo.getSubtotal();
        double nuevoSubtotal = nuevaCantidad * consumo.getPrecioUnitario();

        consumo.setCantidad(nuevaCantidad);
        consumo.setSubtotal(nuevoSubtotal);

        Long idCuenta = consumo.getCuenta() != null ? consumo.getCuenta().getIdCuenta() : -1;
        if (idCuenta == -1 || idCuenta == 0) {
            Estadia estadia = estadiaDAO.obtenerEstadiaActivaPorHabitacion(idHabitacion);
            if (estadia != null) {
                CuentaEstadia cuenta = cuentaEstadiaDAO.obtenerCuenta(estadia.getIdEstadia());
                if (cuenta != null) {
                    idCuenta = cuenta.getIdCuenta();
                }
            }
        }

        if (idCuenta == -1 || idCuenta == 0) {
            throw new Exception("No se pudo obtener la cuenta asociada a la habitación.");
        }

        if (consumo.getCuenta() == null) {
            CuentaEstadia c = new CuentaEstadia();
            c.setIdCuenta(idCuenta);
            consumo.setCuenta(c);
        } else {
            consumo.getCuenta().setIdCuenta(idCuenta);
        }

        return consumoDAO.actualizar(consumo, subtotalAnterior);
    }

    public boolean eliminarConsumo(Consumo consumo, Long idHabitacion) throws Exception {
        Long idCuenta = consumo.getCuenta() != null ? consumo.getCuenta().getIdCuenta() : -1;

        if (idCuenta == -1 || idCuenta == 0) {
            Estadia estadia = estadiaDAO.obtenerEstadiaActivaPorHabitacion(idHabitacion);
            if (estadia != null) {
                CuentaEstadia cuenta = cuentaEstadiaDAO.obtenerCuenta(estadia.getIdEstadia());
                if (cuenta != null) {
                    idCuenta = cuenta.getIdCuenta();
                }
            }
        }

        if (idCuenta == -1 || idCuenta == 0) {
            throw new Exception("No se pudo obtener la cuenta asociada a la habitación.");
        }

        return consumoDAO.eliminar(consumo.getIdConsumo(), idCuenta, consumo.getSubtotal());
    }
}
