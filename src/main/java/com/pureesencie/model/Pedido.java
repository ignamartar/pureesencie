package com.pureesencie.model;

import static com.pureesencie.model.EstadoPedido.CANCELADO;
import static com.pureesencie.model.EstadoPedido.ENTREGADO;
import static com.pureesencie.model.EstadoPedido.ENVIADO;
import static com.pureesencie.model.EstadoPedido.EN_PREPARACION;
import static com.pureesencie.model.EstadoPedido.LISTO_PARA_RETIRAR;
import static com.pureesencie.model.EstadoPedido.PAGADO;
import static com.pureesencie.model.EstadoPedido.PAGO_INFORMADO;
import static com.pureesencie.model.EstadoPedido.PENDIENTE_PAGO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

import com.pureesencie.exception.OperacionNoPermitidaException;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 36)
    private String codigo;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoPedido estado;

    // ===== Cliente =====
    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(nullable = false, length = 80)
    private String apellido;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(nullable = false, length = 30)
    private String telefono;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    // ===== Entrega =====
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoEntrega entrega;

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

    // ===== Pago y totales =====
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MedioPago medioPago;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal costoEnvio;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(length = 500)
    private String notaCliente;

    @Column(length = 60)
    private String comprobante;

    private LocalDateTime comprobanteFecha;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<PedidoItem> items = new ArrayList<>();

    protected Pedido() {
    }

    public static Pedido nuevo() {
        Pedido pedido = new Pedido();
        pedido.codigo = UUID.randomUUID().toString();
        pedido.fecha = LocalDateTime.now();
        pedido.estado = EstadoPedido.PENDIENTE_PAGO;
        return pedido;
    }

    // ===== Comportamiento =====

    public void setCliente(String nombre, String apellido, String email, String telefono) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.telefono = telefono;
    }

    public void vincularCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public void entregarPorRetiro() {
        this.entrega = TipoEntrega.RETIRO;
        this.calle = null;
        this.numeroPuerta = null;
        this.apartamento = null;
        this.localidad = null;
        this.departamento = null;
        this.indicaciones = null;
    }

    public void entregarPorEnvio(String calle, String numeroPuerta, String apartamento,
            String localidad, String departamento, String indicaciones) {
        this.entrega = TipoEntrega.ENVIO;
        this.calle = calle;
        this.numeroPuerta = numeroPuerta;
        this.apartamento = apartamento;
        this.localidad = localidad;
        this.departamento = departamento;
        this.indicaciones = indicaciones;
    }

    public void agregarItem(PedidoItem item) {
        item.setPedido(this);
        items.add(item);
    }

    public void calcularTotales(BigDecimal subtotal, BigDecimal costoEnvio) {
        this.subtotal = subtotal;
        this.costoEnvio = costoEnvio;
        this.total = subtotal.add(costoEnvio);
    }

    public boolean esEnvio() {
        return entrega == TipoEntrega.ENVIO;
    }

    public boolean pagaEnEfectivo() {
        return medioPago == MedioPago.EFECTIVO;
    }

    public boolean esperaTransferencia() {
        return medioPago == MedioPago.TRANSFERENCIA && estado == EstadoPedido.PENDIENTE_PAGO;
    }

    public boolean pagoInformado() {
        return estado == EstadoPedido.PAGO_INFORMADO;
    }

    public void informarPago(String archivoComprobante) {
        if (!esperaTransferencia()) {
            throw new OperacionNoPermitidaException("Este pedido ya no está esperando un pago");
        }
        this.comprobante = archivoComprobante;
        this.comprobanteFecha = LocalDateTime.now();
        this.estado = EstadoPedido.PAGO_INFORMADO;
    }

    public List<EstadoPedido> siguientesEstados() {
        return switch (estado) {
            case PENDIENTE_PAGO -> pagaEnEfectivo()
                    ? List.of(EN_PREPARACION, CANCELADO)
                    : List.of(PAGADO, CANCELADO);
            case PAGO_INFORMADO -> List.of(PAGADO, PENDIENTE_PAGO, CANCELADO);
            case PAGADO -> List.of(EN_PREPARACION, CANCELADO);
            case EN_PREPARACION -> List.of(esEnvio() ? ENVIADO : LISTO_PARA_RETIRAR, CANCELADO);
            case LISTO_PARA_RETIRAR, ENVIADO -> List.of(ENTREGADO);
            case ENTREGADO, CANCELADO -> List.of();
        };
    }

    public List<EstadoPedido> estadosPosibles() {
        return Arrays.stream(EstadoPedido.values())
                .filter(e -> e != estado)
                .filter(e -> e != PAGO_INFORMADO || (!pagaEnEfectivo() && comprobante != null))
                .filter(e -> e != ENVIADO || esEnvio())
                .filter(e -> e != LISTO_PARA_RETIRAR || !esEnvio())
                .toList();
    }

    public EstadoPedido estadoSugerido() {
        List<EstadoPedido> siguientes = siguientesEstados();
        return siguientes.isEmpty() ? null : siguientes.get(0);
    }

    public boolean estaCobrado() {
        if (pagaEnEfectivo()) {
            return estado == ENTREGADO;
        }
        return EnumSet.of(PAGADO, EN_PREPARACION, LISTO_PARA_RETIRAR, ENVIADO, ENTREGADO).contains(estado);
    }

    public void cambiarEstado(EstadoPedido nuevo) {
        if (!estadosPosibles().contains(nuevo)) {
            throw new OperacionNoPermitidaException(
                    "No se puede pasar de \"" + estado.getEtiqueta() + "\" a \"" + nuevo.getEtiqueta() + "\"");
        }
        this.estado = nuevo;
    }

    public String getWhatsappLink() {
        String digitos = telefono.replaceAll("\\D", "");
        if (digitos.startsWith("0")) {
            digitos = "598" + digitos.substring(1);
        } else if (!digitos.startsWith("598")) {
            digitos = "598" + digitos;
        }
        return "https://wa.me/" + digitos;
    }

    public String getNombreComprobante() {
        String extension = comprobante.substring(comprobante.lastIndexOf('.'));
        return "comprobante-pedido-" + id + extension;
    }

    public String getDireccion() {
        if (!esEnvio()) {
            return null;
        }
        String direccion = calle + " " + numeroPuerta;
        if (apartamento != null) {
            direccion += ", apto. " + apartamento;
        }
        return direccion + " — " + localidad + ", " + departamento;
    }

    // ===== Getters y setters simples =====

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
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

    public String getTelefono() {
        return telefono;
    }

    public TipoEntrega getEntrega() {
        return entrega;
    }

    public String getIndicaciones() {
        return indicaciones;
    }

    public MedioPago getMedioPago() {
        return medioPago;
    }

    public void setMedioPago(MedioPago medioPago) {
        this.medioPago = medioPago;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getCostoEnvio() {
        return costoEnvio;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getNotaCliente() {
        return notaCliente;
    }

    public void setNotaCliente(String notaCliente) {
        this.notaCliente = notaCliente;
    }

    public List<PedidoItem> getItems() {
        return items;
    }

    public String getComprobante() {
        return comprobante;
    }

    public LocalDateTime getComprobanteFecha() {
        return comprobanteFecha;
    }

    public Cliente getCliente() {
        return cliente;
    }
}