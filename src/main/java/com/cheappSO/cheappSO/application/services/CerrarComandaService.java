package com.cheappSO.cheappSO.application.services;

import com.cheappSO.cheappSO.application.ports.out.ComandaRepository;
import com.cheappSO.cheappSO.application.ports.out.EventPublisher;
import com.cheappSO.cheappSO.domain.events.ComandaCerrada;
import com.cheappSO.cheappSO.domain.model.Comanda;

import java.util.Optional;

public class CerrarComandaService {
    private final ComandaRepository repository;
    private final EventPublisher publisher;

    public CerrarComandaService(ComandaRepository repository, EventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    public boolean cerrar(String comandaId) {
        Optional<Comanda> oc = repository.findById(comandaId);
        if (!oc.isPresent()) return false;
        Comanda comanda = oc.get();
        comanda.cerrar();
        repository.save(comanda);
        publisher.publish(new ComandaCerrada(comandaId));
        return true;
    }
}
