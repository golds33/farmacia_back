package com.farmacia.inventario.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "transacciones_inventario")
@Data
@NoArgsConstructor
public class TransaccionInventario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false, name = "cantidad")
    private Integer cantidad; // positivo para ENTRADA, negativo para SALIDA

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "tipo")
    private TipoTransaccion tipo;

    @Column(name = "justificacion")
    private String justificacion;

    @Column(name = "fecha_transaccion")
    private LocalDateTime fechaTransaccion;

    @PrePersist
    protected void onCreate() {
        fechaTransaccion = LocalDateTime.now();
    }
}
