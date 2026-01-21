package com.cheappSO.cheappSO.domain.events;

import java.time.Instant;
import java.util.List;

public class ComandaCreada {
    public final String comandaId;
    public final String mesaId;
    public final String garzonId;
    public final Instant creadoEn;
    public final List<String> itemIds;

    public ComandaCreada(String comandaId, String mesaId, String garzonId, Instant creadoEn, List<String> itemIds) {
        this.comandaId = comandaId;
        this.mesaId = mesaId;
        this.garzonId = garzonId;
        this.creadoEn = creadoEn;
        this.itemIds = itemIds;
    }
}
