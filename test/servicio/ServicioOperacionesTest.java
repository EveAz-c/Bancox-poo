package servicio;

import modelo.cuentas.CuentaCorriente;
import modelo.personas.Cliente;
import modelo.transacciones.Canal;
import modelo.transacciones.Deposito;
import modelo.transacciones.Retiro;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de ServicioOperaciones: solo cuenta y suma comisiones de operaciones aplicadas.
 */
class ServicioOperacionesTest {

    private CuentaCorriente nuevaCuenta(double saldo) {
        Cliente c = new Cliente("Ana", "López", "2280000000", "ana@correo.com", "Calle 1", "LOPA060101", LocalDate.of(2006, 1, 1));
        return new CuentaCorriente("CC-1", c, saldo, 0);
    }

    @Test
    void sumaLasComisionesDeLasOperacionesAplicadas() {
        CuentaCorriente cuenta = nuevaCuenta(1000);
        ServicioOperaciones servicio = new ServicioOperaciones();
        assertTrue(servicio.aplicar(new Retiro(100, cuenta, Canal.CAJERO_EXTERNO)));     // comisión 5
        assertTrue(servicio.aplicar(new Deposito(1000, cuenta, Canal.CAJERO_EXTERNO)));  // comisión 50
        assertEquals(2, servicio.totalOperaciones());
        assertEquals(55, servicio.totalComisiones(), 0.001);
    }

    @Test
    void noCuentaLasOperacionesRechazadas() {
        CuentaCorriente cuenta = nuevaCuenta(10);
        ServicioOperaciones servicio = new ServicioOperaciones();
        assertFalse(servicio.aplicar(new Retiro(100, cuenta, Canal.CAJERO_EXTERNO)));
        assertEquals(0, servicio.totalOperaciones());
        assertEquals(0, servicio.totalComisiones(), 0.001);
    }

    @Test
    void operacionNulaLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new ServicioOperaciones().aplicar(null));
    }
}
