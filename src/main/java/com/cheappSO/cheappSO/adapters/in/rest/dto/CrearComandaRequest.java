package com.cheappSO.cheappSO.adapters.in.rest.dto;

import java.util.List;

public class CrearComandaRequest {
    public String mesaId;
    public String garzonId;
    public List<ItemRequest> items;

    public static class ItemRequest {
        public String productoId;
        public String nombre;
        public int cantidad;
        public String destino; // COCINA or BARRA
    }
}
