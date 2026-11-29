// package com.modepsa.modepsa_api.models;

// import java.util.ArrayList;

// import com.fasterxml.jackson.annotation.JsonIgnore;

// import jakarta.persistence.Column;
// import jakarta.persistence.Entity;
// import jakarta.persistence.EnumType;
// import jakarta.persistence.Enumerated;
// import jakarta.persistence.FetchType;
// import jakarta.persistence.GeneratedValue;
// import jakarta.persistence.GenerationType;
// import jakarta.persistence.OneToMany;
// import jakarta.persistence.Table;
// import jakarta.persistence.UniqueConstraint;

// @Entity
// @Table(name = "sucursal", uniqueConstraints = @UniqueConstraint(name = "uk_sucursal_codigo", columnNames = "codigo"))
// public class Sucursal {
//     @Id
//     @GeneratedValue(strategy = GenerationType.IDENTITY)
//     private Long id;

//     @Column(nullable = false, length = 20)
//     private String codigo;

//     @Column(nullable = false, length = 100)
//     private String nombre;

//     @Column(length = 200)
//     private String direccion;

//     @Enumerated(EnumType.STRING)
//     @Column(nullable = false, length = 20)
//     private Estado estado = Estado.ACTIVO;

//     @OneToMany(mappedBy = "sucursal", fetch = FetchType.LAZY)
//     @JsonIgnore
//     private List<Usuario> usuarios = new ArrayList<>();

//     @OneToMany(mappedBy = "sucursal", fetch = FetchType.LAZY)
//     @JsonIgnore
//     private List<Inventario> inventarios = new ArrayList<>();

//     @OneToMany(mappedBy = "sucursal", fetch = FetchType.LAZY)
//     @JsonIgnore
//     private List<Venta> ventas = new ArrayList<>();
// }
