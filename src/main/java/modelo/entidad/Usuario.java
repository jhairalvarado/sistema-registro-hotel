package modelo.entidad;

import java.time.LocalDateTime;

public class Usuario {
    private Long idUsuario;
    private String username;
    private String password;
    private String nombres;
    private String rol;
    private LocalDateTime fechaCreacion;
    private LocalDateTime ultimoAcceso;
    private Boolean activo;

    public Usuario() {
        this.fechaCreacion = LocalDateTime.now();
        this.activo = true;
    }

    public Usuario(Long idUsuario) {
        this();
        this.idUsuario = idUsuario;
    }

    public Usuario(String username, String password, String nombres, String rol) {
        this();
        this.username = username;
        this.password = password;
        this.nombres = nombres;
        this.rol = rol;
    }

    public Usuario(Long idUsuario, String username) {
        this();
        this.idUsuario = idUsuario;
        this.username = username;
    }

    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getRol() { return rol; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getUltimoAcceso() { return ultimoAcceso; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return "Usuario{" +
                "username='" + username + '\'' +
                ", nombres='" + nombres + '\'' +
                ", rol='" + rol + '\'' +
                '}';
    }
}
