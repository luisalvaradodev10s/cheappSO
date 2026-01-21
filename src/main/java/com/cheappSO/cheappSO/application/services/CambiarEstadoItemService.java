package com.cheappSO.cheappSO.application.services;

import com.cheappSO.cheappSO.application.ports.out.ComandaRepository;
import com.cheappSO.cheappSO.application.ports.out.EventPublisher;
import com.cheappSO.cheappSO.domain.events.ItemEstadoCambiado;
import com.cheappSO.cheappSO.domain.model.Comanda;
import com.cheappSO.cheappSO.domain.model.EstadoItem;

import java.util.Optional;

public class CambiarEstadoItemService {
    private final ComandaRepository repository;
    private final EventPublisher publisher;

    public CambiarEstadoItemService(ComandaRepository repository, EventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    public boolean cambiar(String comandaId, String itemId, EstadoItem nuevoEstado) {
        Optional<Comanda> oc = repository.findById(comandaId);
        if (!oc.isPresent()) return false;
        Comanda comanda = oc.get();
        comanda.cambiarEstadoItem(itemId, nuevoEstado);
        repository.save(comanda);
        publisher.publish(new ItemEstadoCambiado(comandaId, itemId, nuevoEstado));
        return true;
    }
}
