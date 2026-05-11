package com.miguel.tienda.controller;

import com.miguel.tienda.exception.RecursoNoEncontradoException;
import com.miguel.tienda.pago.ProcesadorPago;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

// @RestController: controller para los endpoints de pago.
// Este controller es el ejemplo más claro de polimorfismo en el proyecto.
@RestController

// @RequestMapping: URL base para los endpoints de pago.
@RequestMapping("/api/pagos")
public class PagoController {

    // Aquí está el polimorfismo con Spring:
    // En lugar de inyectar una implementación concreta (PagoTarjeta o PagoTransferencia),
    // inyectamos List<ProcesadorPago> — Spring detecta TODOS los beans que implementen
    // la interfaz ProcesadorPago y los mete en esta lista automáticamente.
    // Actualmente la lista tendrá: [PagoTarjeta, PagoTransferencia].
    // Si mañana añades PagoBizum con @Component, Spring lo añade solo sin tocar este código.
    // Eso es el principio Open/Closed de SOLID.
    private final List<ProcesadorPago> procesadores;

    // Constructor: Spring inyecta la lista con todas las implementaciones disponibles.
    public PagoController(List<ProcesadorPago> procesadores) {
        this.procesadores = procesadores;
    }

    // POST /api/pagos/procesar?cliente=Miguel&importe=59.99&tipo=TARJETA
    // Los tres parámetros llegan como query params en la URL.
    // @RequestParam extrae cada uno y lo asigna al parámetro del método correspondiente.
    @PostMapping("/procesar")
    public String procesar(
        @RequestParam String cliente,
        @RequestParam BigDecimal importe,
        @RequestParam String tipo        // el cliente indica qué tipo de pago quiere usar
    ) {
        // stream() itera la lista de procesadores.
        // filter: busca el procesador cuyo getTipo() coincide con el tipo pedido (ignora mayúsculas).
        // findFirst(): devuelve el primero que coincida envuelto en Optional.
        // orElseThrow: si ningún procesador coincide, lanza excepción → HTTP 404.
        // .procesar(): llama al método de la implementación encontrada — polimorfismo en acción.
        return procesadores.stream()
            .filter(p -> p.getTipo().equalsIgnoreCase(tipo))
            .findFirst()
            .orElseThrow(() -> new RecursoNoEncontradoException("Tipo de pago no soportado: " + tipo))
            .procesar(cliente, importe);
    }

    // GET /api/pagos/tipos — devuelve los tipos de pago disponibles.
    // Útil para que el cliente sepa qué valores puede enviar en el parámetro "tipo".
    // Genera automáticamente: ["TARJETA", "TRANSFERENCIA"] sin hardcodear nada.
    @GetMapping("/tipos")
    public List<String> tiposDisponibles() {
        // map con referencia a método: equivale a .map(p -> p.getTipo())
        return procesadores.stream().map(ProcesadorPago::getTipo).toList();
    }
}
