# TabernaGeek – Arriendo de juegos

Aplicación de escritorio (JavaFX + MySQL) para registrar y controlar el arriendo de videojuegos,
juegos de mesa y consolas/accesorios de una tienda geek. Proyecto de la Evaluación Final Transversal
DSY1102 – Programación Orientada a Objetos (caso propuesto por la pareja).

> Todos los datos (clientes, RUT, teléfonos, ítems) son **ficticios**.

## 1. Qué necesitas instalado

| Herramienta | Versión | Para qué |
|---|---|---|
| JDK | 21 | compilar y ejecutar |
| IntelliJ IDEA (o Maven 3.9+) | cualquiera reciente | abrir el proyecto y bajar dependencias |
| Docker Desktop | cualquiera reciente | levantar MySQL sin instalarlo |

## 2. Cómo ponerlo a andar (primera vez)

1. **Abre una terminal en esta carpeta** (donde está `docker-compose.yml`) y levanta la base de datos:
   ```bash
   docker compose up -d
   ```
2. **Espera ~20 segundos** la primera vez. MySQL crea la base, las tablas y los datos de ejemplo
   leyendo los scripts de la carpeta `sql/`. Para ver que terminó:
   ```bash
   docker compose logs mysql | grep "ready for connections"
   ```
   (debe aparecer dos veces; la segunda es la definitiva).
3. **Abre el proyecto en IntelliJ** (`File > Open` y elige la carpeta o el `pom.xml`) y espera a que Maven
   baje las dependencias.
4. **Ejecuta la clase `com.tabernageek.App`**: clic derecho > *Run 'App.main()'*.
   También sirve desde la terminal: `mvn javafx:run`.

Al abrir la ventana debe aparecer la tabla con 10 ítems (4 videojuegos, 3 juegos de mesa y 3 consolas/accesorios) y el mensaje verde
*"Datos cargados desde la base de datos."*

## 3. Datos de conexión (están en `ConexionBD.java` y en `docker-compose.yml`)

| Dato | Valor |
|---|---|
| Servidor | `localhost` |
| Puerto | `3309` (el 3306 queda libre por si tienes otro MySQL) |
| Base de datos | `tabernageek` |
| Usuario de la app | `tabernageek_app` (solo SELECT, INSERT, UPDATE, DELETE) |
| Clave | `Taberna2026` |
| Root (solo administración) | `RootTaberna2026` |

Para mirar la base con Workbench/DBeaver usa esos mismos datos.

## 4. Comandos útiles

```bash
docker compose up -d          # encender la base
docker compose stop           # apagarla (los datos se conservan)
docker compose down -v        # BORRA todo y vuelve a crear la base con los datos de ejemplo
docker compose logs -f mysql  # ver qué está haciendo MySQL
```

> Los scripts de `sql/` se ejecutan **solo cuando el volumen está vacío**. Si cambias un script,
> haz `docker compose down -v` y luego `docker compose up -d`.

## 5. Problemas frecuentes

| Mensaje / síntoma | Causa y solución |
|---|---|
| *"No se pudo leer la base de datos. ¿Está encendido Docker?"* | Docker apagado o MySQL aún arrancando. `docker compose up -d`, espera y reabre la app. |
| `Communications link failure` | Igual que arriba, o el puerto 3309 está ocupado: cambia `127.0.0.1:3309:3306` en `docker-compose.yml` **y** el puerto en `ConexionBD.java`. |
| `Access denied for user 'tabernageek_app'` | Quedó un volumen antiguo con otra clave. `docker compose down -v` y de nuevo `up -d`. |
| `Public Key Retrieval is not allowed` | En `ConexionBD.URL` agrega al final `?allowPublicKeyRetrieval=true&useSSL=false`. |
| Las tildes o la ñ salen como `?` o `Ã³` | Falta `SET NAMES utf8mb4` o el volumen se creó con otra codificación: `down -v` y `up -d`. |
| `Error: JavaFX runtime components are missing` | El proyecto no se abrió como proyecto Maven (sin `pom.xml`/`module-info.java` IntelliJ no pone JavaFX en el module path). Ábrelo con `File > Open` sobre el `pom.xml` y recarga Maven. |

## 6. Estructura del proyecto

```
TabernaGeek/
├── docker-compose.yml          MySQL 8.4 en Docker
├── pom.xml                     dependencias: JavaFX 21 y mysql-connector-j
├── sql/
│   ├── 01_crear_tablas.sql     esquema (PK, FK, UNIQUE, CHECK) y permisos mínimos
│   └── 02_datos_ejemplo.sql    5 clientes y 10 ítems ficticios
├── docs/                       ficha aprobada (.docx) y modelo entidad-relación (MER.md, MER.png)
└── src/main/
    ├── java/module-info.java            módulo: requires javafx.*, java.sql, mysql.connector.j
    ├── java/com/tabernageek/
    │   ├── App.java                     arranque (main -> launch())
    │   ├── model/                       ItemLudico (abstracta), Videojuego, JuegoMesa, ConsolaAccesorio,
    │   │                                Cliente, Revisable (interfaz). Cada clase valida sus propios datos
    │   ├── dao/                         ConexionBD, interfaces ItemDao<T>/ClienteDao y sus MySql*
    │   │                                (un DAO por tabla: videojuego, juego_mesa, consola_accesorio, cliente)
    │   ├── repository/                  ItemRepository (reglas R2/R3/R4), ClienteRepository
    │   └── controller/                  MainController, ItemFormController
    └── resources/com/tabernageek/view/  main-view.fxml, item-form-view.fxml, estilos.css
```

Los valores que antes eran listas cerradas (estado, plataforma, clasificación, tipo de equipo, condición)
son `String` con sus opciones en un arreglo dentro de la clase del modelo; cuando algo no es válido se lanza
`IllegalArgumentException` con el mensaje (`"Campo: qué corregir"`) y los errores de base de datos viajan
como `SQLException`. No hay `enum` ni excepciones propias.

Flujo de una operación (por ejemplo, guardar un ítem):

```
Formulario (FXML) → ItemFormController.onGuardar() → new Videojuego(...) (el modelo valida)
   → ItemRepository.validarReglas() → ItemRepository.insertar()
   → ItemDao (MySqlVideojuegoDao…) → MySQL → lista en memoria → MainController.refrescarTabla()
   → ObservableList → TableView
```

## 7. Reglas del negocio

| Tema | Regla |
|---|---|
| Período base | 3 días de arriendo |
| Videojuego | $4.500; +$1.500 si es clasificación M; −$1.000 si es de PC |
| Juego de mesa | $3.500; +$1.000 si dura más de 120 minutos |
| Consola o accesorio | $4.000; +$6.000 si es consola portátil |
| Estado (en este orden) | Arrendado, En revisión, Disponible, Dado de baja (todo ítem nuevo parte en *Arrendado*) |
| Código | Videojuego y consola/accesorio: `VID101` o `VJ2045`. Juego de mesa: `JMES12`. No se repite (ni entre tipos distintos) y no se modifica |
| R2 | Máximo 4 ítems *Arrendados* por cliente |
| R3 | Máximo arrendados a la vez: 4 consolas/accesorios, 8 juegos de mesa, 12 videojuegos |
| R4 | Si un cliente tiene 3 o más ítems *Arrendados*, cada uno de ellos cuesta 10 % menos |
| I1 | Tema oscuro de taberna: azul noche, madera, dorado y pergamino (`estilos.css`) |

Los precios son estimaciones razonables para una tienda en Chile; no son una tarifa oficial.

