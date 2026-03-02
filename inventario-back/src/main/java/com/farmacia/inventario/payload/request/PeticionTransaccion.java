package com.farmacia.inventario.payload.request;

import com.farmacia.inventario.model.TipoTransaccion;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PeticionTransaccion {
    @NotNull
    private Long productoId;

    @NotNull
    @Min(1)
    private Integer cantidad;

    @NotNull
    private TipoTransaccion tipo;

    private String justificacion;
}
