package servicios;

import entidades.LineaPedido;
import entidades.Pedido;
import entidades.Producto;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class GestionServicio {
    private List<Producto> inventario = new ArrayList<>();
    private List<Pedido> pedidos = new ArrayList<>();

    // --- Métodos para Productos ---

    public void agregarProducto(Producto producto) {
        inventario.add(producto);
    }

    public List<Producto> listarProductos() {
        return new ArrayList<>(inventario);
    }

    public Optional<Producto> buscarProductoPorId(int id) {
        return inventario.stream()
                .filter(p -> p.getId() == id)
                .findFirst();
    }
    public List<Producto> buscarProductoPorNombre(String nombre) {
        String nombreBusquedaLower = nombre.toLowerCase();
        return inventario.stream()
                .filter(p -> p.getNombre().toLowerCase().contains(nombreBusquedaLower))
                .collect(Collectors.toList());
    }

    public boolean eliminarProducto(int id) {
        return inventario.removeIf(p -> p.getId() == id);
    }

    // --- Métodos para Pedidos ---

    public Pedido crearPedido() {
        return new Pedido();
    }

    public void confirmarPedido(Pedido pedido) {
        for (LineaPedido linea : pedido.getLineasPedido()) {
            Producto producto = linea.getProducto();
            int nuevaCantidad = producto.getStock() - linea.getCantidad();
            producto.setStock(nuevaCantidad);
        }
        pedidos.add(pedido);
    }

    public List<Pedido> listarPedidos() {
        return new ArrayList<>(pedidos);
    }
}
