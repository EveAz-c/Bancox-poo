package modelo.cuentas;

import modelo.personas.Cliente;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de CuentaAhorro: límite de retiros mensuales e interés mensual.
 */
class CuentaAhorroTest {

    private Cliente nuevoCliente() {
        return new Cliente("Ana", "López", "2280000000", "ana@correo.com", "Calle 1", "LOPA060101", LocalDate.of(2006, 1, 1));
    }

    @Test
    void permiteCincoRetirosYRechazaElSexto() {
        CuentaAhorro cuenta = new CuentaAhorro("CA-1", nuevoCliente(), 1000, 0.05);
        for (int i = 0; i < 5; i++) {
            assertTrue(cuenta.retirar(10));
        }
        // El saldo alcanza (950): el sexto se rechaza por el límite, no por falta de dinero.
        assertFalse(cuenta.retirar(10));
        assertEquals(950, cuenta.consultarSaldo(), 0.001);
    }

    @Test
    void unRetiroRechazadoNoGastaUnRetiroDelMes() {
        CuentaAhorro cuenta = new CuentaAhorro("CA-1", nuevoCliente(), 100, 0.05);
        assertFalse(cuenta.retirar(500));      // no alcanza
        for (int i = 0; i < 5; i++) {
            assertTrue(cuenta.retirar(10));    // siguen disponibles los 5
        }
    }

    @Test
    void rechazaRetiroMayorAlSaldo() {
        CuentaAhorro cuenta = new CuentaAhorro("CA-1", nuevoCliente(), 100, 0.05);
        assertFalse(cuenta.retirar(100.01));
        assertTrue(cuenta.retirar(100));
        assertEquals(0, cuenta.consultarSaldo(), 0.001);
    }

    @Test
    void calculaInteresMensual() {
        CuentaAhorro cuenta = new CuentaAhorro("CA-1", nuevoCliente(), 12000, 0.12);
        assertEquals(120, cuenta.calcularInteres(), 0.001);   // 12000 * 0.12 / 12
    }

    @Test
    void rechazaTasaNegativa() {
        assertThrows(IllegalArgumentException.class,
                () -> new CuentaAhorro("CA-1", nuevoCliente(), 100, -0.01));
    }
}
