package modelo.cuentas;

import excepciones.ReglaNegocioException;
import modelo.personas.Cliente;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas del comportamiento común heredado de Cuenta
 * (se usa CuentaCorriente sin sobregiro como cuenta concreta).
 */
class CuentaTest {

    private Cliente nuevoCliente() {
        return new Cliente("Ana", "López", "2280000000", "ana@correo.com", "Calle 1", "LOPA060101", LocalDate.of(2006, 1, 1));
    }

    private Cuenta nuevaCuenta(double saldo) {
        return new CuentaCorriente("C-1", nuevoCliente(), saldo, 0);
    }

    @Test
    void depositoAumentaElSaldo() {
        Cuenta cuenta = nuevaCuenta(100);
        assertTrue(cuenta.depositar(50));
        assertEquals(150, cuenta.consultarSaldo(), 0.001);
    }

    @Test
    void rechazaDepositoCeroONegativo() {
        Cuenta cuenta = nuevaCuenta(100);
        assertFalse(cuenta.depositar(0));
        assertFalse(cuenta.depositar(-10));
        assertEquals(100, cuenta.consultarSaldo(), 0.001);
    }

    @Test
    void rechazaRetiroCeroONegativo() {
        Cuenta cuenta = nuevaCuenta(100);
        assertFalse(cuenta.retirar(0));
        assertFalse(cuenta.retirar(-50));
        assertEquals(100, cuenta.consultarSaldo(), 0.001);
    }

    @Test
    void cuentaBloqueadaNoRetiraNiRecibe() {
        Cuenta cuenta = nuevaCuenta(100);
        cuenta.cambiarEstado(EstadoCuenta.BLOQUEADA);
        assertFalse(cuenta.retirar(10));
        assertFalse(cuenta.depositar(10));
        assertFalse(cuenta.puedeRecibir(10));
    }

    @Test
    void cuentaBloqueadaPuedeReactivarse() {
        Cuenta cuenta = nuevaCuenta(100);
        cuenta.cambiarEstado(EstadoCuenta.BLOQUEADA);
        cuenta.cambiarEstado(EstadoCuenta.ACTIVA);
        assertEquals(EstadoCuenta.ACTIVA, cuenta.getEstado());
    }

    @Test
    void cuentaCerradaNoSeReactiva() {
        Cuenta cuenta = nuevaCuenta(0);
        cuenta.cambiarEstado(EstadoCuenta.CERRADA);
        assertThrows(ReglaNegocioException.class, () -> cuenta.cambiarEstado(EstadoCuenta.ACTIVA));
    }

    @Test
    void noSeCierraUnaCuentaConSaldo() {
        Cuenta cuenta = nuevaCuenta(100);
        assertThrows(ReglaNegocioException.class, () -> cuenta.cambiarEstado(EstadoCuenta.CERRADA));
        assertEquals(EstadoCuenta.ACTIVA, cuenta.getEstado());
    }

    @Test
    void estadoNuloLanzaExcepcion() {
        Cuenta cuenta = nuevaCuenta(100);
        assertThrows(IllegalArgumentException.class, () -> cuenta.cambiarEstado(null));
    }

    @Test
    void noSeCreaSinTitularNiConSaldoNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new CuentaCorriente("C-1", null, 100, 0));
        assertThrows(IllegalArgumentException.class, () -> new CuentaCorriente("C-1", nuevoCliente(), -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new CuentaCorriente(" ", nuevoCliente(), 100, 0));
    }

    @Test
    void polimorfismoCadaCuentaCalculaSuInteres() {
        Cliente c = nuevoCliente();
        Cuenta[] cuentas = {
                new CuentaCorriente("C-1", c, 12000, 0),
                new CuentaAhorro("C-2", c, 12000, 0.12),
                new CuentaInversion("C-3", c, 12000, 365, 0.12)
        };
        assertEquals(0, cuentas[0].calcularInteres(), 0.001);
        assertEquals(120, cuentas[1].calcularInteres(), 0.001);
        assertEquals(1440, cuentas[2].calcularInteres(), 0.001);
    }
}
