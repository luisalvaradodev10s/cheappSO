package com.cheappSO.cheappSO.domain.model;

import java.util.Objects;
import java.util.UUID;

public class ItemComanda {
    private final String id;
    private final String productoId;
    private final String nombre;
    private int cantidad;
    private EstadoItem estado;
    private final DestinoPreparacion destino;

    public ItemComanda(String productoId, String nombre, int cantidad, DestinoPreparacion destino) {
        this.id = UUID.randomUUID().toString();
        this.productoId = productoId;
        this.nombre = nombre;
        this.cantidad = cantidad;
        this.estado = EstadoItem.PENDIENTE;
        this.destino = destino;
    }

    // ...existing code...

    public String getId() {
        return id;
    }

    public String getProductoId() {
        return productoId;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public EstadoItem getEstado() {
        return estado;
    }

    public void setEstado(EstadoItem estado) {
        this.estado = estado;
    }

    public DestinoPreparacion getDestino() {
        return destino;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ItemComanda)) return false;
        ItemComanda that = (ItemComanda) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
