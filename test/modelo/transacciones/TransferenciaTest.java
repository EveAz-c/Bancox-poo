package modelo.transacciones;

import modelo.cuentas.CuentaCorriente;
import modelo.cuentas.EstadoCuenta;
import modelo.personas.Cliente;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de Transferencia: movimiento entre cuentas, comisión y rechazos.
 */
class TransferenciaTest {

    private Cliente cliente() {
        return new Cliente("Ana", "López", "2280000000", "ana@correo.com", "Calle 1", "LOPA060101", LocalDate.of(2006, 1, 1));
    }

    @Test
    void transfiereEntreCuentasConComision() {
        CuentaCorriente origen = new CuentaCorriente("CC-1", cliente(), 2000, 0);
        CuentaCorriente destino = new CuentaCorriente("CC-2", cliente(), 0, 0);
        Transferencia t = new Transferencia(1000, origen, destino, Canal.TRANSFERENCIA);   // 1 %
        t.ejecutar();
        assertEquals(EstadoTransaccion.APLICADA, t.getEstado());
        assertEquals(990, origen.consultarSaldo(), 0.001);    // 2000 - 1010
        assertEquals(1000, destino.consultarSaldo(), 0.001);
    }

    @Test
    void seRegistraEnLosHistorialesDeAmbasCuentas() {
        CuentaCorriente origen = new CuentaCorriente("CC-1", cliente(), 2000, 0);
        CuentaCorriente destino = new CuentaCorriente("CC-2", cliente(), 0, 0);
        new Transferencia(100, origen, destino, Canal.TRANSFERENCIA).ejecutar();
        assertEquals(1, origen.getHistorial().obtenerMovimientos().size());
        assertEquals(1, destino.getHistorial().obtenerMovimientos().size());
    }

    @Test
    void rechazaTransferirALaMismaCuenta() {
        CuentaCorriente cuenta = new CuentaCorriente("CC-1", cliente(), 2000, 0);
        Transferencia t = new Transferencia(100, cuenta, cuenta, Canal.TRANSFERENCIA);
        t.ejecutar();
        assertEquals(EstadoTransaccion.RECHAZADA, t.getEstado());
        assertEquals(2000, cuenta.consultarSaldo(), 0.001);
    }

    @Test
    void rechazaSiElDestinoEstaBloqueadoSinTocarElOrigen() {
        CuentaCorriente origen = new CuentaCorriente("CC-1", cliente(), 2000, 0);
        CuentaCorriente destino = new CuentaCorriente("CC-2", cliente(), 0, 0);
        destino.cambiarEstado(EstadoCuenta.BLOQUEADA);
        Transferencia t = new Transferencia(100, origen, destino, Canal.TRANSFERENCIA);
        t.ejecutar();
        assertEquals(EstadoTransaccion.RECHAZADA, t.getEstado());
        assertEquals(2000, origen.consultarSaldo(), 0.001);
    }

    @Test
    void rechazaSiElOrigenNoTieneFondos() {
        CuentaCorriente origen = new CuentaCorriente("CC-1", cliente(), 50, 0);
        CuentaCorriente destino = new CuentaCorriente("CC-2", cliente(), 0, 0);
        Transferencia t = new Transferencia(100, origen, destino, Canal.TRANSFERENCIA);
        t.ejecutar();
        assertEquals(EstadoTransaccion.RECHAZADA, t.getEstado());
        assertEquals(50, origen.consultarSaldo(), 0.001);
        assertEquals(0, destino.consultarSaldo(), 0.001);
    }
}
