package modelo.dto;

public class ClienteVerificadoDTO {
    private ClienteDTO cliente;
    private int visitasFinalizadas;
    private boolean existe;

    private boolean esClientePreExistente;

    private boolean haRecibidoDescuento5Soles;
    private boolean tieneDescuentoPendiente;

    public ClienteVerificadoDTO(ClienteDTO cliente, int visitasFinalizadas, boolean existe) {
        this(cliente, visitasFinalizadas, existe, false, false, false);
    }

    public ClienteVerificadoDTO(ClienteDTO cliente, int visitasFinalizadas, boolean existe, boolean esClientePreExistente) {
        this(cliente, visitasFinalizadas, existe, esClientePreExistente, false, false);
    }

    public ClienteVerificadoDTO(ClienteDTO cliente, int visitasFinalizadas, boolean existe, boolean esClientePreExistente, boolean haRecibidoDescuento5Soles) {
        this(cliente, visitasFinalizadas, existe, esClientePreExistente, haRecibidoDescuento5Soles, false);
    }

    public ClienteVerificadoDTO(ClienteDTO cliente, int visitasFinalizadas, boolean existe, boolean esClientePreExistente, boolean haRecibidoDescuento5Soles, boolean tieneDescuentoPendiente) {
        this.cliente = cliente;
        this.visitasFinalizadas = visitasFinalizadas;
        this.existe = existe;
        this.esClientePreExistente = esClientePreExistente;
        this.haRecibidoDescuento5Soles = haRecibidoDescuento5Soles;
        this.tieneDescuentoPendiente = tieneDescuentoPendiente;
    }

    public ClienteDTO getCliente() {
        return cliente;
    }

    public int getVisitasFinalizadas() {
        return visitasFinalizadas;
    }

    public boolean isExiste() {
        return existe;
    }

    public boolean isEsClientePreExistente() {
        return esClientePreExistente;
    }

    public boolean isHaRecibidoDescuento5Soles() {
        return haRecibidoDescuento5Soles;
    }

    public boolean isTieneDescuentoPendiente() {
        return tieneDescuentoPendiente;
    }
}
