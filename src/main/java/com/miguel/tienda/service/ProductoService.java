package com.miguel.tienda.service;

import com.miguel.tienda.domain.Categoria;
import com.miguel.tienda.domain.Producto;
import com.miguel.tienda.dto.ProductoRequest;
import com.miguel.tienda.dto.ProductoResponse;
import com.miguel.tienda.exception.RecursoNoEncontradoException;
import com.miguel.tienda.repository.CategoriaRepository;
import com.miguel.tienda.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

// @Service: marca esta clase como un bean de la capa de servicio.
// Internamente es igual a @Component pero comunica la intención — aquí vive la lógica de negocio.
// Spring la detecta al arrancar y la registra en el contenedor para inyección.
@Service
public class ProductoService {

    // Los campos son FINAL: una vez asignados en el constructor no pueden cambiar.
    // Esto garantiza que el repositorio nunca puede ser null durante la vida del objeto.
    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    // Inyección de dependencias por CONSTRUCTOR — la forma recomendada desde Spring 4.3.
    // Spring ve que el constructor necesita dos repositorios y los busca en el contenedor.
    // Ventajas sobre @Autowired en campo:
    //   1. Los campos pueden ser final (inmutabilidad garantizada).
    //   2. En los tests puedes pasar mocks directamente sin levantar Spring.
    //   3. Si falta alguna dependencia, el error ocurre al arrancar, no en tiempo de ejecución.
    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    // @Transactional(readOnly = true): abre una transacción de base de datos de solo lectura.
    // readOnly = true le dice a Hibernate que no haga "dirty checking" (no busca cambios en entidades).
    // Esto mejora el rendimiento en operaciones que solo leen datos.
    // Si algo falla dentro, la transacción hace rollback automáticamente.
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarTodos() {
        // findAll() trae todos los registros de la tabla productos.
        // stream() convierte la lista en un flujo de datos para procesarla con lambdas.
        // map(ProductoResponse::from) convierte cada entidad Producto en su DTO de respuesta.
        // toList() recoge el stream en una List inmutable (Java 16+).
        return productoRepository.findAll().stream()
            .map(ProductoResponse::from)
            .toList();
    }

    // Operación de lectura — readOnly = true para mayor rendimiento.
    @Transactional(readOnly = true)
    public ProductoResponse buscarPorId(Long id) {
        // findById devuelve Optional<Producto> — puede estar vacío si no existe.
        // orElseThrow: si el Optional está vacío, lanza la excepción que le indicas.
        // La lambda () -> new ... crea la excepción solo si hace falta (evaluación perezosa).
        // El GlobalExceptionHandler capturará RecursoNoEncontradoException y devolverá HTTP 404.
        Producto producto = productoRepository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con id: " + id));
        return ProductoResponse.from(producto);
    }

    // Busca productos por nombre con búsqueda parcial e insensible a mayúsculas.
    @Transactional(readOnly = true)
    public List<ProductoResponse> buscarPorNombre(String nombre) {
        // Delega la query JPQL definida en el repositorio con @Query.
        return productoRepository.buscarPorNombre(nombre).stream()
            .map(ProductoResponse::from)
            .toList();
    }

    // Devuelve solo los productos con stock disponible (stock > 0).
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarConStock() {
        // findByStockGreaterThan(0) usa la query derivada del repositorio.
        return productoRepository.findByStockGreaterThan(0).stream()
            .map(ProductoResponse::from)
            .toList();
    }

    // @Transactional sin readOnly: operación de escritura.
    // Si cualquier línea dentro de este método lanza una excepción, Hibernate hace ROLLBACK
    // automáticamente — ningún cambio queda a medias en la base de datos.
    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        // La categoría es opcional — puede que el JSON no traiga categoriaId.
        Categoria categoria = null;
        if (request.categoriaId() != null) {
            // Si viene categoriaId, verificamos que la categoría exista.
            // Si no existe, lanzamos excepción antes de crear el producto.
            categoria = categoriaRepository.findById(request.categoriaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada: " + request.categoriaId()));
        }

        // Creamos la entidad a partir del DTO — nunca guardamos el DTO directamente.
        Producto producto = new Producto(
            request.nombre(), request.descripcion(), request.precio(), request.stock(), categoria
        );

        // save() hace INSERT en la BD y devuelve la entidad con el ID generado asignado.
        // Convertimos la entidad guardada a DTO para devolver al cliente.
        return ProductoResponse.from(productoRepository.save(producto));
    }

    // Actualiza el precio y el stock de un producto existente.
    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        // Buscamos el producto — si no existe, excepción y rollback.
        Producto producto = productoRepository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con id: " + id));

        // Modificamos los campos sobre la entidad gestionada por JPA.
        producto.setPrecio(request.precio());
        producto.setStock(request.stock());

        // No llamamos a save() explícitamente — JPA hace "dirty checking":
        // detecta que la entidad ha cambiado y ejecuta el UPDATE automáticamente
        // al finalizar la transacción (@Transactional cierra la sesión y hace flush).
        return ProductoResponse.from(producto);
    }

    // Elimina un producto por su ID.
    @Transactional
    public void eliminar(Long id) {
        // existsById hace un SELECT COUNT — más eficiente que findById para solo comprobar existencia.
        if (!productoRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Producto no encontrado con id: " + id);
        }
        // deleteById ejecuta el DELETE en la base de datos.
        productoRepository.deleteById(id);
    }
}
