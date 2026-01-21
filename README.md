Proyecto CheappSO — Comandero (estructura hexagonal + eventos)

Resumen
- Implementación mínima del dominio de comandas (Comanda, ItemComanda).
- Casos de uso (servicios de aplicación): CrearComanda, AgregarItemAComanda, CambiarEstadoItem, CerrarComanda.
- Eventos emitidos: ComandaCreada, ItemAgregado, ItemEstadoCambiado, ComandaCerrada.
- Eventos consumidos: ProductoBloqueado, ProductoReactivado.
- Adaptadores:
  - InMemoryComandaRepository (almacén en memoria)
  - SpringEventPublisher (usa ApplicationEventPublisher)
  - Controlador REST `GarzonController` para la vista del garzón.
  - Listener `ProductEventListener` que consume eventos de producto.

Requisitos
- JDK 17 instalado.
- Maven (o usar el wrapper incluido `mvnw.cmd`).

Problema conocido durante la compilación en este entorno
- Al ejecutar `mvnw.cmd -DskipTests=true package` se muestra el error:
  "The JAVA_HOME environment variable is not defined correctly".
  Esto significa que tu sistema no encuentra un JDK. Debes establecer JAVA_HOME apuntando al directorio raíz del JDK.

Cómo configurar JAVA_HOME en Windows PowerShell (temporal para la sesión):

```powershell
# ajustar la ruta al JDK instalado, ejemplo:
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
# añadir java al PATH temporalmente
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
# comprobar
java -version
```

Para establecerlo permanentemente, sigue las instrucciones de Windows -> Variables de entorno -> Nuevo/Editar JAVA_HOME.

Cómo compilar y ejecutar (una vez JAVA_HOME esté configurado)

```powershell
cd C:\cheappComandero\cheappSO\cheappSO
# compilar
mvnw.cmd -DskipTests=true package
# ejecutar
mvnw.cmd spring-boot:run
```

Endpoints (vista garzón)
- POST /api/garzon/comandas
  - Body: { "mesaId": "M1", "garzonId": "G1", "items": [ {"productoId":"p1","nombre":"Coca","cantidad":1,"destino":"BARRA"} ] }
  - Respuesta: objeto `Comanda` creado.

- POST /api/garzon/comandas/{comandaId}/items
  - Body: {"productoId":"p1","nombre":"Coca","cantidad":1,"destino":"BARRA"}
  - Respuesta: item agregado o 404 si no existe la comanda.

- PATCH /api/garzon/comandas/{comandaId}/items/{itemId}/estado?estado=LISTO
  - Cambia el estado de un item.

- POST /api/garzon/comandas/{comandaId}/cerrar
  - Cierra la comanda.

Notas de diseño y supuestos
- No se gestiona stock dentro del dominio (regla explícita).
- El dominio no conoce directamente COCINA/BARRA; usa el enum `DestinoPreparacion`.
- Se usa un repositorio in-memory para facilitar pruebas; puedes reemplazarlo por un adaptador JPA.

Siguientes pasos que puedo hacer por ti
- Ayudarte a configurar JAVA_HOME en tu máquina (si me proporcionas la ruta del JDK instalado).
- Añadir persistencia JPA y pruebas unitarias de servicios.
- Documentar más casos de uso y eventos.

Si quieres que intente compilar aquí, configura JAVA_HOME localmente y dime cuando esté listo, o proporciona la ruta al JDK y puedo mostrarte exactamente qué comandos ejecutar.
