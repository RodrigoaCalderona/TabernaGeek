package com.tabernageek.repository;

import com.tabernageek.dao.ItemDao;
import com.tabernageek.model.Cliente;
import com.tabernageek.model.ConsolaAccesorio;
import com.tabernageek.model.ItemLudico;
import com.tabernageek.model.JuegoMesa;
import com.tabernageek.model.Videojuego;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ItemRepository {
    public static final int MAX_ARRENDADOS_POR_CLIENTE = 4;
    public static final int ITEMS_PARA_DESCUENTO = 3;
    public static final double PORCENTAJE_DESCUENTO = 0.10;

    private final ItemDao<Videojuego> videojuegoDao;
    private final ItemDao<JuegoMesa> juegoMesaDao;
    private final ItemDao<ConsolaAccesorio> consolaDao;
    private final List<ItemLudico> items = new ArrayList<>();

    public ItemRepository(ItemDao<Videojuego> videojuegoDao, ItemDao<JuegoMesa> juegoMesaDao,
                          ItemDao<ConsolaAccesorio> consolaDao) {
        this.videojuegoDao = videojuegoDao;
        this.juegoMesaDao = juegoMesaDao;
        this.consolaDao = consolaDao;
    }

    public void cargar() throws SQLException {
        List<Videojuego> videojuegos = videojuegoDao.listar();
        List<JuegoMesa> juegosMesa = juegoMesaDao.listar();
        List<ConsolaAccesorio> consolas = consolaDao.listar();
        items.clear();
        items.addAll(videojuegos);
        items.addAll(juegosMesa);
        items.addAll(consolas);
    }

    public List<ItemLudico> obtenerTodos() {
        return new ArrayList<>(items);
    }

    public void insertar(ItemLudico item) throws SQLException {
        validarReglas(item, null);
        if (item instanceof Videojuego juego) {
            videojuegoDao.insertar(juego);
        } else if (item instanceof JuegoMesa juego) {
            juegoMesaDao.insertar(juego);
        } else if (item instanceof ConsolaAccesorio equipo) {
            consolaDao.insertar(equipo);
        } else {
            throw new IllegalArgumentException("Tipo: tipo de ítem desconocido.");
        }
        items.add(item);
    }

    public void actualizar(ItemLudico original, ItemLudico nuevo) throws SQLException {
        if (original.getClass() != nuevo.getClass()) {
            throw new IllegalArgumentException("Tipo: no se puede cambiar el tipo de un ítem.");
        }
        if (!original.getCodigo().equals(nuevo.getCodigo())) {
            throw new IllegalArgumentException("Código: no se puede modificar una vez registrado.");
        }
        validarReglas(nuevo, original);
        nuevo.setId(original.getId());
        if (nuevo instanceof Videojuego juego) {
            videojuegoDao.actualizar(juego);
        } else if (nuevo instanceof JuegoMesa juego) {
            juegoMesaDao.actualizar(juego);
        } else if (nuevo instanceof ConsolaAccesorio equipo) {
            consolaDao.actualizar(equipo);
        }
        items.set(items.indexOf(original), nuevo);
    }

    public void eliminar(ItemLudico item) throws SQLException {
        if (item instanceof Videojuego juego) {
            videojuegoDao.eliminar(juego);
        } else if (item instanceof JuegoMesa juego) {
            juegoMesaDao.eliminar(juego);
        } else if (item instanceof ConsolaAccesorio equipo) {
            consolaDao.eliminar(equipo);
        }
        items.remove(item);
    }

    public void validarReglas(ItemLudico nuevo, ItemLudico original) {
        for (ItemLudico otro : items) {
            if (otro != original && otro.getCodigo().equals(nuevo.getCodigo())) {
                throw new IllegalArgumentException("Código: ya existe un ítem con el código " + nuevo.getCodigo() + ".");
            }
        }
        if (!nuevo.estaArrendado()) {
            return;
        }
        int delCliente = contarArrendadosPorCliente(nuevo.getCliente(), original);
        if (delCliente >= MAX_ARRENDADOS_POR_CLIENTE) {
            throw new IllegalArgumentException("Cliente: " + nuevo.getCliente().getNombre() + " ya tiene "
                    + delCliente + " ítems arrendados (máximo " + MAX_ARRENDADOS_POR_CLIENTE + " por cliente).");
        }
        int delTipo = contarArrendadosPorTipo(nuevo.getTipo(), original);
        int capacidad = nuevo.getCapacidadMaxima();
        if (delTipo >= capacidad) {
            throw new IllegalArgumentException("Capacidad: ya hay " + delTipo + " ítems de tipo "
                    + nuevo.getTipo() + " arrendados a la vez (máximo " + capacidad + ").");
        }
    }

    public int contarArrendadosPorCliente(Cliente cliente, ItemLudico excluido) {
        int total = 0;
        for (ItemLudico item : items) {
            if (item != excluido && item.estaArrendado() && item.getCliente().equals(cliente)) {
                total++;
            }
        }
        return total;
    }

    public int contarArrendadosPorCliente(Cliente cliente) {
        return contarArrendadosPorCliente(cliente, null);
    }

    public int contarArrendadosPorTipo(String tipo, ItemLudico excluido) {
        int total = 0;
        for (ItemLudico item : items) {
            if (item != excluido && item.estaArrendado() && item.getTipo().equals(tipo)) {
                total++;
            }
        }
        return total;
    }

    public int calcularCostoFinal(ItemLudico item) {
        if (item.estaArrendado() && contarArrendadosPorCliente(item.getCliente()) >= ITEMS_PARA_DESCUENTO) {
            return item.calcularCosto(PORCENTAJE_DESCUENTO);
        }
        return item.calcularCosto();
    }
}
