package com.miguel.tienda.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Clase de utilidad con métodos de cálculo de descuentos.
// Patrón "Utility Class": todos los métodos son STATIC, nadie instancia esta clase.
// Por eso el constructor es PRIVATE — si alguien intenta hacer "new DescuentoUtil()"
// el compilador le dará un error. La clase existe solo para agrupar funciones relacionadas.
//
// Los métodos static pertenecen a la CLASE, no a un objeto.
// Se llaman directamente: DescuentoUtil.aplicarVip(precio) — sin crear ningún objeto.
// Úsalos cuando la función es pura: solo depende de sus parámetros y no guarda estado.
public class DescuentoUtil {

    // Constantes de descuento definidas como static final:
    // static → pertenecen a la clase, no a ninguna instancia.
    // final → no se pueden modificar una vez asignadas (inmutables).
    // Centralizar los valores aquí evita números mágicos dispersos por el código.
    private static final BigDecimal DESCUENTO_VIP = new BigDecimal("0.15");       // 15%
    private static final BigDecimal DESCUENTO_TEMPORADA = new BigDecimal("0.10"); // 10%

    // Constructor privado: impide que nadie haga "new DescuentoUtil()".
    // Esta clase no tiene estado, no tiene sentido instanciarla.
    private DescuentoUtil() {}

    // Aplica un descuento VIP del 15% al precio recibido.
    // BigDecimal.ONE.subtract(DESCUENTO_VIP) = 1 - 0.15 = 0.85
    // precio.multiply(0.85) = precio * 0.85 → precio con 15% de descuento.
    // setScale(2, HALF_UP) → redondea a 2 decimales (ej: 19.995 → 20.00).
    public static BigDecimal aplicarVip(BigDecimal precio) {
        return precio.multiply(BigDecimal.ONE.subtract(DESCUENTO_VIP))
            .setScale(2, RoundingMode.HALF_UP);
    }

    // Aplica un descuento de temporada del 10% al precio recibido.
    // Mismo cálculo que aplicarVip pero con el porcentaje de temporada.
    public static BigDecimal aplicarTemporada(BigDecimal precio) {
        return precio.multiply(BigDecimal.ONE.subtract(DESCUENTO_TEMPORADA))
            .setScale(2, RoundingMode.HALF_UP);
    }

    // Versión genérica: aplica cualquier porcentaje de descuento.
    // porcentaje debe estar entre 0 (sin descuento) y 1 (100% de descuento).
    // Valida el rango antes de calcular para evitar resultados absurdos (precio negativo).
    public static BigDecimal aplicar(BigDecimal precio, BigDecimal porcentaje) {
        if (porcentaje.compareTo(BigDecimal.ZERO) < 0 || porcentaje.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("El porcentaje debe estar entre 0 y 1");
        }
        return precio.multiply(BigDecimal.ONE.subtract(porcentaje))
            .setScale(2, RoundingMode.HALF_UP);
    }
}
