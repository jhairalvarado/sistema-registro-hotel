package servicio;

import config.ConexionDB;
import modelo.dao.ApuestaMundialDAO;
import modelo.dao.ClienteDAO;
import modelo.dao.ClientePromocionDAO;
import modelo.dao.ConsumoDAO;
import modelo.dao.CuentaEstadiaDAO;
import modelo.dao.EntregaVueltoDAO;
import modelo.dao.EstadiaDAO;
import modelo.dao.HabitacionDAO;
import modelo.dao.PromocionDAO;
import modelo.dao.TransaccionPagoDAO;
import modelo.dto.ClienteDTO;
import modelo.dto.ClienteVerificadoDTO;
import modelo.dto.DetalleCuentaDTO;
import modelo.dto.EstadiaDTO;
import modelo.dto.HabitacionDTO;
import modelo.dto.TotalesEstadiaDTO;
import modelo.entidad.Cliente;
import modelo.entidad.ClientePromocion;
import modelo.entidad.CuentaEstadia;
import modelo.entidad.Estadia;
import modelo.entidad.Habitacion;
import modelo.entidad.Promocion;
import modelo.entidad.TransaccionPago;
import modelo.entidad.Usuario;
import modelo.entidad.Vuelto;
import servicio.api.DniApiClient;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

public class EstadiaService {
    private EstadiaDAO estadiaDAO;
    private ClienteDAO clienteDAO;
    private CuentaEstadiaDAO cuentaEstadiaDAO;
    private HabitacionDAO habitacionDAO;
    private PromocionDAO promocionDAO;
    private ClientePromocionDAO clientePromocionDAO;
    private TransaccionPagoDAO transaccionPagoDAO;
    private DniApiClient dniApiClient;

    public EstadiaService() {
        this.estadiaDAO = new EstadiaDAO();
        this.clienteDAO = new ClienteDAO();
        this.cuentaEstadiaDAO = new CuentaEstadiaDAO();
        this.habitacionDAO = new HabitacionDAO();
        this.promocionDAO = new PromocionDAO();
        this.clientePromocionDAO = new ClientePromocionDAO();
        this.transaccionPagoDAO = new TransaccionPagoDAO();
        this.dniApiClient = new DniApiClient();
    }

    public DetalleCuentaDTO obtenerDetalleCuentaPorHabitacion(Long idHabitacion) {
        Estadia estadia = estadiaDAO.obtenerEstadiaActivaPorHabitacion(idHabitacion);
        if (estadia == null)
            return null;

        CuentaEstadia cuenta = cuentaEstadiaDAO.obtenerCuenta(estadia.getIdEstadia());
        if (cuenta == null)
            return null;

        DetalleCuentaDTO dto = new DetalleCuentaDTO();
        dto.setIdCuenta(cuenta.getIdCuenta());
        dto.setSaldo(cuenta.getSaldo());
        dto.setAumento(cuenta.getAumento());
        dto.setDescuento(cuenta.getDescuento());
        return dto;
    }

    public HabitacionDTO obtenerHabitacionPorNumero(String numero) {
        return mapearHabitacionADTO(habitacionDAO.buscarPorNumero(numero));
    }

    public HabitacionDTO obtenerHabitacionPorId(Long id) {
        return mapearHabitacionADTO(habitacionDAO.obtenerPorId(id));
    }

    public EstadiaDTO obtenerEstadiaActivaPorHabitacion(Long idHabitacion) {
        return mapearEstadiaADTO(estadiaDAO.obtenerEstadiaActivaPorHabitacion(idHabitacion));
    }

    public boolean registrarEntregaVuelto(Long idCuenta, double monto, String metodo, Long idUsuario) {
        CuentaEstadia cuenta = cuentaEstadiaDAO.obtenerPorId(idCuenta);
        if (cuenta == null)
            return false;

        Vuelto vueltoObj = new Vuelto();
        vueltoObj.setCuenta(cuenta);
        vueltoObj.setUsuario(new Usuario(idUsuario, "admin"));
        vueltoObj.setMonto(monto);
        vueltoObj.setMetodoEntrega(metodo);
        vueltoObj.setFechaHora(LocalDateTime.now());

        EntregaVueltoDAO entregaVueltoDAO = new EntregaVueltoDAO();
        return entregaVueltoDAO.guardar(vueltoObj);
    }

    public boolean registrarPago(Long idHabitacion, Double monto, String metodo) throws Exception {
        Habitacion hab = habitacionDAO.obtenerPorId(idHabitacion);
        if (hab == null)
            return false;

        Estadia estadiaExistente = estadiaDAO.obtenerEstadiaActivaPorHabitacion(idHabitacion);
        Estadia estadiaProcesar = estadiaExistente;

        if (estadiaProcesar == null) {
            Cliente clienteGenerico = clienteDAO.buscarPorNumDocumento("00000000");

            if (clienteGenerico == null) {
                clienteGenerico = new Cliente("DNI", "00000000", "CLIENTE GENERICO");
                clienteGenerico.setUbicacion("-");
                clienteGenerico.setTelefono("-");
                clienteDAO.guardar(clienteGenerico);
                clienteGenerico = clienteDAO.buscarPorNumDocumento("00000000");
            }

            Estadia nuevaEstadia = new Estadia();
            nuevaEstadia.setCliente(clienteGenerico);
            nuevaEstadia.setHabitacion(hab);
            nuevaEstadia.setUsuario(new Usuario(1L, "admin"));
            nuevaEstadia.setCheckIn(LocalDateTime.now());
            int duracion = calcularHorasPorPrecio(hab.getPrecio());
            nuevaEstadia.setCheckOutPrevisto(LocalDateTime.now().plusHours(duracion));
            nuevaEstadia.setDuracionContratada(duracion);
            nuevaEstadia.setEstado("ACTIVA");

            Long idEstadia = estadiaDAO.guardar(nuevaEstadia);
            if (idEstadia == -1)
                return false;

            nuevaEstadia.setIdEstadia(idEstadia);
            estadiaProcesar = nuevaEstadia;

            CuentaEstadia nuevaCuenta = new CuentaEstadia(nuevaEstadia);
            nuevaCuenta.setTotalHabitacion(hab.getPrecio());
            cuentaEstadiaDAO.guardar(nuevaCuenta);

            habitacionDAO.actualizarEstado(hab.getIdHabitacion(), "OCUPADA");
        }

        CuentaEstadia cuenta = cuentaEstadiaDAO.obtenerCuenta(estadiaProcesar.getIdEstadia());
        if (cuenta == null)
            return false;

        TransaccionPago pago = new TransaccionPago();
        pago.setCuenta(cuenta);
        pago.setUsuario(new Usuario(1L, "admin"));
        pago.setMonto(monto);
        pago.setMetodoPago(metodo);
        pago.setFechaHora(LocalDateTime.now());

        return transaccionPagoDAO.guardar(pago);
    }

    public TotalesEstadiaDTO actualizarYObtenerTotales(Long idHabitacion, String numDocumentoProvisional,
            String tipoDocumento) {
        TotalesEstadiaDTO dto = new TotalesEstadiaDTO();

        Estadia estadia = estadiaDAO.obtenerEstadiaActivaPorHabitacion(idHabitacion);
        if (estadia != null) {
            CuentaEstadia cuenta = cuentaEstadiaDAO.obtenerCuenta(estadia.getIdEstadia());
            if (cuenta != null) {
                Double valorHabitacion = cuenta.getTotalHabitacion();
                if (valorHabitacion != null && valorHabitacion > 0.0) {
                    cuenta.setTotalHabitacion(valorHabitacion);
                }

                double descuentoAplicado = cuenta.getDescuento();

                double saldoNeto = cuenta.getSaldo();
                double vueltoPendiente = saldoNeto > 0 ? saldoNeto : 0.0;

                dto.setTotalBodega(cuenta.getTotalConsumos());
                dto.setTotalPagado(cuenta.getTotalPagos());
                dto.setSaldoNeto(saldoNeto);
                dto.setVueltoPendiente(vueltoPendiente);
                dto.setDescuento(descuentoAplicado);

                cuentaEstadiaDAO.actualizar(cuenta);
                dto.setEstadiaActiva(true);
            }
        } else {
            dto.setEstadiaActiva(false);
            Habitacion habitacion = habitacionDAO.obtenerPorId(idHabitacion);
            if (habitacion != null && !"OCUPADA".equals(habitacion.getEstado())) {
                double precioHab = habitacion.getPrecio();
                double provDescuento = 0.0;

                double saldoNeto = -(precioHab - provDescuento);
                dto.setSaldoNeto(saldoNeto);
                dto.setDeudaProvisional(true);
                dto.setDescuento(provDescuento);
            }
        }
        return dto;
    }

    public void actualizarAumentoCuenta(Long idHabitacion, double montoAumento) {
        Estadia estadia = estadiaDAO.obtenerEstadiaActivaPorHabitacion(idHabitacion);
        if (estadia != null && estadia.getCheckIn() != null) {
            CuentaEstadia cuenta = cuentaEstadiaDAO.obtenerCuenta(estadia.getIdEstadia());
            if (cuenta != null) {
                cuenta.setAumento(montoAumento);
                cuentaEstadiaDAO.actualizar(cuenta);
            }
        }
    }

    public void actualizarDescuentoCuenta(Long idHabitacion, double montoDescuento) {
        Estadia estadia = estadiaDAO.obtenerEstadiaActivaPorHabitacion(idHabitacion);
        if (estadia != null && estadia.getCheckIn() != null) {
            CuentaEstadia cuenta = cuentaEstadiaDAO.obtenerCuenta(estadia.getIdEstadia());
            if (cuenta != null) {
                cuenta.setDescuento(montoDescuento);
                cuentaEstadiaDAO.actualizar(cuenta);
            }
        }
    }

    public boolean esDocumentoValido(String numDocumento, String tipoDocumento) {
        if (numDocumento == null || numDocumento.trim().isEmpty() || tipoDocumento == null)
            return false;
        if ("DNI".equals(tipoDocumento)) {
            return numDocumento.matches("\\d{8}");
        } else if ("EXTRANJERO".equals(tipoDocumento)) {
            return numDocumento.matches("[a-zA-Z0-9]{5,20}");
        }
        return false;
    }

    public Optional<String> consultarNombrePorApi(String numDocumento, String tipoDocumento) {
        if (!"DNI".equals(tipoDocumento) || !esDocumentoValido(numDocumento, tipoDocumento)) {
            return Optional.empty();
        }
        return dniApiClient.consultarNombrePorDni(numDocumento.trim());
    }

    public ClienteVerificadoDTO verificarDni(String numDocumento, String tipoDocumento) {
        if (esDocumentoValido(numDocumento, tipoDocumento)) {
            Cliente cliente = clienteDAO.buscarPorNumDocumento(numDocumento);
            if (cliente != null) {
                int visitas = clienteDAO.contarVisitasFinalizadas(cliente.getIdCliente());
                boolean esNuevo = clienteDAO.esClienteNuevoDelSistema(cliente.getIdCliente());

                if (!esNuevo) {
                    visitas += 1;
                }
                boolean haRecibido5Soles = clienteDAO.haRecibidoDescuento5Soles(cliente.getIdCliente());
                boolean tieneDescuentoPendiente = clienteDAO.tieneDescuento5SolesPendiente(cliente.getIdCliente());
                return new ClienteVerificadoDTO(mapearClienteADTO(cliente), visitas, true, !esNuevo, haRecibido5Soles,
                        tieneDescuentoPendiente);
            }
        }
        return new ClienteVerificadoDTO(null, 0, false, false, false, false);
    }

    public void guardarCambiosEstadia(
            Long idHabitacion, String numDocumento, String tipoDocumento, String nombres, String nacimientoStr,
            String direccion, String celular, String horaSalidaStr, String codPromocion,
            Long idUsuario) throws Exception {
        LocalDate nacimiento = null;
        if (nacimientoStr != null && !nacimientoStr.isEmpty()) {
            try {
                if (nacimientoStr.trim().matches("\\d{4}")) {
                    int year = Integer.parseInt(nacimientoStr.trim());
                    nacimiento = LocalDate.of(year, 1, 1);
                } else {
                    nacimiento = LocalDate.parse(nacimientoStr);
                }
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException(
                        "Formato de fecha de nacimiento inválido. Use AÑO (YYYY) o AAAA-MM-DD.");
            }
        }

        Habitacion habitacion = habitacionDAO.obtenerPorId(idHabitacion);
        if (habitacion == null) {
            throw new Exception("La habitación especificada no existe.");
        }

        Estadia estadiaExistente = estadiaDAO.obtenerEstadiaActivaPorHabitacion(habitacion.getIdHabitacion());

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            Cliente cliente = clienteDAO.buscarPorNumDocumento(conn, numDocumento);
            if (cliente == null) {
                cliente = new Cliente(tipoDocumento, numDocumento, nombres.isEmpty() ? "Cliente Nuevo" : nombres);
                cliente.setFechaNac(nacimiento);
                cliente.setUbicacion(direccion);
                cliente.setTelefono(celular);
                if (!clienteDAO.guardar(conn, cliente)) {
                    throw new Exception("Error al guardar el nuevo cliente.");
                }
                cliente = clienteDAO.buscarPorNumDocumento(conn, numDocumento);
            } else {
                cliente.setTipoDocumento(tipoDocumento);
                cliente.setNombres(nombres.isEmpty() ? cliente.getNombres() : nombres);
                cliente.setFechaNac(nacimiento != null ? nacimiento : cliente.getFechaNac());
                cliente.setUbicacion(direccion.isEmpty() ? cliente.getUbicacion() : direccion);
                cliente.setTelefono(celular.isEmpty() ? cliente.getTelefono() : celular);
                if (!clienteDAO.actualizar(conn, cliente)) {
                    throw new Exception("Error al actualizar datos del cliente.");
                }
            }

            asignarPromocionesPendientes(conn, cliente.getIdCliente());

            if (estadiaExistente == null) {
                if ("OCUPADA".equals(habitacion.getEstado())) {
                    throw new IllegalStateException(
                            "La habitación ya se encuentra ocupada por otra estadía. Refresque la pantalla.");
                }

                Estadia nuevaEstadia = new Estadia();
                nuevaEstadia.setCliente(cliente);
                nuevaEstadia.setHabitacion(habitacion);
                Usuario usuarioObj = new Usuario();
                usuarioObj.setIdUsuario(idUsuario);
                nuevaEstadia.setUsuario(usuarioObj);
                nuevaEstadia.setCheckIn(LocalDateTime.now());
                nuevaEstadia.setEstado("ACTIVA");
                nuevaEstadia.setCodPromocion(codPromocion);

                if (!horaSalidaStr.isEmpty()) {
                    try {
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("H:mm");
                        LocalTime horaSalida = LocalTime.parse(horaSalidaStr.trim(), formatter);
                        LocalDateTime checkOutPrevisto = LocalDateTime.of(LocalDate.now(), horaSalida);
                        if (checkOutPrevisto.isBefore(LocalDateTime.now())) {
                            checkOutPrevisto = checkOutPrevisto.plusDays(1);
                        }
                        nuevaEstadia.setCheckOutPrevisto(checkOutPrevisto);
                        long duracion = Duration.between(nuevaEstadia.getCheckIn(), checkOutPrevisto)
                                .toHours();
                        nuevaEstadia.setDuracionContratada((int) duracion);
                    } catch (DateTimeParseException e) {
                        throw new Exception("Formato de hora de salida inválido.");
                    }
                } else {
                    int duracion = calcularHorasPorPrecio(habitacion.getPrecio());
                    nuevaEstadia.setCheckOutPrevisto(LocalDateTime.now().plusHours(duracion));
                    nuevaEstadia.setDuracionContratada(duracion);
                }

                Long idEstadiaGenerado = estadiaDAO.guardar(conn, nuevaEstadia);
                if (idEstadiaGenerado == -1) {
                    throw new Exception("Error al registrar la estadía en base de datos.");
                }
                nuevaEstadia.setIdEstadia(idEstadiaGenerado);

                new ApuestaMundialDAO().enlazarApuestasPendientes(conn, cliente.getIdCliente(),
                        idEstadiaGenerado);

                CuentaEstadia cuentaObj = new CuentaEstadia(nuevaEstadia);
                cuentaObj.setTotalHabitacion(habitacion.getPrecio());

                if (cuentaEstadiaDAO.guardar(conn, cuentaObj) == -1) {
                    throw new Exception("Error al crear la cuenta de la estadía.");
                }

                if (!habitacionDAO.actualizarEstado(conn, habitacion.getIdHabitacion(), "OCUPADA")) {
                    throw new Exception("Error al actualizar el estado de la habitación.");
                }
            } else {
                estadiaExistente.setCliente(cliente);
                estadiaExistente.setCodPromocion(codPromocion);

                if (!horaSalidaStr.isEmpty()) {
                    try {
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("H:mm");
                        LocalTime horaSalida = LocalTime.parse(horaSalidaStr.trim(), formatter);
                        LocalDateTime checkOutPrevisto = LocalDateTime.of(LocalDate.now(), horaSalida);
                        if (checkOutPrevisto.isBefore(LocalDateTime.now())) {
                            checkOutPrevisto = checkOutPrevisto.plusDays(1);
                        }
                        estadiaExistente.setCheckOutPrevisto(checkOutPrevisto);
                        long duracion = Duration.between(estadiaExistente.getCheckIn(), checkOutPrevisto)
                                .toHours();
                        estadiaExistente.setDuracionContratada((int) duracion);
                    } catch (Exception ignored) {
                    }
                }

                if (!estadiaDAO.actualizar(conn, estadiaExistente)) {
                    throw new Exception("Error al actualizar la estadía.");
                }
            }

            conn.commit();
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public boolean reservarEstadia(Long idHabitacion, Long idUsuario) throws Exception {
        Habitacion habitacion = habitacionDAO.obtenerPorId(idHabitacion);
        if (habitacion == null)
            return false;

        Estadia estadiaExistente = estadiaDAO.obtenerEstadiaActivaPorHabitacion(habitacion.getIdHabitacion());
        if (estadiaExistente != null) {
            throw new Exception("La habitación ya está ocupada.");
        }

        Cliente clienteGenerico = clienteDAO.buscarPorNumDocumento("00000000");
        if (clienteGenerico == null) {
            clienteGenerico = new Cliente("DNI", "00000000", "CLIENTE GENERICO");
            clienteGenerico.setUbicacion("-");
            clienteGenerico.setTelefono("-");
            clienteDAO.guardar(clienteGenerico);
            clienteGenerico = clienteDAO.buscarPorNumDocumento("00000000");
        }

        Estadia nuevaEstadia = new Estadia();
        nuevaEstadia.setCliente(clienteGenerico);
        nuevaEstadia.setHabitacion(habitacion);
        Usuario usuarioObj = new Usuario();
        usuarioObj.setIdUsuario(idUsuario);
        nuevaEstadia.setUsuario(usuarioObj);
        nuevaEstadia.setCheckIn(LocalDateTime.now());
        int duracion = calcularHorasPorPrecio(habitacion.getPrecio());
        nuevaEstadia.setCheckOutPrevisto(LocalDateTime.now().plusHours(duracion));
        nuevaEstadia.setDuracionContratada(duracion);
        nuevaEstadia.setEstado("ACTIVA");

        Long idEstadia = estadiaDAO.guardar(nuevaEstadia);

        if (idEstadia != -1) {
            nuevaEstadia.setIdEstadia(idEstadia);

            CuentaEstadia cuenta = new CuentaEstadia(nuevaEstadia);
            cuenta.setTotalHabitacion(habitacion.getPrecio());
            cuentaEstadiaDAO.guardar(cuenta);

            habitacionDAO.actualizarEstado(habitacion.getIdHabitacion(), "OCUPADA");
            return true;
        }
        return false;
    }

    public boolean finalizarEstadia(Long idHabitacion, String horaSalidaStr) throws Exception {
        Habitacion habitacion = habitacionDAO.obtenerPorId(idHabitacion);
        if (habitacion == null)
            throw new Exception("Habitación no encontrada");

        Estadia estadia = estadiaDAO.obtenerEstadiaActivaPorHabitacion(habitacion.getIdHabitacion());
        if (estadia == null) {
            throw new Exception("No hay estadía activa para finalizar.");
        }

        if (horaSalidaStr == null || horaSalidaStr.trim().isEmpty()) {
            throw new IllegalArgumentException("La hora de salida es OBLIGATORIA para registrar/finalizar.");
        }

        LocalDateTime fechaCheckOut;
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("H:mm");
            LocalTime horaSalida = LocalTime.parse(horaSalidaStr.trim(), formatter);
            fechaCheckOut = LocalDateTime.of(LocalDate.now(), horaSalida);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Formato de hora inválido. Use HH:MM o H:MM (ej. 1:30 o 13:30).");
        }

        CuentaEstadia cuentaVal = cuentaEstadiaDAO.obtenerCuenta(estadia.getIdEstadia());
        if (cuentaVal != null && cuentaVal.getSaldo() < -0.01) {
            throw new Exception("No se puede registrar la salida. Debe cobrar el dinero que falta.");
        }

        estadia.setEstado("FINALIZADA");
        estadia.setCheckOut(fechaCheckOut);
        estadiaDAO.actualizar(estadia);

        CuentaEstadia cuenta = cuentaEstadiaDAO.obtenerCuenta(estadia.getIdEstadia());
        if (cuenta != null) {
            cuenta.setEstadoPago("PAGADO");
            cuentaEstadiaDAO.actualizar(cuenta);
            transaccionPagoDAO.actualizarEstadoPorCuenta(cuenta.getIdCuenta(), "COMPLETADO");
        }

        habitacionDAO.actualizarEstado(habitacion.getIdHabitacion(), "DISPONIBLE");
        return true;
    }

    public void eliminarEstadia(Long idHabitacion) throws Exception {
        Habitacion habitacion = habitacionDAO.obtenerPorId(idHabitacion);
        if (habitacion == null)
            throw new Exception("Habitación no encontrada");

        Estadia estadia = estadiaDAO.obtenerEstadiaActivaPorHabitacion(habitacion.getIdHabitacion());
        if (estadia != null) {
            estadia.setEstado("CANCELADA");
            estadiaDAO.actualizar(estadia);

            habitacionDAO.actualizarEstado(habitacion.getIdHabitacion(), "DISPONIBLE");

            CuentaEstadia cuenta = cuentaEstadiaDAO.obtenerCuenta(estadia.getIdEstadia());
            if (cuenta != null) {
                cuenta.setEstadoPago("CANCELADO");
                cuentaEstadiaDAO.actualizar(cuenta);

                ConsumoDAO consumoDAO = new ConsumoDAO();
                consumoDAO.anularPorCuenta(cuenta.getIdCuenta());
                transaccionPagoDAO.actualizarEstadoPorCuenta(cuenta.getIdCuenta(), "CANCELADO");
            }
        } else {
            throw new Exception("No hay estadía activa para cancelar.");
        }
    }

    private void asignarPromocionesPendientes(Connection conn, Long idCliente) {
        try {
            List<Promocion> activas = promocionDAO.listarVigentes(conn);
            for (Promocion p : activas) {
                ClientePromocion cpExistente = clientePromocionDAO.buscar(conn, idCliente, p.getIdPromocion());
                if (cpExistente == null) {
                    ClientePromocion nuevoCp = new ClientePromocion();
                    nuevoCp.setIdCliente(idCliente);
                    nuevoCp.setIdPromocion(p.getIdPromocion());
                    nuevoCp.setEstado("pendiente");
                    clientePromocionDAO.guardar(conn, nuevoCp);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int calcularHorasPorPrecio(double precio) {
        if (precio == 35.0)
            return 12;
        if (precio == 30.0 || precio == 25.0)
            return 6;
        return 3;
    }

    public boolean cambiarHabitacion(Long idHabitacionActual, String numeroNuevaHabitacion) throws Exception {
        Habitacion habitacionActual = habitacionDAO.obtenerPorId(idHabitacionActual);
        if (habitacionActual == null) {
            throw new Exception("La habitación actual no existe.");
        }

        Habitacion nuevaHabitacion = habitacionDAO.buscarPorNumero(numeroNuevaHabitacion);
        if (nuevaHabitacion == null) {
            throw new Exception("La habitación " + numeroNuevaHabitacion + " no existe.");
        }

        if ("OCUPADA".equals(nuevaHabitacion.getEstado())) {
            throw new Exception("La habitación " + numeroNuevaHabitacion + " ya se encuentra ocupada.");
        }

        Estadia estadiaActiva = estadiaDAO.obtenerEstadiaActivaPorHabitacion(idHabitacionActual);
        if (estadiaActiva == null) {
            throw new Exception("No hay una estadía activa en la habitación actual.");
        }

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            estadiaActiva.setHabitacion(nuevaHabitacion);
            estadiaActiva.setCheckIn(LocalDateTime.now());

            int nuevaDuracion = calcularHorasPorPrecio(nuevaHabitacion.getPrecio());
            estadiaActiva.setDuracionContratada(nuevaDuracion);
            estadiaActiva.setCheckOutPrevisto(LocalDateTime.now().plusHours(nuevaDuracion));

            if (!estadiaDAO.actualizar(conn, estadiaActiva)) {
                throw new Exception("Error al actualizar la estadía en la base de datos.");
            }

            CuentaEstadia cuenta = cuentaEstadiaDAO.obtenerCuenta(conn, estadiaActiva.getIdEstadia());
            if (cuenta != null) {
                cuenta.setTotalHabitacion(nuevaHabitacion.getPrecio());
                if (!cuentaEstadiaDAO.actualizar(conn, cuenta)) {
                    throw new Exception("Error al actualizar la cuenta en la base de datos.");
                }
            }

            if (!habitacionDAO.actualizarEstado(conn, idHabitacionActual, "DISPONIBLE")) {
                throw new Exception("Error al liberar la habitación anterior.");
            }

            if (!habitacionDAO.actualizarEstado(conn, nuevaHabitacion.getIdHabitacion(), "OCUPADA")) {
                throw new Exception("Error al ocupar la nueva habitación.");
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private HabitacionDTO mapearHabitacionADTO(Habitacion h) {
        if (h == null)
            return null;
        return new HabitacionDTO(
                h.getIdHabitacion(), h.getNumero(), h.getEstado(),
                h.getPrecio(), h.getTipo());
    }

    private ClienteDTO mapearClienteADTO(Cliente c) {
        if (c == null)
            return null;
        return new ClienteDTO(
                c.getIdCliente(), c.getTipoDocumento(), c.getNumDocumento(), c.getNombres(),
                c.getFechaNac(), c.getUbicacion(), c.getTelefono());
    }

    private EstadiaDTO mapearEstadiaADTO(Estadia e) {
        if (e == null)
            return null;
        return new EstadiaDTO(
                e.getIdEstadia(), e.getEstado(), e.getCheckIn(),
                e.getCheckOutPrevisto(), e.getDuracionContratada(), e.getCodPromocion(),
                mapearClienteADTO(e.getCliente()), mapearHabitacionADTO(e.getHabitacion()));
    }
}
