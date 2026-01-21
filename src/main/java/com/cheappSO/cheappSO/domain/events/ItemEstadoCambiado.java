package com.cheappSO.cheappSO.domain.events;

import com.cheappSO.cheappSO.domain.model.EstadoItem;

public class ItemEstadoCambiado {
    public final String comandaId;
    public final String itemId;
    public final EstadoItem nuevoEstado;

    public ItemEstadoCambiado(String comandaId, String itemId, EstadoItem nuevoEstado) {
        this.comandaId = comandaId;
        this.itemId = itemId;
        this.nuevoEstado = nuevoEstado;
    }
}
