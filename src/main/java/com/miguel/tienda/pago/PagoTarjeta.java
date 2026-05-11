package com.miguel.tienda.pago;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;

// @Component: registra esta clase como un bean de Spring (un objeto gestionado por el contenedor).
// Spring la detecta en el escaneo de componentes al arrancar y la tiene disponible para inyección.
// Usamos @Component en lugar de @Service porque no es lógica de negocio pura —
// es una pieza de infraestructura (procesador de pagos).
//
// Al implementar ProcesadorPago, esta clase es una de las implementaciones del polimorfismo.
// Spring detecta automáticamente TODAS las clases que implementan ProcesadorPago
// y las inyecta juntas como List<ProcesadorPago> donde se necesiten.
@Component
public class PagoTarjeta implements ProcesadorPago {

    // Implementación del método definido en la interfaz.
    // @Override confirma que estamos implementando correctamente el contrato.
    // Si hubiera un error en el nombre del método, el compilador nos avisaría.
    @Override
    public String procesar(String clienteNombre, BigDecimal importe) {
        // En un sistema real aquí habría una llamada HTTP a la pasarela de pagos (Stripe, Redsys...).
        // En este proyecto simulamos la respuesta con un String descriptivo.
        return "[TARJETA] Cargo de " + importe + " EUR a " + clienteNombre + " procesado correctamente.";
    }

    // Devuelve el identificador de este procesador.
    // PagoController lo usa para encontrar este bean cuando el cliente pide tipo=TARJETA.
    @Override
    public String getTipo() {
        return "TARJETA";
    }
}
