package com.miguel.tienda.pago;

import java.math.BigDecimal;

// Interfaz que define el CONTRATO de cualquier procesador de pago.
// Una interfaz en Java es un contrato puro: define QUÉ debe hacer cada implementación,
// pero no CÓMO lo hace. Es la base del polimorfismo.
//
// Polimorfismo: el mismo método procesar() se comporta diferente según la implementación
// (PagoTarjeta lo hace de una forma, PagoTransferencia de otra).
// El código que llama a procesar() no sabe ni le importa qué implementación hay detrás.
// Esto cumple el principio Open/Closed de SOLID: puedes añadir PagoBizum, PagoPayPal...
// sin modificar el código existente — solo creas una nueva clase que implemente esta interfaz.
public interface ProcesadorPago {

    // Método que todas las implementaciones deben definir.
    // Recibe el nombre del cliente y el importe a cobrar.
    // Devuelve un String con el resultado de la operación (en un sistema real haría llamadas HTTP).
    String procesar(String clienteNombre, BigDecimal importe);

    // Identifica el tipo de pago que representa esta implementación.
    // Se usa en PagoController para encontrar el procesador correcto según lo que pide el cliente.
    String getTipo();
}
