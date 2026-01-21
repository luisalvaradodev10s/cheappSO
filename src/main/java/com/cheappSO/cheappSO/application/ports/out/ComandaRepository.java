package com.cheappSO.cheappSO.application.ports.out;

import com.cheappSO.cheappSO.domain.model.Comanda;

import java.util.Collection;
import java.util.Optional;

public interface ComandaRepository {
    Comanda save(Comanda comanda);
    Optional<Comanda> findById(String id);
    Collection<Comanda> findAll();
}
