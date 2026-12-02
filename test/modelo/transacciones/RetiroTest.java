package modelo.transacciones;

import modelo.cuentas.CuentaCorriente;
import modelo.personas.Cliente;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de Retiro: se descuenta el monto más la comisión del canal.
 */
class RetiroTest {

    private CuentaCorriente nuevaCuenta(double saldo) {
        Cliente c = new Cliente("Ana", "López", "2280000000", "ana@correo.com", "Calle 1", "LOPA060101", LocalDate.of(2006, 1, 1));
        return new CuentaCorriente("CC-1", c, saldo, 0);
    }

    @Test
    void retiroDescuentaMontoMasComision() {
        CuentaCorriente cuenta = nuevaCuenta(1000);
        Retiro r = new Retiro(100, cuenta, Canal.CAJERO_EXTERNO);   // 5 % -> 105
        r.ejecutar();
        assertEquals(EstadoTransaccion.APLICADA, r.getEstado());
        assertEquals(895, cuenta.consultarSaldo(), 0.001);
        assertEquals(105, r.getMontoTotal(), 0.001);
    }

    @Test
    void retiroEnCajeroPropioNoCobraComision() {
        CuentaCorriente cuenta = nuevaCuenta(1000);
        Retiro r = new Retiro(100, cuenta, Canal.CAJERO_PROPIO);
        r.ejecutar();
        assertEquals(900, cuenta.consultarSaldo(), 0.001);
    }

    @Test
    void retiroSinFondosParaLaComisionSeRechaza() {
        CuentaCorriente cuenta = nuevaCuenta(100);
        Retiro r = new Retiro(100, cuenta, Canal.CAJERO_EXTERNO);   // necesita 105
        r.ejecutar();
        assertEquals(EstadoTransaccion.RECHAZADA, r.getEstado());
        assertNull(r.getComprobante());
        assertEquals(100, cuenta.consultarSaldo(), 0.001);
    }
}
