package com.cheappSO.cheappSO.adapters.in.events;

import com.cheappSO.cheappSO.application.ports.out.ComandaRepository;
import com.cheappSO.cheappSO.application.ports.out.EventPublisher;
import com.cheappSO.cheappSO.domain.events.ProductoBloqueado;
import com.cheappSO.cheappSO.domain.events.ProductoReactivado;
import com.cheappSO.cheappSO.domain.events.ItemEstadoCambiado;
import com.cheappSO.cheappSO.domain.model.EstadoItem;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ProductEventListener {
    private final ComandaRepository repository;
    private final EventPublisher publisher;

    public ProductEventListener(ComandaRepository repository, EventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    @EventListener
    public void onProductoBloqueado(ProductoBloqueado ev) {
        repository.findAll().forEach(comanda -> {
            comanda.getItems().forEach(item -> {
                if (ev.productoId.equals(item.getProductoId())) {
                    item.setEstado(EstadoItem.BLOQUEADO);
                    publisher.publish(new ItemEstadoCambiado(comanda.getId(), item.getId(), EstadoItem.BLOQUEADO));
                }
            });
            repository.save(comanda);
        });
    }

    @EventListener
    public void onProductoReactivado(ProductoReactivado ev) {
        repository.findAll().forEach(comanda -> {
            comanda.getItems().forEach(item -> {
                if (ev.productoId.equals(item.getProductoId()) && item.getEstado() == EstadoItem.BLOQUEADO) {
                    item.setEstado(EstadoItem.PENDIENTE);
                    publisher.publish(new ItemEstadoCambiado(comanda.getId(), item.getId(), EstadoItem.PENDIENTE));
                }
            });
            repository.save(comanda);
        });
    }
}
