package modelo.entidad;

public class Producto {
    private Long idProducto;
    private String codigo;
    private String nombre;
    private Double precioUni;
    private Integer stock;
    private String categoria;
    private Boolean activo;

    public Producto() {
        this.activo = true;
        this.stock = 0;
    }

    public Producto(String codigo, String nombre, Double precioUni, String categoria) {
        this();
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioUni = precioUni;
        this.categoria = categoria;
    }

    public Long getIdProducto() { return idProducto; }
    public void setIdProducto(Long idProducto) { this.idProducto = idProducto; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Double getPrecioUni() { return precioUni; }
    public void setPrecioUni(Double precioUni) { this.precioUni = precioUni; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return "Producto{" +
                "codigo='" + codigo + '\'' +
                ", nombre='" + nombre + '\'' +
                ", precio=" + precioUni +
                ", stock=" + stock +
                '}';
    }
}
