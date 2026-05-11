package com.miguel.tienda;

import com.miguel.tienda.domain.*;
import com.miguel.tienda.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository  productoRepository;
    private final PedidoRepository    pedidoRepository;
    private final UsuarioRepository   usuarioRepository;
    private final PasswordEncoder     passwordEncoder;

    public DataInitializer(CategoriaRepository categoriaRepository,
                           ProductoRepository productoRepository,
                           PedidoRepository pedidoRepository,
                           UsuarioRepository usuarioRepository,
                           PasswordEncoder passwordEncoder) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository  = productoRepository;
        this.pedidoRepository    = pedidoRepository;
        this.usuarioRepository   = usuarioRepository;
        this.passwordEncoder     = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // --- Usuarios del sistema ---
        // El admin se crea siempre al arrancar (con create-drop la tabla está vacía).
        // La contraseña se hashea con BCrypt — nunca texto plano en BD.
        usuarioRepository.save(new Usuario("admin",   passwordEncoder.encode("admin123"),  "ROLE_ADMIN"));
        usuarioRepository.save(new Usuario("usuario", passwordEncoder.encode("user123"),   "ROLE_USER"));

        // --- Categorías ---
        Categoria ropa   = categoriaRepository.save(new Categoria("Ropa", "Camisetas, sudaderas y accesorios para devs"));
        Categoria tech   = categoriaRepository.save(new Categoria("Tecnología", "Gadgets, periféricos y accesorios tech"));
        Categoria libros = categoriaRepository.save(new Categoria("Libros", "Libros técnicos de programación y arquitectura"));

        // --- Productos (capturamos la referencia con ID asignado para usarla en los pedidos) ---
        Producto camiseta    = productoRepository.save(new Producto("Camiseta Java",          "100% algodón, talla S-XXL",              new BigDecimal("19.99"), 100, ropa));
        Producto taza        = productoRepository.save(new Producto("Taza Programador",       "Taza 'Powered by Caffeine' 350ml",        new BigDecimal("12.50"),  50, ropa));
        Producto sudadera    = productoRepository.save(new Producto("Sudadera Spring Boot",   "Sudadera unisex con capucha",             new BigDecimal("34.99"),  40, ropa));
        Producto raton       = productoRepository.save(new Producto("Ratón Mecánico",         "Gaming 12000 DPI, RGB, inalámbrico",      new BigDecimal("59.99"),  30, tech));
        Producto teclado     = productoRepository.save(new Producto("Teclado Mecánico",       "65%, switches rojos, retroiluminado",     new BigDecimal("89.99"),  20, tech));
        Producto auriculares = productoRepository.save(new Producto("Auriculares BT",         "Inalámbricos, 40h batería, ANC",          new BigDecimal("79.99"),  25, tech));
        Producto hub         = productoRepository.save(new Producto("Hub USB-C 7en1",         "HDMI 4K, USB-A x3, SD, PD 100W",         new BigDecimal("45.00"),  15, tech));
        Producto cleanCode   = productoRepository.save(new Producto("Clean Code",             "Robert C. Martin — imprescindible",       new BigDecimal("35.00"),  15, libros));
        Producto springBook  = productoRepository.save(new Producto("Spring in Action",       "Craig Walls — guía definitiva de Spring", new BigDecimal("42.00"),  10, libros));
                               productoRepository.save(new Producto("Effective Java",         "Joshua Bloch — referencia Java moderna",  new BigDecimal("45.00"),   0, libros));
        Producto designing   = productoRepository.save(new Producto("Designing Data-Intens.", "Martin Kleppmann — sistemas escalables",  new BigDecimal("49.00"),   8, libros));

        // --- Pedidos de ejemplo repartidos por ciudades (alimentan el mapa y las gráficas) ---
        // Madrid — 5 pedidos
        crearPedido("Carlos García",      "Madrid",    List.of(camiseta, cleanCode),      List.of(2, 1));
        crearPedido("Ana Martínez",       "Madrid",    List.of(teclado, springBook),       List.of(1, 1));
        crearPedido("Miguel Torres",      "Madrid",    List.of(raton, auriculares),        List.of(1, 1));
        crearPedido("Lucía Pérez",        "Madrid",    List.of(sudadera, taza),            List.of(1, 2));
        crearPedido("Roberto Díaz",       "Madrid",    List.of(hub, designing),            List.of(1, 1));

        // Barcelona — 4 pedidos
        crearPedido("Elena Sánchez",      "Barcelona", List.of(raton, teclado),            List.of(2, 1));
        crearPedido("David Molina",       "Barcelona", List.of(auriculares, cleanCode),    List.of(1, 2));
        crearPedido("Sara Romero",        "Barcelona", List.of(camiseta, sudadera),        List.of(3, 1));
        crearPedido("Jordi Puig",         "Barcelona", List.of(springBook, hub),           List.of(1, 1));

        // Valencia — 2 pedidos
        crearPedido("Carmen López",       "Valencia",  List.of(camiseta, taza),            List.of(1, 1));
        crearPedido("Alberto Ramos",      "Valencia",  List.of(cleanCode, designing),      List.of(1, 1));

        // Sevilla — 2 pedidos
        crearPedido("Isabel Vega",        "Sevilla",   List.of(teclado, raton),            List.of(1, 1));
        crearPedido("Fernando Ruiz",      "Sevilla",   List.of(sudadera, camiseta),        List.of(2, 1));

        // Bilbao — 1 pedido
        crearPedido("Amaia Etxebarria",   "Bilbao",    List.of(cleanCode, springBook),     List.of(1, 1));

        // Málaga — 1 pedido
        crearPedido("Manuel Morales",     "Málaga",    List.of(auriculares, hub),          List.of(1, 1));
    }

    // Crea un pedido completo, reduce el stock de cada producto y lo persiste.
    // Usamos setStock() en lugar de reducirStock() porque controlamos los datos
    // de inicialización y sabemos que no hay riesgo de stock negativo.
    private void crearPedido(String nombre, String ciudad,
                              List<Producto> productos, List<Integer> cantidades) {
        Pedido pedido = new Pedido(nombre, ciudad);

        for (int i = 0; i < productos.size(); i++) {
            Producto p = productos.get(i);
            int cantidad = cantidades.get(i);

            p.setStock(p.getStock() - cantidad);
            productoRepository.save(p);

            pedido.agregarLinea(new LineaPedido(pedido, p, cantidad));
        }

        pedido.confirmar();
        pedidoRepository.save(pedido); // cascade ALL persiste las lineas automáticamente
    }
}
