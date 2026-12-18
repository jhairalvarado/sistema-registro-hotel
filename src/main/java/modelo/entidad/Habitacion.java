package modelo.entidad;

public class Habitacion {
    private Long idHabitacion;
    private String numero;
    private String tipo;
    private Double precio;
    private Integer piso;
    private String estado;

    public Habitacion() {
        this.estado = "DISPONIBLE";
    }

    public Habitacion(String numero, String tipo, Double precio, Integer piso) {
        this.numero = numero;
        this.tipo = tipo;
        this.precio = precio;
        this.piso = piso;
        this.estado = "DISPONIBLE";
    }

    public Habitacion(Long id, String numero, String tipo, Double precio, Integer piso, String estado) {
        this.idHabitacion = id;
        this.numero = numero;
        this.tipo = tipo;
        this.precio = precio;
        this.piso = piso;
        this.estado = estado;
    }

    public Long getIdHabitacion() {
        return idHabitacion;
    }

    public void setIdHabitacion(Long idHabitacion) {
        this.idHabitacion = idHabitacion;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Double getPrecio() {
        return precio;
    }

    public void setPrecio(Double precio) {
        this.precio = precio;
    }

    public Integer getPiso() {
        return piso;
    }

    public void setPiso(Integer piso) {
        this.piso = piso;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "Habitacion{" +
                "numero='" + numero + '\'' +
                ", tipo='" + tipo + '\'' +
                ", precio=" + precio +
                ", estado='" + estado + '\'' +
                '}';
    }
}
