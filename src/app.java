import entidades.LineaPedido;
import entidades.Pedido;
import entidades.Producto;
import servicios.GestionServicio;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class app {
    private static final GestionServicio servicio = new GestionServicio();
    private static final Scanner scanner = new Scanner(System.in);
    public static void main(String[] args) {
        // Precargar algunos productos para demostración
        servicio.agregarProducto(new Producto("Café Premium", 12.50, 50));
        servicio.agregarProducto(new Producto("Té Verde Orgánico", 8.99, 30));
        servicio.agregarProducto(new Producto("Jugo de Naranja Natural", 5.00, 100));

        int opcion;
        do {
            mostrarMenu();
            opcion = leerOpcion(); //metodo para validar la opcion ingresada

            switch (opcion) {
                case 1:
                    agregarProducto();
                    break;
                case 2:
                    listarProductos();
                    break;
                case 3:
                    gestionarBusquedaProducto();
                    break;
                case 4:
                    eliminarProducto();
                    break;
                case 5:
                    crearPedido();
                    break;
                case 6:
                    listarPedidos();
                    break;
                case 0:
                    System.out.println("Saliendo del sistema. ¡Hasta pronto!");
                    break;
                default:
                    System.out.println("Opción no válida. Por favor, intente de nuevo.");
            }
            System.out.println(); // Espacio para mejorar la legibilidad
        } while (opcion != 0);
        scanner.close();
    }

    private static void gestionarBusquedaProducto() {
        System.out.println("\n--- Búsqueda y Actualización de Productos ---");
        System.out.println("1. Buscar por ID");
        System.out.println("2. Buscar por Nombre");
        System.out.print("Seleccione una opción de búsqueda: ");
        int opcionBusqueda = leerOpcion();

        switch (opcionBusqueda) {
            case 1:
                buscarProductoPorIdYActualizar();
                break;
            case 2:
                buscarProductoPorNombreYActualizar();
                break;
            default:
                System.out.println("Opción no válida.");
                break;
        }
    }

    private static void mostrarMenu() {
        System.out.println("===== MENÚ DE GESTIÓN DE PEDIDOS =====");
        System.out.println("1. Agregar producto");
        System.out.println("2. Listar productos");
        System.out.println("3. Buscar y/o Actualizar producto");
        System.out.println("4. Eliminar producto");
        System.out.println("5. Crear un pedido");
        System.out.println("6. Listar pedidos");
        System.out.println("0. Salir");
        System.out.print("Seleccione una opción: ");
    }

    private static int leerOpcion() {
        try {
            return scanner.nextInt();
        } catch (InputMismatchException e) {
            scanner.next(); // Limpiar el buffer de entrada
            return -1; // Retorna una opción inválida
        } finally {
            if(scanner.hasNextLine()) scanner.nextLine(); // Consumir el salto de línea residual
        }
    }

    private static void agregarProducto() {
        try {
            System.out.print("Ingrese el nombre del producto: ");
            String nombre = scanner.nextLine();
            System.out.print("Ingrese el precio del producto: ");
            double precio = scanner.nextDouble();
            System.out.print("Ingrese la cantidad en stock: ");
            int stock = scanner.nextInt();

            if (precio < 0 || stock < 0) {
                System.out.println("Error: El precio y el stock no pueden ser negativos.");
                return;
            }

            servicio.agregarProducto(new Producto(nombre, precio, stock));
            System.out.println("¡Producto agregado exitosamente!");

        } catch (InputMismatchException e) {
            System.out.println("Error: Entrada inválida. Por favor, ingrese los datos en el formato correcto.");
            scanner.nextLine(); // Limpiar el buffer
        }
    }

    private static void listarProductos() {
        List<Producto> productos = servicio.listarProductos();
        if (productos.isEmpty()) {
            System.out.println("No hay productos registrados en el inventario.");
        } else {
            System.out.println("\n--- LISTA DE PRODUCTOS ---");
            productos.forEach(System.out::println);
        }
    }

    private static void buscarProductoPorIdYActualizar() {
        //TODO crear método para buscar y actualizar producto por nombre

        System.out.print("Ingrese el ID del producto a buscar: ");
        int id = leerOpcion();
        if (id == -1) {
            System.out.println("ID no válido.");
            return;
        }

        Optional<Producto> productoOpt = servicio.buscarProductoPorId(id);
        if (productoOpt.isPresent()) {
            Producto producto = productoOpt.get();
            System.out.println("Producto encontrado: " + producto);

            System.out.print("¿Desea actualizar este producto? (s/n): ");
            String respuesta = scanner.nextLine().trim().toLowerCase();
            if (respuesta.equals("s")) {
                actualizarProducto(producto);
            }
        } else {
            System.out.println("No se encontró ningún producto con el ID " + id);
        }
    }
    private static void buscarProductoPorNombreYActualizar() {
        System.out.print("Ingrese el nombre o parte del nombre del producto a buscar: ");
        String nombreBusqueda = scanner.nextLine().trim();

        if (nombreBusqueda.isEmpty()) {
            System.out.println("El término de búsqueda no puede estar vacío.");
            return;
        }

        List<Producto> productosEncontrados = servicio.buscarProductoPorNombre(nombreBusqueda);

        if (productosEncontrados.isEmpty()) {
            System.out.println("No se encontraron productos que coincidan con '" + nombreBusqueda + "'.");
        } else {
            System.out.println("\n--- PRODUCTOS ENCONTRADOS ---");
            productosEncontrados.forEach(System.out::println);
            System.out.println("-----------------------------");

            System.out.print("\nIngrese el ID del producto que desea seleccionar de la lista (o 0 para cancelar): ");
            int idSeleccionado = leerOpcion();

            if (idSeleccionado <= 0) {
                System.out.println("Operación cancelada.");
                return;
            }

            Optional<Producto> productoSeleccionadoOpt = productosEncontrados.stream()
                    .filter(p -> p.getId() == idSeleccionado)
                    .findFirst();

            if (productoSeleccionadoOpt.isPresent()) {
                solicitarActualizacion(productoSeleccionadoOpt.get());
            } else {
                System.out.println("El ID ingresado no corresponde a ningún producto de la lista encontrada.");
            }
        }
    }
    private static void solicitarActualizacion(Producto producto) {
        System.out.print("¿Desea actualizar este producto? (s/n): ");
        String respuesta = scanner.nextLine().trim().toLowerCase();
        if (respuesta.equals("s")) {
            actualizarProducto(producto);
        } else {
            System.out.println("Actualización cancelada.");
        }
    }

    private static void actualizarProducto(Producto producto) {
        try {
            System.out.print("Ingrese el nuevo precio (deje en blanco para no cambiar): ");
            String nuevoPrecioStr = scanner.nextLine();
            if (!nuevoPrecioStr.isEmpty()) {
                double nuevoPrecio = Double.parseDouble(nuevoPrecioStr);
                if (nuevoPrecio < 0) {
                    System.out.println("El precio no puede ser negativo.");
                } else {
                    producto.setPrecio(nuevoPrecio);
                    System.out.println("Precio actualizado.");
                }
            }

            System.out.print("Ingrese el nuevo stock (deje en blanco para no cambiar): ");
            String nuevoStockStr = scanner.nextLine();
            if (!nuevoStockStr.isEmpty()) {
                int nuevoStock = Integer.parseInt(nuevoStockStr);
                if (nuevoStock < 0) {
                    System.out.println("El stock no puede ser negativo.");
                } else {
                    producto.setStock(nuevoStock);
                    System.out.println("Stock actualizado.");
                }
            }
            System.out.println("¡Producto actualizado exitosamente!");
        } catch (NumberFormatException e) {
            System.out.println("Error: Formato de número inválido.");
        }
    }


    private static void eliminarProducto() {
        System.out.print("Ingrese el ID del producto a eliminar: ");
        int id = leerOpcion();
        if (id == -1) {
            System.out.println("ID no válido.");
            return;
        }

        Optional<Producto> productoOpt = servicio.buscarProductoPorId(id);
        if (productoOpt.isPresent()) {
            System.out.println("Producto a eliminar: " + productoOpt.get());
            System.out.print("¿Está seguro de que desea eliminarlo? (s/n): ");
            String confirmacion = scanner.nextLine().trim().toLowerCase();
            if (confirmacion.equals("s")) {
                if (servicio.eliminarProducto(id)) {
                    System.out.println("Producto eliminado exitosamente.");
                } else {
                    System.out.println("Error al eliminar el producto.");
                }
            } else {
                System.out.println("Eliminación cancelada.");
            }
        } else {
            System.out.println("No se encontró ningún producto con el ID " + id);
        }
    }

    private static void crearPedido() {
        Pedido nuevoPedido = servicio.crearPedido();
        String continuar;

        do {
            listarProductos();
            System.out.print("\nIngrese el ID del producto que desea agregar al pedido: ");
            int idProducto = leerOpcion();

            Optional<Producto> productoOpt = servicio.buscarProductoPorId(idProducto);
            if (productoOpt.isPresent()) {
                Producto producto = productoOpt.get();
                System.out.println("Producto seleccionado: " + producto.getNombre() + " (Stock disponible: " + producto.getStock() + ")");
                System.out.print("Ingrese la cantidad deseada: ");
                int cantidad = leerOpcion();

                if (cantidad > 0 && cantidad <= producto.getStock()) {
                    nuevoPedido.agregarLineaPedido(new LineaPedido(producto, cantidad));
                    System.out.println("Producto agregado al pedido.");
                } else if (cantidad > producto.getStock()) {
                    System.out.println("Error: No hay suficiente stock. Stock disponible: " + producto.getStock());
                } else {
                    System.out.println("Error: La cantidad debe ser positiva.");
                }
            } else {
                System.out.println("Producto no encontrado.");
            }

            System.out.print("\n¿Desea agregar otro producto? (s/n): ");
            continuar = scanner.nextLine().trim().toLowerCase();
        } while (continuar.equals("s"));

        if (!nuevoPedido.getLineasPedido().isEmpty()) {
            System.out.println("\n--- RESUMEN DEL PEDIDO ---");
            System.out.println(nuevoPedido);
            System.out.print("\n¿Confirmar el pedido? (s/n): ");
            String confirmacion = scanner.nextLine().trim().toLowerCase();

            if (confirmacion.equals("s")) {
                servicio.confirmarPedido(nuevoPedido);
                System.out.println("¡Pedido confirmado y stock actualizado!");
            } else {
                System.out.println("Pedido cancelado.");
            }
        } else {
            System.out.println("El pedido está vacío, no se realizó ninguna acción.");
        }
    }

    private static void listarPedidos() {
        List<Pedido> pedidos = servicio.listarPedidos();
        if (pedidos.isEmpty()) {
            System.out.println("No se ha realizado ningún pedido aún.");
        } else {
            System.out.println("\n--- LISTA DE PEDIDOS REALIZADOS ---");
            pedidos.forEach(p -> {
                System.out.println(p);
                System.out.println("-------------------------------------");
            });
        }
    }
}
