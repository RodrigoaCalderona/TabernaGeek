# Modelo entidad-relación – TabernaGeek

![MER](MER.png)

(El archivo `mer.mmd` es el código fuente del diagrama, en Mermaid.)

## Cómo se obtuvo y por qué está en 3FN

* **Una tabla por clase concreta**, igual que en los ejercicios del curso (un DAO y una tabla por clase):
  `cliente`, `videojuego`, `juego_mesa` y `consola_accesorio`. La clase abstracta `ItemLudico` no tiene
  tabla propia: sus atributos comunes (código, título, editorial, año, piezas, estado) se repiten como
  columnas en cada tabla de ítem, porque cada tipo es una entidad distinta del negocio.
* **Relaciones 1:N**: un cliente puede arrendar muchos ítems de cada tipo (`cliente_id` es clave foránea
  en las tres tablas de ítem). Un ítem pertenece a un solo cliente.
* **1FN**: todos los atributos son atómicos (no hay listas dentro de una columna).
* **2FN**: no hay dependencias parciales: todas las claves primarias son de una sola columna (`id`).
* **3FN**: no hay dependencias transitivas. Los datos del cliente (RUT, nombre, teléfono) están en `cliente` y no se
  repiten en cada ítem; el costo **no** se guarda porque se calcula a partir de los datos del tipo (evita redundancia).
* **Integridad**: `UNIQUE` en `cliente.rut` y en el `codigo` de cada tabla de ítem; `CHECK` para rangos y listas
  cerradas (año, piezas, estado, plataforma, clasificación, jugadores, duración, tipo de equipo, condición de energía).
* **Código único entre tipos**: como cada tabla tiene su propio `UNIQUE`, la base de datos no puede impedir que
  un videojuego y una consola compartan el mismo código. Esa regla (C5) la valida `ItemRepository.validarReglas()`
  antes de guardar, mirando la lista completa de ítems.

El script `sql/01_crear_tablas.sql` implementa exactamente este modelo.
