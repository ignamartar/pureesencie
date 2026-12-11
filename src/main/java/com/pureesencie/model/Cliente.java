package com.pureesencie.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(nullable = false, length = 60)
    private String apellido;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false, length = 60)
    private String contrasenia;

    @Column(nullable = false)
    private boolean verificado = false;

    @Column(length = 64, unique = true)
    private String verificacionHash;

    private LocalDateTime verificacionExpiraEn;

    @Column(length = 64, unique = true)
    private String recuperacionHash;

    private LocalDateTime recuperacionExpiraEn;

    @Column(nullable = false)
    private LocalDateTime fechaRegistro;

    @Column(length = 20)
    private String telefono;

    // ===== Dirección (opcional) =====
    @Column(length = 120)
    private String calle;

    @Column(length = 20)
    private String numeroPuerta;

    @Column(length = 30)
    private String apartamento;

    @Column(length = 80)
    private String localidad;

    @Column(length = 40)
    private String departamento;

    @Column(length = 300)
    private String indicaciones;

    protected Cliente() {
    }

    public Cliente(String nombre, String apellido, String email, String contraseniaHash) {
        actualizarRegistro(nombre, apellido, contraseniaHash);
        this.email = email.trim().toLowerCase();
        this.fechaRegistro = LocalDateTime.now();
    }

    // ===== Comportamiento =====

    /** Si se registra de nuevo sin haber verificado, se actualizan sus datos */
    public void actualizarRegistro(String nombre, String apellido, String contraseniaHash) {
        this.nombre = nombre.trim();
        this.apellido = apellido.trim();
        this.contrasenia = contraseniaHash;
    }

    public void nuevaVerificacion(String hash, LocalDateTime expiraEn) {
        this.verificacionHash = hash;
        this.verificacionExpiraEn = expiraEn;
    }

    public boolean verificacionVigente() {
        return verificacionExpiraEn != null && verificacionExpiraEn.isAfter(LocalDateTime.now());
    }

    public void marcarVerificado() {
        this.verificado = true;
        this.verificacionHash = null;
        this.verificacionExpiraEn = null;
    }

    public void actualizarDatos(String nombre, String apellido, String telefono) {
        this.nombre = nombre.trim();
        this.apellido = apellido.trim();
        this.telefono = limpiar(telefono);
    }

    public void actualizarDireccion(String calle, String numeroPuerta, String apartamento,
            String localidad, String departamento, String indicaciones) {
        this.calle = limpiar(calle);
        this.numeroPuerta = limpiar(numeroPuerta);
        this.apartamento = limpiar(apartamento);
        this.localidad = limpiar(localidad);
        this.departamento = limpiar(departamento);
        this.indicaciones = limpiar(indicaciones);
    }

    public void cambiarContrasenia(String contraseniaHash) {
        this.contrasenia = contraseniaHash;
    }

    public void nuevaRecuperacion(String hash, LocalDateTime expiraEn) {
        this.recuperacionHash = hash;
        this.recuperacionExpiraEn = expiraEn;
    }

    public boolean recuperacionVigente() {
        return recuperacionExpiraEn != null && recuperacionExpiraEn.isAfter(LocalDateTime.now());
    }

    /**
     * Usó el link del mail: nueva contraseña y, de paso, el mail queda confirmado
     */
    public void restablecerContrasenia(String contraseniaHash) {
        this.contrasenia = contraseniaHash;
        this.recuperacionHash = null;
        this.recuperacionExpiraEn = null;
        marcarVerificado();
    }

    public boolean tieneDireccion() {
        return calle != null;
    }

    private static String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getEmail() {
        return email;
    }

    public String getContrasenia() {
        return contrasenia;
    }

    public boolean isVerificado() {
        return verificado;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCalle() {
        return calle;
    }

    public String getNumeroPuerta() {
        return numeroPuerta;
    }

    public String getApartamento() {
        return apartamento;
    }

    public String getLocalidad() {
        return localidad;
    }

    public String getDepartamento() {
        return departamento;
    }

    public String getIndicaciones() {
        return indicaciones;
    }

}