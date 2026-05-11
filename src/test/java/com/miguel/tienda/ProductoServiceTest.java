package com.miguel.tienda;

import com.miguel.tienda.domain.Categoria;
import com.miguel.tienda.domain.Producto;
import com.miguel.tienda.dto.ProductoRequest;
import com.miguel.tienda.dto.ProductoResponse;
import com.miguel.tienda.exception.RecursoNoEncontradoException;
import com.miguel.tienda.repository.CategoriaRepository;
import com.miguel.tienda.repository.ProductoRepository;
import com.miguel.tienda.service.ProductoService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

// @ExtendWith(MockitoExtension.class): activa Mockito en este test de JUnit 5.
// A diferencia de @SpringBootTest, NO levanta el contexto de Spring ni conecta a ninguna BD.
// Esto hace los tests muy rápidos (milisegundos) porque solo prueba la lógica del service.
// Mockito crea "dobles" (mocks) de los repositorios para simular su comportamiento.
@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    // @Mock: Mockito crea un objeto falso (doble) de ProductoRepository.
    // Este mock no hace nada por defecto — devuelve null, 0, listas vacías...
    // Tú defines su comportamiento con when(...).thenReturn(...) en cada test.
    // El repositorio real necesitaría una BD real — el mock nos permite probarlo sin BD.
    @Mock
    private ProductoRepository productoRepository;

    // Mock del repositorio de categorías — mismo concepto.
    @Mock
    private CategoriaRepository categoriaRepository;

    // @InjectMocks: Mockito crea una instancia REAL de ProductoService
    // e inyecta automáticamente los mocks declarados con @Mock en su constructor.
    // Es como si hicieras: new ProductoService(productoRepository, categoriaRepository)
    // pero con los mocks en lugar de los repositorios reales.
    @InjectMocks
    private ProductoService productoService;

    // Objetos de prueba reutilizables en todos los tests.
    private Categoria categoria;
    private Producto producto;

    // @BeforeEach: este método se ejecuta ANTES de cada test.
    // Inicializa objetos frescos para que un test no afecte al siguiente.
    @BeforeEach
    void setUp() {
        categoria = new Categoria("Tecnología", "Gadgets");
        producto = new Producto("Ratón gaming", "12000 DPI", new BigDecimal("59.99"), 10, categoria);
    }

    // @Test: marca este método como un caso de prueba que JUnit ejecutará.
    // @DisplayName: nombre legible que aparece en el reporte de tests — describe el escenario.
    @Test
    @DisplayName("listarTodos — devuelve todos los productos como DTO")
    void listarTodos_retornaLista() {
        // ARRANGE (preparar): definimos qué devuelve el mock cuando se llama a findAll().
        // when(...).thenReturn(...): "cuando se llame a findAll(), devuelve esta lista".
        // El repositorio real haría una query SQL — el mock la simula devolviendo datos fijos.
        when(productoRepository.findAll()).thenReturn(List.of(producto));

        // ACT (actuar): llamamos al método que queremos probar.
        List<ProductoResponse> resultado = productoService.listarTodos();

        // ASSERT (verificar): comprobamos que el resultado es el esperado.
        // AssertJ permite encadenar aserciones de forma legible.
        // hasSize(1): la lista debe tener exactamente 1 elemento.
        assertThat(resultado).hasSize(1);
        // El nombre del DTO debe coincidir con el nombre del producto mock.
        assertThat(resultado.get(0).nombre()).isEqualTo("Ratón gaming");
        // isEqualByComparingTo: comparación exacta de BigDecimal (evita problemas de escala).
        assertThat(resultado.get(0).precio()).isEqualByComparingTo("59.99");
    }

    @Test
    @DisplayName("buscarPorId — lanza RecursoNoEncontradoException cuando el id no existe")
    void buscarPorId_lanzaExcepcion_cuandoNoExiste() {
        // El mock devuelve Optional.empty() simulando que el producto no existe en la BD.
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        // assertThatThrownBy: verifica que la lambda lanza una excepción.
        // isInstanceOf: verifica el tipo exacto de la excepción.
        // hasMessageContaining: verifica que el mensaje incluye el ID buscado.
        assertThatThrownBy(() -> productoService.buscarPorId(99L))
            .isInstanceOf(RecursoNoEncontradoException.class)
            .hasMessageContaining("99");
    }

    @Test
    @DisplayName("buscarPorId — retorna el DTO cuando el producto existe")
    void buscarPorId_retornaDTO_cuandoExiste() {
        // El mock simula que el producto con id=1 existe en la BD.
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        ProductoResponse response = productoService.buscarPorId(1L);

        // Verificamos que el DTO tiene los datos correctos del producto.
        assertThat(response.nombre()).isEqualTo("Ratón gaming");
        assertThat(response.stock()).isEqualTo(10);
    }

    @Test
    @DisplayName("crear — guarda el producto y retorna el DTO correcto")
    void crear_guardaProductoCorrectamente() {
        // Creamos el DTO de entrada que enviaría el cliente.
        ProductoRequest request = new ProductoRequest("Teclado", "Mecánico switches rojos", new BigDecimal("89.99"), 5, null);

        // El mock simula lo que haría save(): devuelve la entidad "guardada".
        // any(Producto.class): acepta cualquier Producto como argumento (no sabemos el ID exacto).
        Producto guardado = new Producto("Teclado", "Mecánico switches rojos", new BigDecimal("89.99"), 5, null);
        when(productoRepository.save(any(Producto.class))).thenReturn(guardado);

        ProductoResponse response = productoService.crear(request);

        // Verificamos los datos del DTO devuelto.
        assertThat(response.nombre()).isEqualTo("Teclado");
        assertThat(response.precio()).isEqualByComparingTo("89.99");

        // verify: comprueba que save() fue llamado exactamente 1 vez con cualquier Producto.
        // Esto verifica que el service realmente persistió el producto.
        verify(productoRepository, times(1)).save(any(Producto.class));
    }

    @Test
    @DisplayName("eliminar — lanza excepción si el producto no existe")
    void eliminar_lanzaExcepcion_cuandoNoExiste() {
        // El mock indica que el producto con id=55 no existe.
        when(productoRepository.existsById(55L)).thenReturn(false);

        // Verificamos que se lanza la excepción correcta.
        assertThatThrownBy(() -> productoService.eliminar(55L))
            .isInstanceOf(RecursoNoEncontradoException.class);

        // verify con never(): comprobamos que deleteById NUNCA se llamó.
        // Si el producto no existe, no debe intentar borrarlo.
        verify(productoRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("reducirStock — lanza StockInsuficienteException cuando no hay stock")
    void reducirStock_lanzaExcepcion_cuandoStockInsuficiente() {
        // Este test prueba directamente la lógica de la entidad Producto, no el service.
        // Creamos un producto con stock 0 — cualquier intento de reducirlo debe fallar.
        Producto sinStock = new Producto("Effective Java", "Joshua Bloch", new BigDecimal("45.00"), 0, null);

        // Verificamos que reducirStock(1) lanza la excepción correcta con el mensaje esperado.
        assertThatThrownBy(() -> sinStock.reducirStock(1))
            .isInstanceOf(com.miguel.tienda.exception.StockInsuficienteException.class)
            .hasMessageContaining("Stock insuficiente");
    }
}
