package modelo.cuentas;

import modelo.personas.Cliente;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de CuentaCorriente: sobregiro, comisión de manejo e intereses.
 */
class CuentaCorrienteTest {

    private Cliente nuevoCliente() {
        return new Cliente("Ana", "López", "2280000000", "ana@correo.com", "Calle 1", "LOPA060101", LocalDate.of(2006, 1, 1));
    }

    @Test
    void retiraDentroDelSobregiro() {
        // 1. Preparar
        CuentaCorriente cuenta = new CuentaCorriente("CC-1", nuevoCliente(), 100, 300);

        // 2. Ejecutar
        boolean resultado = cuenta.retirar(300);

        // 3. Comprobar
        assertTrue(resultado);
        assertEquals(-200, cuenta.consultarSaldo(), 0.001);
    }

    @Test
    void rechazaRetiroQueExcedeSobregiro() {
        CuentaCorriente cuenta = new CuentaCorriente("CC-1", nuevoCliente(), 100, 300);
        boolean resultado = cuenta.retirar(500);
        assertFalse(resultado);
        assertEquals(100, cuenta.consultarSaldo(), 0.001);
    }

    @Test
    void cobraComisionDeManejo() {
        CuentaCorriente cuenta = new CuentaCorriente("CC-1", nuevoCliente(), 500, 0);
        assertEquals(100, cuenta.cobrarComisionManejo(), 0.001);
        assertEquals(400, cuenta.consultarSaldo(), 0.001);
    }

    @Test
    void noCobraComisionSiLaCuentaEstaBloqueada() {
        CuentaCorriente cuenta = new CuentaCorriente("CC-1", nuevoCliente(), 500, 0);
        cuenta.cambiarEstado(EstadoCuenta.BLOQUEADA);
        assertEquals(0, cuenta.cobrarComisionManejo(), 0.001);
        assertEquals(500, cuenta.consultarSaldo(), 0.001);
    }

    @Test
    void noGeneraIntereses() {
        CuentaCorriente cuenta = new CuentaCorriente("CC-1", nuevoCliente(), 10000, 0);
        assertEquals(0, cuenta.calcularInteres(), 0.001);
    }

    @Test
    void rechazaLimiteDeSobregiroNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> new CuentaCorriente("CC-1", nuevoCliente(), 100, -1));
    }
}
