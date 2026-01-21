package com.cheappSO.cheappSO.domain.events;

import com.cheappSO.cheappSO.domain.model.DestinoPreparacion;

public class ItemAgregado {
    public final String comandaId;
    public final String itemId;
    public final String productoId;
    public final String nombre;
    public final int cantidad;
    public final DestinoPreparacion destino;

    public ItemAgregado(String comandaId, String itemId, String productoId, String nombre, int cantidad, DestinoPreparacion destino) {
        this.comandaId = comandaId;
        this.itemId = itemId;
        this.productoId = productoId;
        this.nombre = nombre;
        this.cantidad = cantidad;
        this.destino = destino;
    }
}
