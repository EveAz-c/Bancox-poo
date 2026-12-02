package modelo.cuentas;

import modelo.personas.Cliente;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de CuentaInversion: vencimiento e interés según el plazo.
 */
class CuentaInversionTest {

    private Cliente nuevoCliente() {
        return new Cliente("Ana", "López", "2280000000", "ana@correo.com", "Calle 1", "LOPA060101", LocalDate.of(2006, 1, 1));
    }

    @Test
    void noHaVencidoAlAbrirse() {
        CuentaInversion cuenta = new CuentaInversion("CI-1", nuevoCliente(), 10000, 30, 0.10);
        assertFalse(cuenta.haVencido());
    }

    @Test
    void rechazaRetiroAntesDeVencer() {
        CuentaInversion cuenta = new CuentaInversion("CI-1", nuevoCliente(), 10000, 30, 0.10);
        assertFalse(cuenta.retirar(100));
        assertEquals(10000, cuenta.consultarSaldo(), 0.001);
    }

    @Test
    void calculaInteresProporcionalAlPlazo() {
        CuentaInversion a30 = new CuentaInversion("CI-1", nuevoCliente(), 10000, 30, 0.10);
        CuentaInversion a90 = new CuentaInversion("CI-2", nuevoCliente(), 10000, 90, 0.10);
        assertEquals(82.19, a30.calcularInteres(), 0.01);    // 10000 * 0.10 * 30 / 365
        assertEquals(246.58, a90.calcularInteres(), 0.01);
    }

    @Test
    void rechazaPlazoCero() {
        assertThrows(IllegalArgumentException.class,
                () -> new CuentaInversion("CI-1", nuevoCliente(), 10000, 0, 0.10));
    }
}
