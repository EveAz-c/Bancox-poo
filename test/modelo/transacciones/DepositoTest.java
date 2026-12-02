package modelo.transacciones;

import modelo.cuentas.CuentaCorriente;
import modelo.cuentas.EstadoCuenta;
import modelo.personas.Cliente;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de Deposito: comisión por canal, comprobante e historial.
 */
class DepositoTest {

    private CuentaCorriente nuevaCuenta(double saldo) {
        Cliente c = new Cliente("Ana", "López", "2280000000", "ana@correo.com", "Calle 1", "LOPA060101", LocalDate.of(2006, 1, 1));
        return new CuentaCorriente("CC-1", c, saldo, 0);
    }

    @Test
    void depositoAbonaElMontoMenosLaComision() {
        CuentaCorriente cuenta = nuevaCuenta(0);
        Deposito d = new Deposito(1000, cuenta, Canal.CAJERO_EXTERNO);   // 5 %
        d.ejecutar();
        assertEquals(EstadoTransaccion.APLICADA, d.getEstado());
        assertEquals(950, cuenta.consultarSaldo(), 0.001);
    }

    @Test
    void depositoAplicadoGeneraComprobanteYSeRegistraEnElHistorial() {
        CuentaCorriente cuenta = nuevaCuenta(0);
        Deposito d = new Deposito(500, cuenta, Canal.CAJERO_PROPIO);
        d.ejecutar();
        assertNotNull(d.getComprobante());
        assertEquals(1, cuenta.getHistorial().obtenerMovimientos().size());
    }

    @Test
    void depositoEnCuentaBloqueadaSeRechaza() {
        CuentaCorriente cuenta = nuevaCuenta(100);
        cuenta.cambiarEstado(EstadoCuenta.BLOQUEADA);
        Deposito d = new Deposito(500, cuenta, Canal.CAJERO_PROPIO);
        d.ejecutar();
        assertEquals(EstadoTransaccion.RECHAZADA, d.getEstado());
        assertNull(d.getComprobante());
        assertEquals(100, cuenta.consultarSaldo(), 0.001);
        assertEquals(0, cuenta.getHistorial().obtenerMovimientos().size());
    }

    @Test
    void unaTransaccionNoSeEjecutaDosVeces() {
        CuentaCorriente cuenta = nuevaCuenta(0);
        Deposito d = new Deposito(100, cuenta, Canal.CAJERO_PROPIO);
        d.ejecutar();
        d.ejecutar();
        assertEquals(100, cuenta.consultarSaldo(), 0.001);
    }

    @Test
    void noSeCreaSinCanalNiSinCuenta() {
        CuentaCorriente cuenta = nuevaCuenta(0);
        assertThrows(IllegalArgumentException.class, () -> new Deposito(100, cuenta, null));
        assertThrows(IllegalArgumentException.class, () -> new Deposito(100, null, Canal.CAJERO_PROPIO));
    }
}
