package modelo.cuentas;

import modelo.personas.Cliente;
import modelo.transacciones.Canal;
import modelo.transacciones.Deposito;
import modelo.transacciones.Transaccion;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de HistorialMovimientos: registro, consultas por fecha y copia defensiva.
 */
class HistorialMovimientosTest {

    private Cuenta nuevaCuenta() {
        Cliente c = new Cliente("Ana", "López", "2280000000", "ana@correo.com", "Calle 1", "LOPA060101", LocalDate.of(2006, 1, 1));
        return new CuentaCorriente("CC-1", c, 1000, 0);
    }

    @Test
    void registraMovimientos() {
        Cuenta cuenta = nuevaCuenta();
        HistorialMovimientos historial = new HistorialMovimientos();
        historial.registrar(new Deposito(100, cuenta, Canal.CAJERO_PROPIO));
        historial.registrar(new Deposito(200, cuenta, Canal.CAJERO_PROPIO));
        assertEquals(2, historial.obtenerMovimientos().size());
    }

    @Test
    void obtenerMovimientosDevuelveUnaCopia() {
        Cuenta cuenta = nuevaCuenta();
        HistorialMovimientos historial = new HistorialMovimientos();
        historial.registrar(new Deposito(100, cuenta, Canal.CAJERO_PROPIO));

        List<Transaccion> copia = historial.obtenerMovimientos();
        copia.clear();

        // Borrar la copia no afecta al historial real.
        assertEquals(1, historial.obtenerMovimientos().size());
    }

    @Test
    void consultaPorFechaExacta() {
        Cuenta cuenta = nuevaCuenta();
        HistorialMovimientos historial = new HistorialMovimientos();
        historial.registrar(new Deposito(100, cuenta, Canal.CAJERO_PROPIO));
        LocalDate hoy = LocalDate.now();
        assertEquals(1, historial.consultarPorFecha(hoy).size());
        assertEquals(0, historial.consultarPorFecha(hoy.minusDays(1)).size());
    }

    @Test
    void consultaPorRangoIncluyeLosExtremos() {
        Cuenta cuenta = nuevaCuenta();
        HistorialMovimientos historial = new HistorialMovimientos();
        historial.registrar(new Deposito(100, cuenta, Canal.CAJERO_PROPIO));
        LocalDate hoy = LocalDate.now();
        assertEquals(1, historial.consultarPorFecha(hoy, hoy).size());
        assertEquals(1, historial.consultarPorFecha(hoy.minusDays(3), hoy).size());
        assertEquals(0, historial.consultarPorFecha(hoy.plusDays(1), hoy.plusDays(5)).size());
    }

    @Test
    void rangoInvertidoLanzaExcepcion() {
        HistorialMovimientos historial = new HistorialMovimientos();
        LocalDate hoy = LocalDate.now();
        assertThrows(IllegalArgumentException.class,
                () -> historial.consultarPorFecha(hoy, hoy.minusDays(1)));
    }
}
