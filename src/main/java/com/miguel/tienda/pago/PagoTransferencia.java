package com.miguel.tienda.pago;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;

// @Component: Spring gestiona esta clase como bean, al igual que PagoTarjeta.
// Ambas implementaciones (PagoTarjeta y PagoTransferencia) coexisten en el contenedor.
// Spring las inyecta JUNTAS como List<ProcesadorPago> — así es como funciona
// el polimorfismo con Spring: el código cliente no sabe cuántas implementaciones existen.
@Component
public class PagoTransferencia implements ProcesadorPago {

    // Implementación alternativa del mismo contrato.
    // La firma del método es idéntica a PagoTarjeta (dictada por la interfaz),
    // pero el comportamiento interno es completamente diferente.
    // Eso es el polimorfismo: misma interfaz, comportamientos distintos.
    @Override
    public String procesar(String clienteNombre, BigDecimal importe) {
        // Una transferencia no se cobra al momento — queda pendiente de recibir.
        return "[TRANSFERENCIA] " + importe + " EUR pendiente de recibir de " + clienteNombre + ".";
    }

    // Identificador que diferencia este procesador del de tarjeta.
    // El cliente enviará tipo=TRANSFERENCIA en la URL para usar este procesador.
    @Override
    public String getTipo() {
        return "TRANSFERENCIA";
    }
}
