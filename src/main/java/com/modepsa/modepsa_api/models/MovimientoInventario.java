package com.modepsa.modepsa_api.models;
import java.math.BigDecimal;
import java.time.Instant;

import com.modepsa.modepsa_api.models.enums.TipoMovimientoInventario;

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
import jakarta.persistence.Table;

@Entity
@Table(name = "movimiento_inventario")
public class MovimientoInventario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inventario_id", nullable = false)
    private Inventario inventario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoMovimientoInventario tipo;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal cantidad;

    @Column(name = "stock_fisico_anterior", nullable = false, precision = 14, scale = 3)
    private BigDecimal stockFisicoAnterior;

    @Column(name = "stock_fisico_nuevo", nullable = false, precision = 14, scale = 3)
    private BigDecimal stockFisicoNuevo;

    @Column(name = "stock_reservado_anterior", nullable = false, precision = 14, scale = 3)
    private BigDecimal stockReservadoAnterior;

    @Column(name = "stock_reservado_nuevo", nullable = false, precision = 14, scale = 3)
    private BigDecimal stockReservadoNuevo;

    @Column(length = 250)
    private String motivo;

    @Column(name = "fecha_hora", nullable = false)
    private Instant fechaHora = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    public Long getId() { return id; }
    public Inventario getInventario() { return inventario; }
    public void setInventario(Inventario inventario) { this.inventario = inventario; }
    public TipoMovimientoInventario getTipo() { return tipo; }
    public void setTipo(TipoMovimientoInventario tipo) { this.tipo = tipo; }
    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }
    public BigDecimal getStockFisicoAnterior() { return stockFisicoAnterior; }
    public void setStockFisicoAnterior(BigDecimal value) { this.stockFisicoAnterior = value; }
    public BigDecimal getStockFisicoNuevo() { return stockFisicoNuevo; }
    public void setStockFisicoNuevo(BigDecimal value) { this.stockFisicoNuevo = value; }
    public BigDecimal getStockReservadoAnterior() { return stockReservadoAnterior; }
    public void setStockReservadoAnterior(BigDecimal value) { this.stockReservadoAnterior = value; }
    public BigDecimal getStockReservadoNuevo() { return stockReservadoNuevo; }
    public void setStockReservadoNuevo(BigDecimal value) { this.stockReservadoNuevo = value; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public Instant getFechaHora() { return fechaHora; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}
