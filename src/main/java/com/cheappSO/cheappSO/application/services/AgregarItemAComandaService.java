package com.cheappSO.cheappSO.application.services;

import com.cheappSO.cheappSO.application.ports.out.ComandaRepository;
import com.cheappSO.cheappSO.application.ports.out.EventPublisher;
import com.cheappSO.cheappSO.domain.events.ItemAgregado;
import com.cheappSO.cheappSO.domain.model.Comanda;
import com.cheappSO.cheappSO.domain.model.ItemComanda;

import java.util.Optional;

public class AgregarItemAComandaService {
    private final ComandaRepository repository;
    private final EventPublisher publisher;

    public AgregarItemAComandaService(ComandaRepository repository, EventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    public Optional<ItemComanda> agregar(String comandaId, ItemComanda item) {
        Optional<Comanda> oc = repository.findById(comandaId);
        if (!oc.isPresent()) return Optional.empty();
        Comanda comanda = oc.get();
        comanda.agregarItem(item);
        repository.save(comanda);
        publisher.publish(new ItemAgregado(comanda.getId(), item.getId(), item.getProductoId(), item.getNombre(), item.getCantidad(), item.getDestino()));
        return Optional.of(item);
    }
}
