# Documentación del microservicio cheappSO

Este documento describe la lógica de negocio del microservicio, sus modelos de dominio, los endpoints expuestos, los eventos que publica/consume y cómo se conecta con los datos (implementación actual y puntos de extensión).

Resumen rápido
- Propósito: Gestionar "comandas" (órdenes) creadas por garzones: crear comandas, agregar items, cambiar estado de items y cerrar comandas.
- Almacenamiento actual: repositorio en memoria (`InMemoryComandaRepository`).
- Publicación de eventos: a través de Spring ApplicationEvent (`SpringEventPublisher`).
- Integración con productos: escucha eventos de bloqueo/reactivación de productos y actualiza el estado de items.

Índice
- Arquitectura y capas
- Modelos de dominio
- Casos de uso / Servicios de aplicación
- Endpoints REST y DTOs
- Eventos (publicados y consumidos)
- Conexión a datos y adaptadores
- Flujo de ejemplo (crear comanda, agregar item, cambiar estado, cerrar)
- Casos borde y consideraciones
- Extensiones y próximos pasos

Arquitectura y capas
- adapters.in.rest : Controladores y DTOs que exponen la API HTTP.
  - `GarzonController` expone los endpoints para operaciones de garzón.
- application.services : Casos de uso / lógica de aplicación (no contienen detalles de infraestructura).
  - `CrearComandaService`, `AgregarItemAComandaService`, `CambiarEstadoItemService`, `CerrarComandaService`.
- application.ports.out : Puertos (interfaces) que definen dependencias hacia fuera.
  - `ComandaRepository` (operaciones de persistencia), `EventPublisher` (publicación de eventos).
- adapters.out.* : Implementaciones concretas de los puertos.
  - `adapters.out.inmemory.InMemoryComandaRepository` (almacenamiento simple en memoria).
  - `adapters.out.springevents.SpringEventPublisher` (usa Spring `ApplicationEventPublisher`).
- adapters.in.events : Listeners de eventos entrantes del bus de eventos de la app.
  - `ProductEventListener` maneja eventos de bloqueo/reactivación de productos.
- domain.model / domain.events : Modelos de negocio y eventos de dominio.
- configuration : Clases de configuración que ensamblan servicios con adaptadores (`ApplicationConfig`).

Modelos de dominio
- Comanda
  - id: String (UUID generado)
  - mesaId: String
  - creadoPorGarzonId: String
  - creadoEn: Instant
  - cerrada: boolean
  - items: List<ItemComanda>
  - Métodos relevantes: agregarItem(ItemComanda), cambiarEstadoItem(itemId, nuevoEstado), cerrar().

- ItemComanda
  - id: String (UUID generado)
  - productoId: String
  - nombre: String
  - cantidad: int
  - estado: EstadoItem (inicialmente PENDIENTE)
  - destino: DestinoPreparacion (COCINA o BARRA)

- EstadoItem (enum)
  - PENDIENTE, EN_PREPARACION, LISTO, SERVIDO, CANCELADO, BLOQUEADO

- DestinoPreparacion (enum)
  - COCINA, BARRA

Casos de uso / Servicios de aplicación (flujos de negocio)
- Crear comanda (`CrearComandaService.crear(mesaId, garzonId, items)`)
  - Crea instancia `Comanda` con mesa y garzón.
  - Si se pasan items, los agrega a la comanda.
  - Persiste la comanda vía `ComandaRepository.save`.
  - Publica evento `ComandaCreada` con id de comanda, mesa, garzón, timestamp y lista de itemIds.
  - Retorna la entidad `Comanda` creada.

- Agregar item a comanda (`AgregarItemAComandaService.agregar(comandaId, item)`)
  - Busca la comanda por id (`repository.findById`).
  - Si no existe, retorna Optional.empty().
  - Agrega el `ItemComanda` a la comanda y guarda la comanda.
  - Publica evento `ItemAgregado` (comandaId, itemId, productoId, nombre, cantidad, destino).
  - Retorna Optional<ItemComanda> con el item agregado.

- Cambiar estado de item (`CambiarEstadoItemService.cambiar(comandaId, itemId, nuevoEstado)`)
  - Busca comanda por id.
  - Si no existe, retorna false.
  - Cambia el estado del item dentro de la comanda (si existe) con `comanda.cambiarEstadoItem`.
  - Guarda la comanda y publica `ItemEstadoCambiado`.
  - Retorna true si operación realizada.

- Cerrar comanda (`CerrarComandaService.cerrar(comandaId)`)
  - Busca comanda por id.
  - Si no existe, retorna false.
  - Marca la comanda como cerrada (`comanda.cerrar()`), persiste y publica `ComandaCerrada`.
  - Retorna true.

Endpoints REST y DTOs
- Ruta base: `/api/garzon/comandas`

1) POST `/api/garzon/comandas` -> crear comanda
   - Request: `CrearComandaRequest`
     - mesaId (String)
     - garzonId (String)
     - items: lista de ItemRequest { productoId, nombre, cantidad, destino }
       - `destino` debe ser "COCINA" o "BARRA" (se convierten al enum `DestinoPreparacion`).
   - Respuesta: 200 OK con la entidad `Comanda` (objetos serializados como están en memoria).

2) POST `/api/garzon/comandas/{comandaId}/items` -> agregar item
   - Request: `AgregarItemRequest` { productoId, nombre, cantidad, destino }
   - Si la comanda existe: 200 OK con el item agregado.
   - Si no: 404 Not Found.

3) PATCH `/api/garzon/comandas/{comandaId}/items/{itemId}/estado?estado=ESTADO` -> cambiar estado
   - Query param `estado` debe ser uno de los valores de `EstadoItem`.
   - Respuesta: 200 OK si se cambió correctamente, 404 Not Found si la comanda no existe.

4) POST `/api/garzon/comandas/{comandaId}/cerrar` -> cerrar comanda
   - Respuesta: 200 OK si la comanda fue cerrada, 404 Not Found si la comanda no existe.

Eventos del dominio
- Publicados por el microservicio (EventPublisher -> SpringEventPublisher -> ApplicationEventPublisher de Spring)
  - `ComandaCreada` (comandaId, mesaId, garzonId, creadoEn, itemIds)
  - `ItemAgregado` (comandaId, itemId, productoId, nombre, cantidad, destino)
  - `ItemEstadoCambiado` (comandaId, itemId, nuevoEstado)
  - `ComandaCerrada` (comandaId)

- Consumidos por el microservicio (listeners dentro del mismo proceso, pero podrían venir de otros servicios si se integra con un bus real):
  - `ProductoBloqueado` (productoId) -> `ProductEventListener.onProductoBloqueado`
    - Recorre todas las comandas, y para cada item cuyo productoId coincide marca el item como BLOQUEADO y publica `ItemEstadoCambiado`.
  - `ProductoReactivado` (productoId) -> `ProductEventListener.onProductoReactivado`
    - Recorre todas las comandas, y para cada item cuyo productoId coincide y cuyo estado es BLOQUEADO lo pone en PENDIENTE y publica `ItemEstadoCambiado`.

Conexión a datos y adaptadores
- Interfaz de persistencia: `ComandaRepository` con métodos `save(Comanda)`, `findById(String)`, `findAll()`.
- Implementación actual: `InMemoryComandaRepository` (mapa concurrente en memoria).
  - Adecuado para desarrollo y pruebas, no persistente entre reinicios.
  - Tiene un método package-friendly `values()` usado internamente por listeners.

- Publicación de eventos: `EventPublisher` (puerto) / `SpringEventPublisher` (adaptador).
  - Hace `publisher.publishEvent(event)` usando el `ApplicationEventPublisher` de Spring.
  - Esto permite que listeners anotados con `@EventListener` dentro de la app reciban los eventos.

- Wiring: `ApplicationConfig` crea beans de servicios inyectando `InMemoryComandaRepository` y `SpringEventPublisher`.

Flujo de ejemplo (crear y operar una comanda)
1. POST `/api/garzon/comandas` con body { "mesaId": "M1", "garzonId": "G1", "items": [] }
2. Se instancia `Comanda` y se persiste en `InMemoryComandaRepository`.
3. Se publica `ComandaCreada`.
4. POST `/api/garzon/comandas/{id}/items` para agregar un item.
5. Se publica `ItemAgregado`.
6. PATCH `/api/garzon/comandas/{id}/items/{itemId}/estado?estado=EN_PREPARACION` para cambiar estado.
7. Se publica `ItemEstadoCambiado`.
8. POST `/api/garzon/comandas/{id}/cerrar` -> se marca comanda como cerrada y se publica `ComandaCerrada`.

Casos borde y consideraciones
- Persistencia volátil: con `InMemoryComandaRepository` los datos se pierden al reiniciar. Para producción se debe proveer una implementación de `ComandaRepository` basada en BD (JPA, Mongo, etc.).
- Concurrencia: `InMemoryComandaRepository` usa `ConcurrentHashMap`, pero operaciones que leen-modifican-escriben en objetos `Comanda` en memoria podrían necesitar sincronización si hay acceso concurrente a los mismos objetos. Para producción, la base de datos debe garantizar integridad y concurrencia (optimistic/pessimistic locking).
- Validaciones: Los controllers no validan exhaustivamente (por ejemplo cantidades negativas, existencia del producto). Añadir validación y códigos HTTP más detallados sería recomendable.
- Estados inválidos: El servicio `CambiarEstadoItemService` acepta cualquier `EstadoItem` pasado; validar transiciones permitidas (por ejemplo no volver de SERVIDO a EN_PREPARACION) puede ser necesario según reglas del negocio.
- Manejo de errores: Actualmente los servicios retornan booleano u Optional y el controlador traduce a 404; no hay detalles de errores ni logging extendido.

Extensiones y próximos pasos (recomendaciones)
- Persistencia: Implementar `ComandaRepository` con Spring Data JPA / JDBC / Mongo y mapear entidades a tablas/colecciones.
- Integración de eventos inter-servicio: Reemplazar `SpringEventPublisher` por un adaptador que publique en un broker (Kafka, RabbitMQ) y un consumidor que reciba eventos de otros servicios.
- Validaciones DTOs: Usar `@Valid` y anotaciones de bean validation en DTOs.
- Tests: Añadir pruebas unitarias para servicios y pruebas de integración para controladores.
- Seguridad: Añadir autenticación/autorización para endpoints de garzón.
- Monitoreo/telemetría: Añadir logs estructurados y métricas cuando se activen eventos críticos.

Resumen de archivos clave
- src/main/java/.../adapters/in/rest/GarzonController.java -> Endpoints HTTP.
- src/main/java/.../application/services/* -> Lógica de aplicación (casos de uso).
- src/main/java/.../domain/model/* -> Modelos de dominio (Comanda, ItemComanda, enums).
- src/main/java/.../adapters/out/inmemory/InMemoryComandaRepository.java -> Repositorio en memoria.
- src/main/java/.../adapters/out/springevents/SpringEventPublisher.java -> Publicador de eventos (Spring).
- src/main/java/.../adapters/in/events/ProductEventListener.java -> Listener de eventos relacionados a producto.
- src/main/java/.../configuration/ApplicationConfig.java -> Wiring de beans.

Contactos/Notas
- Archivo de configuración: `src/main/resources/application.yaml` (actualmente sólo define el nombre de la app).
- Para preguntas sobre reglas de negocio específicas (por ejemplo transiciones de estado permitidas), consultar al equipo de producto.

---

Si quieres, puedo:
- Generar ejemplos de requests curl / HTTP para cada endpoint.
- Añadir una sección que muestre cómo reemplazar `InMemoryComandaRepository` por una implementación con Spring Data JPA (con ejemplo de entidad y repo).
- Añadir pruebas unitarias básicas para los servicios.

Dime cuál de esos quieres que haga a continuación y lo implemento.
