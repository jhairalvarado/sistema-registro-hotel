# Registro de Clientes

Aplicación de escritorio para el control diario de un hotel: habitaciones, clientes, estadías, consumos, pagos y caja en un solo lugar.

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Swing-blue)
![FlatLaf](https://img.shields.io/badge/Tema-FlatLaf-2ea44f)
![SQLite](https://img.shields.io/badge/Base%20de%20datos-SQLite-003B57?logo=sqlite&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)

## Sobre el proyecto

Es una aplicación de escritorio hecha en Java que cubre todo el flujo de atención de un hotel: desde que llega el cliente y se le asigna una habitación hasta el cobro, la entrega del vuelto y el cierre de caja del día.

Por dentro está organizada en capas y aplica patrones como **MVC**, **DAO**, **DTO** y **Strategy**. La información se guarda en SQLite, la interfaz está hecha con Swing y FlatLaf, y las operaciones quedan registradas con SLF4J y Logback.

## Qué hace

- Muestra las habitaciones por piso, con su estado, precio y tiempo de ocupación.
- Permite registrar y editar clientes usando su DNI o documento de extranjero. Si el cliente no está en la BD local, autocompleta el nombre consultando una API REST externa.
- Gestiona las estadías: reserva rápida, cambio de habitación, finalización y anulación.
- Carga los consumos de bodega directamente a la cuenta de la habitación.
- Registra cobros, guarda el historial de pagos y gestiona la entrega de vueltos.
- Aplica promociones configurables, como descuentos y sorteos.
- Cierra el día con un cuadre de caja por habitaciones, consumos y pagos.

## Capturas

<img src="docs/capturas/panel.png" alt="Panel de habitaciones" width="600">
<img src="docs/capturas/formulario.png" alt="Formulario" width="600">
<img src="docs/capturas/ventas.png" alt="Punto de venta" width="600">
<img src="docs/capturas/caja.png" alt="Cuadre de caja" width="600">

## Cómo está organizado el código

La aplicación sigue el patrón MVC y separa sus responsabilidades en capas:

| Capa / Patrón | De qué se encarga |
|---|---|
| **Vista** | La interfaz en Swing: muestra la información y recibe las acciones del usuario. |
| **Controlador** | Escucha los eventos de la vista y coordina las operaciones con los servicios. |
| **Servicio** | Concentra la lógica de negocio y el manejo de transacciones. |
| **Modelo** | Las entidades que representan el dominio: clientes, habitaciones, estadías, etc. |
| **DAO** | El acceso a datos con JDBC y SQLite, separado de la lógica de negocio. |
| **DTO** | Objetos que transportan datos entre capas sin exponer las entidades internas. |

Además de MVC, el proyecto utiliza:

- **Strategy** para las promociones: cada regla vive en su propia clase, así que se pueden agregar nuevas sin tocar las existentes.
- **Composición** entre controladores, servicios y DAO, para mantener las piezas desacopladas.
- **Una conexión centralizada** a la base de datos, con integridad referencial activada.
- **Logging estructurado** con SLF4J y Logback, útil para revisar qué pasó y cuándo.

## Tecnologías

| Tecnología | Uso |
|---|---|
| Java 21 | Lenguaje y plataforma |
| Swing + FlatLaf | Interfaz gráfica de escritorio |
| SQLite + `sqlite-jdbc` | Base de datos local |
| SLF4J + Logback | Registro de eventos |
| Maven | Dependencias y empaquetado |

## Cómo ejecutarlo

Necesitas **JDK 21** y **Maven 3.8 o superior**.

Para compilar y arrancar la aplicación:

```bash
mvn compile exec:java
```

Si prefieres generar un JAR ejecutable con todas las dependencias incluidas:

```bash
mvn package
java -jar target/registro-clientes-1.0-SNAPSHOT.jar
```

La base de datos SQLite ya viene incluida en el proyecto (Es una base de datos de prueba).

## Estructura del proyecto

```text
src/main/java/
├── app/             Punto de entrada de la aplicación
├── config/          Configuración de la conexión a la base de datos
├── controlador/     Controladores (MVC)
├── modelo/
│   ├── dao/         Acceso a datos (DAO)
│   ├── dto/         Objetos de transferencia de datos (DTO)
│   └── entidad/     Entidades del dominio
├── servicio/        Lógica de negocio
│   └── estrategias/ Implementaciones del patrón Strategy
├── util/            Utilidades y registro de eventos
└── vista/           Interfaz gráfica (Swing)

src/main/resources/
├── schema.sql       Esquema de la base de datos
└── logback.xml      Configuración de logging
```
## Estado del proyecto

Proyecto en desarrollo. Aun quedan pendiente: login de usuarios, pruebas automatizadas y configuración de promociones desde la interfaz.
