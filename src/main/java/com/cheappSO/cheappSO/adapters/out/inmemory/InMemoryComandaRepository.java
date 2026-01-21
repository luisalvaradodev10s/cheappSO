package com.cheappSO.cheappSO.adapters.out.inmemory;

import com.cheappSO.cheappSO.application.ports.out.ComandaRepository;
import com.cheappSO.cheappSO.domain.model.Comanda;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryComandaRepository implements ComandaRepository {
    private final Map<String, Comanda> storage = new ConcurrentHashMap<>();

    @Override
    public Comanda save(Comanda comanda) {
        storage.put(comanda.getId(), comanda);
        return comanda;
    }

    @Override
    public Optional<Comanda> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Collection<Comanda> findAll() {
        return storage.values();
    }

    // paquete-friendly helper para listeners dentro del mismo módulo
    Collection<Comanda> values() {
        return storage.values();
    }
}
