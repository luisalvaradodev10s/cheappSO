package com.cheappSO.cheappSO.application.services;

import com.cheappSO.cheappSO.application.ports.out.ComandaRepository;
import com.cheappSO.cheappSO.application.ports.out.EventPublisher;
import com.cheappSO.cheappSO.domain.events.ComandaCreada;
import com.cheappSO.cheappSO.domain.model.Comanda;
import com.cheappSO.cheappSO.domain.model.ItemComanda;

import java.util.List;
import java.util.stream.Collectors;

public class CrearComandaService {
    private final ComandaRepository repository;
    private final EventPublisher publisher;

    public CrearComandaService(ComandaRepository repository, EventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    public Comanda crear(String mesaId, String garzonId, List<ItemComanda> items) {
        Comanda comanda = new Comanda(mesaId, garzonId);
        if (items != null) {
            items.forEach(comanda::agregarItem);
        }
        repository.save(comanda);

        List<String> itemIds = comanda.getItems().stream().map(ItemComanda::getId).collect(Collectors.toList());
        publisher.publish(new ComandaCreada(comanda.getId(), mesaId, garzonId, comanda.getCreadoEn(), itemIds));
        return comanda;
    }
}
