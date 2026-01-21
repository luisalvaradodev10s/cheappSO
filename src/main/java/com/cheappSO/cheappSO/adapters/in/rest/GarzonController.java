package com.cheappSO.cheappSO.adapters.in.rest;

import com.cheappSO.cheappSO.adapters.in.rest.dto.AgregarItemRequest;
import com.cheappSO.cheappSO.adapters.in.rest.dto.CrearComandaRequest;
import com.cheappSO.cheappSO.application.services.*;
import com.cheappSO.cheappSO.domain.model.DestinoPreparacion;
import com.cheappSO.cheappSO.domain.model.ItemComanda;
import com.cheappSO.cheappSO.domain.model.EstadoItem;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/garzon/comandas")
public class GarzonController {
    private final CrearComandaService crearComandaService;
    private final AgregarItemAComandaService agregarItemAComandaService;
    private final CambiarEstadoItemService cambiarEstadoItemService;
    private final CerrarComandaService cerrarComandaService;

    public GarzonController(CrearComandaService crearComandaService,
                            AgregarItemAComandaService agregarItemAComandaService,
                            CambiarEstadoItemService cambiarEstadoItemService,
                            CerrarComandaService cerrarComandaService) {
        this.crearComandaService = crearComandaService;
        this.agregarItemAComandaService = agregarItemAComandaService;
        this.cambiarEstadoItemService = cambiarEstadoItemService;
        this.cerrarComandaService = cerrarComandaService;
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody CrearComandaRequest req) {
        List<ItemComanda> items = null;
        if (req.items != null) {
            items = req.items.stream().map(i -> new ItemComanda(i.productoId, i.nombre, i.cantidad, DestinoPreparacion.valueOf(i.destino))).collect(Collectors.toList());
        }
        var comanda = crearComandaService.crear(req.mesaId, req.garzonId, items);
        return ResponseEntity.ok(comanda);
    }

    @PostMapping("/{comandaId}/items")
    public ResponseEntity<?> agregarItem(@PathVariable String comandaId, @RequestBody AgregarItemRequest req) {
        ItemComanda item = new ItemComanda(req.productoId, req.nombre, req.cantidad, DestinoPreparacion.valueOf(req.destino));
        var opt = agregarItemAComandaService.agregar(comandaId, item);
        return opt.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping("/{comandaId}/items/{itemId}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable String comandaId, @PathVariable String itemId, @RequestParam String estado) {
        EstadoItem nuevo = EstadoItem.valueOf(estado);
        boolean ok = cambiarEstadoItemService.cambiar(comandaId, itemId, nuevo);
        return ok ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    @PostMapping("/{comandaId}/cerrar")
    public ResponseEntity<?> cerrarComanda(@PathVariable String comandaId) {
        boolean ok = cerrarComandaService.cerrar(comandaId);
        return ok ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
}
