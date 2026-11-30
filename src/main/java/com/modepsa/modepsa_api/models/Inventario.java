package com.modepsa.modepsa_api.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;


@Entity
@Table(name = "inventario", uniqueConstraints = @UniqueConstraint(name = "uk_inventario_sucursal_articulo", columnNames = {"sucursal_id", "articulo_id"}))
public class Inventario {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sucursal_id", nullable = false)
    private Sucursal sucursal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "articulo_id", nullable = false)
    private Articulo articulo;

    @Column(name = "stock_fisico", nullable = false, precision = 14, scale = 3)
    private BigDecimal stockFisico = BigDecimal.ZERO;

    @Column(name = "stock_reservado", nullable = false, precision = 14, scale = 3)
    private BigDecimal stockReservado = BigDecimal.ZERO;

    @Column(name = "stock_minimo", nullable = false, precision = 14, scale = 3)
    private BigDecimal stockMinimo = BigDecimal.ZERO;

    @Version
    private Long version;

    // @OneToMany(mappedBy = "inventario", fetch = FetchType.LAZY)
    // @JsonIgnore
    // private List<MovimientoInventario> movimientos = new ArrayList<>();


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Sucursal getSucursal() { return sucursal; }
    public void setSucursal(Sucursal sucursal) { this.sucursal = sucursal; }
    public Articulo getArticulo() { return articulo; }
    public void setArticulo(Articulo articulo) { this.articulo = articulo; }
    public BigDecimal getStockFisico() { return stockFisico; }
    public void setStockFisico(BigDecimal stockFisico) { this.stockFisico = stockFisico; }
    public BigDecimal getStockReservado() { return stockReservado; }
    public void setStockReservado(BigDecimal stockReservado) { this.stockReservado = stockReservado; }
    public BigDecimal getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(BigDecimal stockMinimo) { this.stockMinimo = stockMinimo; }
    public Long getVersion() { return version; }
}
