package com.cheappSO.cheappSO.domain.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Comanda {
    private final String id;
    private final String mesaId;
    private final String creadoPorGarzonId;
    private final Instant creadoEn;
    private boolean cerrada;
    private final List<ItemComanda> items = new ArrayList<>();

    public Comanda(String mesaId, String creadoPorGarzonId) {
        this.id = UUID.randomUUID().toString();
        this.mesaId = mesaId;
        this.creadoPorGarzonId = creadoPorGarzonId;
        this.creadoEn = Instant.now();
        this.cerrada = false;
    }

    // ...existing code...

    public String getId() {
        return id;
    }

    public String getMesaId() {
        return mesaId;
    }

    public String getCreadoPorGarzonId() {
        return creadoPorGarzonId;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }

    public boolean isCerrada() {
        return cerrada;
    }

    public List<ItemComanda> getItems() {
        return items;
    }

    public void agregarItem(ItemComanda item) {
        this.items.add(item);
    }

    public void cambiarEstadoItem(String itemId, EstadoItem nuevoEstado) {
        this.items.stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .ifPresent(i -> i.setEstado(nuevoEstado));
    }

    public void cerrar() {
        this.cerrada = true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Comanda)) return false;
        Comanda comanda = (Comanda) o;
        return Objects.equals(id, comanda.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
