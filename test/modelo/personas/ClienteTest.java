package modelo.personas;

import modelo.cuentas.Cuenta;
import modelo.cuentas.CuentaAhorro;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de Cliente: mayoría de edad, CURP, cuentas y datos de contacto.
 */
class ClienteTest {

    private Cliente clienteNacidoEn(LocalDate fecha) {
        return new Cliente("Ana", "López", "2280000000", "ana@correo.com", "Calle 1", "lopa060101", fecha);
    }

    @Test
    void esMayorDeEdadConDieciochoAnos() {
        Cliente c = clienteNacidoEn(LocalDate.now().minusYears(18));
        assertTrue(c.esMayorDeEdad());
    }

    @Test
    void noEsMayorDeEdadUnDiaAntesDeCumplirDieciocho() {
        Cliente c = clienteNacidoEn(LocalDate.now().minusYears(18).plusDays(1));
        assertFalse(c.esMayorDeEdad());
    }

    @Test
    void sinFechaDeNacimientoNoEsMayorDeEdad() {
        assertFalse(clienteNacidoEn(null).esMayorDeEdad());
    }

    @Test
    void laCurpSeGuardaEnMayusculas() {
        Cliente c = clienteNacidoEn(LocalDate.of(2006, 1, 1));
        assertEquals("LOPA060101", c.getCurp());
    }

    @Test
    void getCuentasDevuelveUnaCopia() {
        Cliente c = clienteNacidoEn(LocalDate.of(2006, 1, 1));
        c.agregarCuenta(new CuentaAhorro("CA-1", c, 100, 0.05));

        List<Cuenta> copia = c.getCuentas();
        copia.clear();

        assertEquals(1, c.getCuentas().size());
    }

    @Test
    void agregarCuentaNulaLanzaExcepcion() {
        Cliente c = clienteNacidoEn(LocalDate.of(2006, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> c.agregarCuenta(null));
    }

    @Test
    void noAceptaTelefonoNiCorreoVacios() {
        Cliente c = clienteNacidoEn(LocalDate.of(2006, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> c.setTelefono(" "));
        assertThrows(IllegalArgumentException.class, () -> c.setCorreo(null));
        assertEquals("2280000000", c.getTelefono());
    }

    @Test
    void nombreCompletoYRol() {
        Cliente c = clienteNacidoEn(LocalDate.of(2006, 1, 1));
        assertEquals("Ana López", c.getNombreCompleto());
        assertEquals("Cliente", c.obtenerRol());
    }
}
