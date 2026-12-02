package modelo.banco;

import excepciones.ReglaNegocioException;
import modelo.cuentas.CuentaAhorro;
import modelo.cuentas.CuentaCorriente;
import modelo.personas.Cliente;
import modelo.transacciones.Canal;
import modelo.transacciones.Deposito;
import modelo.transacciones.Transferencia;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de Banco: registro y baja de clientes, búsquedas, sucursales e historial.
 */
class BancoTest {

    private Cliente cliente(String curp, LocalDate nacimiento) {
        return new Cliente("Ana", "López", "2280000000", "ana@correo.com", "Calle 1", curp, nacimiento);
    }

    private Cliente adulto(String curp) {
        return cliente(curp, LocalDate.of(2006, 1, 1));
    }

    @Test
    void registraYBuscaClientePorCurpSinImportarMayusculas() {
        Banco banco = new Banco("Bancox", "BAN010101AAA");
        Cliente c = adulto("LOPA060101");
        banco.registrarCliente(c);
        assertSame(c, banco.buscarCliente("lopa060101"));
        assertNull(banco.buscarCliente("NOEXISTE"));
    }

    @Test
    void rechazaClienteMenorDeEdad() {
        Banco banco = new Banco("Bancox", "BAN010101AAA");
        Cliente menor = cliente("RULE100101", LocalDate.now().minusYears(15));
        assertThrows(ReglaNegocioException.class, () -> banco.registrarCliente(menor));
    }

    @Test
    void rechazaCurpDuplicadaYClienteSinCurp() {
        Banco banco = new Banco("Bancox", "BAN010101AAA");
        banco.registrarCliente(adulto("LOPA060101"));
        assertThrows(ReglaNegocioException.class, () -> banco.registrarCliente(adulto("LOPA060101")));
        assertThrows(IllegalArgumentException.class, () -> banco.registrarCliente(adulto(null)));
    }

    @Test
    void buscaCuentaPorNumero() {
        Banco banco = new Banco("Bancox", "BAN010101AAA");
        Cliente c = adulto("LOPA060101");
        CuentaAhorro cuenta = new CuentaAhorro("CA-1", c, 100, 0.05);
        c.agregarCuenta(cuenta);
        banco.registrarCliente(c);
        assertSame(cuenta, banco.buscarCuenta("ca-1"));
        assertNull(banco.buscarCuenta("CA-999"));
    }

    @Test
    void noDaDeBajaAUnClienteConSaldoAunqueLaCuentaEsteBloqueada() {
        Banco banco = new Banco("Bancox", "BAN010101AAA");
        Cliente c = adulto("LOPA060101");
        CuentaAhorro cuenta = new CuentaAhorro("CA-1", c, 5000, 0.05);
        cuenta.cambiarEstado(modelo.cuentas.EstadoCuenta.BLOQUEADA);
        c.agregarCuenta(cuenta);
        banco.registrarCliente(c);
        assertThrows(ReglaNegocioException.class, () -> banco.eliminarCliente("LOPA060101"));
        assertNotNull(banco.buscarCliente("LOPA060101"));
    }

    @Test
    void daDeBajaAUnClienteSinSaldo() {
        Banco banco = new Banco("Bancox", "BAN010101AAA");
        Cliente c = adulto("LOPA060101");
        c.agregarCuenta(new CuentaAhorro("CA-1", c, 0, 0.05));
        banco.registrarCliente(c);
        assertTrue(banco.eliminarCliente("LOPA060101"));
        assertNull(banco.buscarCliente("LOPA060101"));
        assertFalse(banco.eliminarCliente("LOPA060101"));
    }

    @Test
    void soloEliminaCuentasCerradas() {
        Banco banco = new Banco("Bancox", "BAN010101AAA");
        Cliente c = adulto("LOPA060101");
        CuentaAhorro cuenta = new CuentaAhorro("CA-1", c, 0, 0.05);
        c.agregarCuenta(cuenta);
        banco.registrarCliente(c);
        assertThrows(ReglaNegocioException.class, () -> banco.eliminarCuenta("CA-1"));
        cuenta.cambiarEstado(modelo.cuentas.EstadoCuenta.CERRADA);
        assertTrue(banco.eliminarCuenta("CA-1"));
        assertEquals(0, c.getCuentas().size());
    }

    @Test
    void rechazaSucursalConClaveDuplicada() {
        Banco banco = new Banco("Bancox", "BAN010101AAA");
        assertNotNull(banco.crearSucursal("S-01", "Centro", "Av. 1"));
        assertThrows(ReglaNegocioException.class, () -> banco.crearSucursal("S-01", "Otra", "Av. 2"));
    }

    @Test
    void historialPorClienteNoRepiteTransferenciasEntreSusCuentas() {
        Banco banco = new Banco("Bancox", "BAN010101AAA");
        Cliente c = adulto("LOPA060101");
        CuentaCorriente a = new CuentaCorriente("CC-1", c, 1000, 0);
        CuentaCorriente b = new CuentaCorriente("CC-2", c, 0, 0);
        c.agregarCuenta(a);
        c.agregarCuenta(b);
        banco.registrarCliente(c);

        new Deposito(100, a, Canal.CAJERO_PROPIO).ejecutar();
        new Transferencia(200, a, b, Canal.TRANSFERENCIA).ejecutar();

        // La transferencia está en los dos historiales, pero se cuenta una vez.
        assertEquals(2, banco.historialPorCliente(c).size());
    }
}
