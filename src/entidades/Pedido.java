package entidades;

import java.util.ArrayList;
import java.util.List;

public class Pedido {
    private static int contadorId = 1;
    private int id;
    private List<LineaPedido> lineasPedido;
    private double total;

    public Pedido() {
        this.id = contadorId++;
        this.lineasPedido = new ArrayList<>();
        this.total = 0;
    }

    public void agregarLineaPedido(LineaPedido linea) {
        this.lineasPedido.add(linea);
        this.total += linea.getSubtotal();
    }

    public int getId() {
        return id;
    }

    public List<LineaPedido> getLineasPedido() {
        return lineasPedido;
    }

    public double getTotal() {
        return total;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ID Pedido: ").append(id).append("\n");
        sb.append("Items del Pedido:\n");
        for (LineaPedido linea : lineasPedido) {
            sb.append(linea).append("\n");
        }
        sb.append("Costo Total del Pedido: $").append(String.format("%.2f", total));
        return sb.toString();
    }
}
