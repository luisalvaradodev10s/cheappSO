# Documentación del microservicio CheappSO

Este documento explica la lógica de negocio del microservicio, sus capas, cómo se exponen los endpoints REST y cómo se conecta (actualmente) a los datos. Está pensado para que un desarrollador nuevo entienda el flujo y sepa cómo reemplazar el repositorio en memoria por una persistencia real.

## Resumen

El microservicio gestiona "comandas" (órdenes de mesa) en un sistema de restaurante. Un garzón puede crear una comanda, agregar items, cambiar el estado de cada item y cerrar la comanda.

Capas principales:
- adapters.in.rest: Controladores HTTP que exponen la API REST (p. ej. `GarzonController`).
- application.services: Lógica de negocio (casos de uso) como `CrearComandaService`, `AgregarItemAComandaService`, `CambiarEstadoItemService`, `CerrarComandaService`.
- adapters.out.*: Implementaciones de los puertos (repositorios). En la versión actual hay una implementación in-memory (`InMemoryComandaRepository`).
- domain.model: Modelos de dominio (Comanda, ItemComanda, EstadoItem, DestinoPreparacion) y eventos del dominio.
- configuration: Beans de configuración y wiring manual (clase `ApplicationConfig`).

## Modelos relevantes

- Comanda
  - id: String (generado internamente)
  - mesaId: String
  - garzonId: String
  - items: Lista de `ItemComanda`
  - estado general (implícito): una comanda se considera abierta hasta que se cierra

- ItemComanda
  - id: String
  - productoId: String
  - nombre: String
  - cantidad: int
  - destino: `DestinoPreparacion` (POR_EJEMPLO: COCINA, BAR)
  - estado: `EstadoItem` (PENDIENTE, EN_PREPARACION, LISTO, SERVIDO, CANCELADO)

- Eventos de dominio
  - `ComandaCreada`, `ItemAgregado`, `ItemEstadoCambiado`, `ComandaCerrada`, `ProductoBloqueado`, `ProductoReactivado`.
  - El proyecto define eventos y un `EventPublisher` para publicar eventos dentro de la aplicación (implementado por `SpringEventPublisher` en la configuración actual).

## Casos de uso / Servicios de aplicación

- CrearComandaService
  - Entradas: mesaId, garzonId, lista opcional de items
  - Salida: Comanda creada
  - Acciones: crea el agregado Comanda, persiste usando `ComandaRepository`, publica evento `ComandaCreada`.

- AgregarItemAComandaService
  - Entradas: comandaId, ItemComanda
  - Salida: Optional<Comanda> con la comanda actualizada (o empty si no existe)
  - Acciones: busca la comanda, agrega el item, persiste, publica `ItemAgregado`.

- CambiarEstadoItemService
  - Entradas: comandaId, itemId, nuevoEstado
  - Salida: boolean indicando si se realizó el cambio
  - Acciones: busca la comanda, cambia el estado del item, persiste, publica `ItemEstadoCambiado`.

- CerrarComandaService
  - Entradas: comandaId
  - Salida: boolean indicando si se cerró
  - Acciones: marca la comanda como cerrada (o elimina/archiva según implementación), persiste, publica `ComandaCerrada`.

## API REST (Controlador `GarzonController`)

Base path: `/api/garzon/comandas`

Endpoints:

- POST /api/garzon/comandas
  - Crea una comanda.
  - Body (ejemplo):
    {
      "mesaId": "mesa-1",
      "garzonId": "garzon-1",
      "items": [ { "productoId": "p1", "nombre": "Café", "cantidad": 2, "destino": "BAR" } ]
    }
  - Respuesta: 200 OK con la comanda creada (JSON).

- POST /api/garzon/comandas/{comandaId}/items
  - Agrega un item a la comanda.
  - Body (ejemplo): { "productoId": "p2", "nombre": "Hamburguesa", "cantidad": 1, "destino": "COCINA" }
  - Respuesta: 200 OK con la comanda actualizada o 404 Not Found si la comanda no existe.

- PATCH /api/garzon/comandas/{comandaId}/items/{itemId}/estado?estado=EN_PREPARACION
  - Cambia el estado de un item.
  - Parámetros: `estado` (valor de la enumeración `EstadoItem`).
  - Respuesta: 200 OK o 404 Not Found.

- POST /api/garzon/comandas/{comandaId}/cerrar
  - Cierra la comanda.
  - Respuesta: 200 OK o 404 Not Found.

## Flujo de datos (ejemplo: agregar item)

1. El controlador recibe la petición HTTP y construye un `ItemComanda` (o mapea el DTO al modelo).
2. Llama a `AgregarItemAComandaService.agregar(comandaId, item)`.
3. El servicio usa el `ComandaRepository` para cargar la comanda.
4. Si existe, modifica el agregado (agrega el item) y pide persistencia.
5. El repositorio (actualmente in-memory) guarda la comanda y la devuelve.
6. El servicio publica el evento `ItemAgregado` mediante `EventPublisher`.
7. El controlador devuelve la respuesta HTTP adecuada.

## Implementación actual de datos

Actualmente el proyecto usa `adapters.out.inmemory.InMemoryComandaRepository` (un repositorio en memoria) registrado con `@Repository` y wired en `ApplicationConfig`.

Ventajas:
- Fácil de entender y probar.
- No requiere base de datos.

Desventajas:
- No persistencia entre reinicios.
- No escalable para múltiples instancias del servicio.

Cómo conectar a una base de datos real (pasos):
1. Añadir la dependencia Spring Data JPA y el driver de la base de datos (por ejemplo, PostgreSQL):

   - `org.springframework.boot:spring-boot-starter-data-jpa`
   - `org.postgresql:postgresql` (o el driver que corresponda)

2. Reemplazar `InMemoryComandaRepository` por una interfaz que extienda `JpaRepository<ComandaEntity, String>` y crear las entidades JPA que mapeen `Comanda` e `ItemComanda` a tablas.
3. Ajustar `ApplicationConfig` para inyectar la implementación JPA en los servicios (o permitir que Spring autoconfigure el bean del repositorio).
4. Configurar `application.yaml` con la conexión a la base de datos (URL, usuario, contraseña, dialecto, hibernate ddl-auto si aplica).

Recomendación de migración incremental:
- Mantén los servicios del dominio (lógica de negocio) y cambia solo la capa `adapters.out` para que ahora use JPA. Los servicios usan el puerto `ComandaRepository` por lo que no necesitan cambios.

## Errores comunes y cómo resolverlos

- Problema: "Cannot resolve symbol 'org.springframework.web'" o errores similares en IDE.
  - Causa: Dependencias de Maven no descargadas o el IDE no cargó el classpath.
  - Solución: Asegúrate de tener Java instalado y configurar `JAVA_HOME` apuntando a un JDK compatible (Java 17+; este proyecto usa Java 21 en `pom.xml`). Luego ejecuta:

```powershell
# desde la carpeta del proyecto (donde está mvnw.cmd)
.\mvnw.cmd -DskipTests package
```

- Si `mvnw.cmd` falla con "The JAVA_HOME environment variable is not defined correctly": define `JAVA_HOME` en Windows. Ejemplo (PowerShell):

```powershell
# Ajusta la ruta al JDK instalado
setx JAVA_HOME "C:\\Program Files\\Java\\jdk-21"
# Cierra y vuelve a abrir la terminal para que tenga efecto
```

- Después de ejecutar `mvnw` el IDE debería reconocer las dependencias (spring-web, etc.) y desaparecerán los errores de símbolos no resueltos.

## Recomendaciones y próximos pasos

- Añadir `spring-boot-starter-web` al `pom.xml` (ya incluido en la versión actual que te entregué).
- Si vas a usar persistencia, añadir `spring-boot-starter-data-jpa` y el driver DB.
- Añadir pruebas unitarias y de integración para los servicios de aplicación.
- Considerar exponer métricas y trazas (actuator, micrometer) para producción.

## Resumen de archivos importantes

- `adapters/in/rest/GarzonController.java` : Controlador REST.
- `application/services/*` : Implementaciones de casos de uso.
- `adapters/out/inmemory/InMemoryComandaRepository.java` : Repositorio en memoria.
- `configuration/ApplicationConfig.java` : Wiring de beans.
- `domain/model/*` : Modelos de dominio.

---

Si quieres, puedo:
- Añadir un ejemplo concreto de petición curl para cada endpoint.
- Crear una implementación JPA y actualizar `ApplicationConfig` para usarla.
- Añadir tests unitarios para los servicios.

Dime cuál de estas acciones prefieres y la implemento.
