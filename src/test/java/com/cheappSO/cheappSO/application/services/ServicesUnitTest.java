package com.cheappSO.cheappSO.application.services;

import com.cheappSO.cheappSO.adapters.out.inmemory.InMemoryComandaRepository;
import com.cheappSO.cheappSO.application.ports.out.EventPublisher;
import com.cheappSO.cheappSO.domain.events.ComandaCerrada;
import com.cheappSO.cheappSO.domain.events.ComandaCreada;
import com.cheappSO.cheappSO.domain.events.ItemAgregado;
import com.cheappSO.cheappSO.domain.events.ItemEstadoCambiado;
import com.cheappSO.cheappSO.domain.model.Comanda;
import com.cheappSO.cheappSO.domain.model.DestinoPreparacion;
import com.cheappSO.cheappSO.domain.model.EstadoItem;
import com.cheappSO.cheappSO.domain.model.ItemComanda;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class ServicesUnitTest {

    static class RecordingPublisher implements EventPublisher {
        final List<Object> events = new ArrayList<>();

        @Override
        public void publish(Object event) {
            events.add(event);
        }

        List<Object> getEvents() {
            return events;
        }
    }

    @Test
    public void crearComanda_withItems_publishesEventAndSaves() {
        InMemoryComandaRepository repo = new InMemoryComandaRepository();
        RecordingPublisher pub = new RecordingPublisher();
        CrearComandaService service = new CrearComandaService(repo, pub);

        List<ItemComanda> items = List.of(new ItemComanda("p1", "Café", 2, DestinoPreparacion.BARRA));

        Comanda c = service.crear("mesa-1", "garzon-1", items);

        assertNotNull(c);
        assertEquals("mesa-1", c.getMesaId());
        assertEquals("garzon-1", c.getCreadoPorGarzonId());
        assertEquals(1, c.getItems().size());

        Optional<Comanda> saved = repo.findById(c.getId());
        assertTrue(saved.isPresent());

        // event
        assertEquals(1, pub.getEvents().size());
        Object ev = pub.getEvents().get(0);
        assertTrue(ev instanceof ComandaCreada);
        ComandaCreada cc = (ComandaCreada) ev;
        assertEquals(c.getId(), cc.comandaId);
        assertEquals("mesa-1", cc.mesaId);
        assertEquals("garzon-1", cc.garzonId);
        assertEquals(1, cc.itemIds.size());
    }

    @Test
    public void agregarItem_success_and_notFound() {
        InMemoryComandaRepository repo = new InMemoryComandaRepository();
        RecordingPublisher pub = new RecordingPublisher();
        AgregarItemAComandaService service = new AgregarItemAComandaService(repo, pub);

        Comanda c = new Comanda("mesa-x", "garzon-x");
        repo.save(c);

        ItemComanda item = new ItemComanda("p2", "Hamburguesa", 1, DestinoPreparacion.COCINA);

        Optional<ItemComanda> res = service.agregar(c.getId(), item);
        assertTrue(res.isPresent());
        assertEquals(1, c.getItems().size());
        assertEquals(item.getId(), c.getItems().get(0).getId());

        // event
        assertEquals(1, pub.getEvents().size());
        Object ev = pub.getEvents().get(0);
        assertTrue(ev instanceof ItemAgregado);
        ItemAgregado ia = (ItemAgregado) ev;
        assertEquals(c.getId(), ia.comandaId);
        assertEquals(item.getId(), ia.itemId);

        // not found case
        Optional<ItemComanda> notFound = service.agregar("no-existe", item);
        assertTrue(notFound.isEmpty());
    }

    @Test
    public void cambiarEstado_success_and_notFound() {
        InMemoryComandaRepository repo = new InMemoryComandaRepository();
        RecordingPublisher pub = new RecordingPublisher();
        CambiarEstadoItemService service = new CambiarEstadoItemService(repo, pub);

        Comanda c = new Comanda("m1", "g1");
        ItemComanda item = new ItemComanda("p3", "Papas", 1, DestinoPreparacion.COCINA);
        c.agregarItem(item);
        repo.save(c);

        boolean ok = service.cambiar(c.getId(), item.getId(), EstadoItem.EN_PREPARACION);
        assertTrue(ok);
        assertEquals(EstadoItem.EN_PREPARACION, c.getItems().get(0).getEstado());

        assertEquals(1, pub.getEvents().size());
        Object ev = pub.getEvents().get(0);
        assertTrue(ev instanceof ItemEstadoCambiado);
        ItemEstadoCambiado iec = (ItemEstadoCambiado) ev;
        assertEquals(c.getId(), iec.comandaId);
        assertEquals(item.getId(), iec.itemId);
        assertEquals(EstadoItem.EN_PREPARACION, iec.nuevoEstado);

        boolean notFound = service.cambiar("no-existe", "i1", EstadoItem.LISTO);
        assertFalse(notFound);
    }

    @Test
    public void cerrarComanda_success_and_notFound() {
        InMemoryComandaRepository repo = new InMemoryComandaRepository();
        RecordingPublisher pub = new RecordingPublisher();
        CerrarComandaService service = new CerrarComandaService(repo, pub);

        Comanda c = new Comanda("m-close", "g-close");
        repo.save(c);

        boolean ok = service.cerrar(c.getId());
        assertTrue(ok);
        assertTrue(c.isCerrada());

        assertEquals(1, pub.getEvents().size());
        Object ev = pub.getEvents().get(0);
        assertTrue(ev instanceof ComandaCerrada);
        ComandaCerrada cc = (ComandaCerrada) ev;
        assertEquals(c.getId(), cc.comandaId);

        boolean notFound = service.cerrar("no-existe");
        assertFalse(notFound);
    }
}
