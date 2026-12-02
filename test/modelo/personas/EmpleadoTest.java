package modelo.personas;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de Empleado y sus subclases: autorización de aperturas y roles.
 */
class EmpleadoTest {

    private Cliente adulto() {
        return new Cliente("Ana", "López", "2280000000", "ana@correo.com", "Calle 1", "LOPA060101", LocalDate.of(2006, 1, 1));
    }

    private EjecutivoBancario ejecutivo() {
        return new EjecutivoBancario("Luis", "Pérez", "2281111111", "luis@banco.com", "E-01", "Créditos", 50000);
    }

    @Test
    void ejecutivoAutorizaClienteMayorDentroDeSuLimite() {
        assertTrue(ejecutivo().autorizarApertura(adulto(), 50000));
    }

    @Test
    void ejecutivoRechazaSaldoMayorASuLimite() {
        assertFalse(ejecutivo().autorizarApertura(adulto(), 50000.01));
    }

    @Test
    void ejecutivoRechazaMenorDeEdadYClienteNulo() {
        Cliente menor = new Cliente("Leo", "Ruiz", "2282222222", "leo@correo.com", "Calle 2", "RULE100101", LocalDate.now().minusYears(15));
        assertFalse(ejecutivo().autorizarApertura(menor, 100));
        assertFalse(ejecutivo().autorizarApertura(null, 100));
    }

    @Test
    void cajeroNoAutorizaAperturas() {
        // POLIMORFISMO: el cajero usa la versión de Empleado, que siempre niega.
        Empleado cajero = new Cajero("Eva", "Díaz", "2283333333", "eva@banco.com", "C-01", "Matutino");
        assertFalse(cajero.autorizarApertura(adulto(), 100));
    }

    @Test
    void laFechaDeIngresoEsElDiaDeAlta() {
        assertEquals(LocalDate.now(), ejecutivo().getFechaIngreso());
    }

    @Test
    void cadaEmpleadoInformaSuRol() {
        Empleado cajero = new Cajero("Eva", "Díaz", "2283333333", "eva@banco.com", "C-01", "Matutino");
        assertEquals("Cajero, turno Matutino", cajero.obtenerRol());
        assertTrue(ejecutivo().obtenerRol().startsWith("Ejecutivo bancario"));
    }
}
