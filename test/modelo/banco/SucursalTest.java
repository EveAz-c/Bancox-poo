package modelo.banco;

import excepciones.ReglaNegocioException;
import modelo.personas.Cajero;
import modelo.personas.Empleado;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de Sucursal: asignación, búsqueda y remoción de empleados.
 */
class SucursalTest {

    private Cajero cajero(String numero) {
        return new Cajero("Eva", "Díaz", "2283333333", "eva@banco.com", numero, "Matutino");
    }

    @Test
    void asignaYBuscaEmpleado() {
        Sucursal s = new Sucursal("S-01", "Centro", "Av. 1");
        Cajero c = cajero("C-01");
        s.asignarEmpleado(c);
        assertSame(c, s.buscarEmpleado("C-01"));
        assertNull(s.buscarEmpleado("C-99"));
    }

    @Test
    void noAsignaDosVecesAlMismoEmpleado() {
        Sucursal s = new Sucursal("S-01", "Centro", "Av. 1");
        Cajero c = cajero("C-01");
        s.asignarEmpleado(c);
        assertThrows(ReglaNegocioException.class, () -> s.asignarEmpleado(c));
    }

    @Test
    void remueveEmpleadoYElEmpleadoSigueExistiendo() {
        // AGREGACIÓN: quitarlo de la sucursal no destruye al empleado.
        Sucursal s = new Sucursal("S-01", "Centro", "Av. 1");
        Cajero c = cajero("C-01");
        s.asignarEmpleado(c);
        assertTrue(s.removerEmpleado("C-01"));
        assertFalse(s.removerEmpleado("C-01"));
        assertEquals("C-01", c.getNumeroEmpleado());
    }

    @Test
    void listarEmpleadosDevuelveUnaCopia() {
        Sucursal s = new Sucursal("S-01", "Centro", "Av. 1");
        s.asignarEmpleado(cajero("C-01"));
        List<Empleado> copia = s.listarEmpleados();
        copia.clear();
        assertEquals(1, s.listarEmpleados().size());
    }

    @Test
    void noSeCreaConDatosNulos() {
        assertThrows(IllegalArgumentException.class, () -> new Sucursal(null, "Centro", "Av. 1"));
    }
}
