package modelo.cuentas;

import modelo.personas.Cliente;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class CuentaCorrienteTest {

    @Test
    void retiraDentroDelSobregiro() {
        // 1. Preparar
        Cliente c = new Cliente("Andy", "Corro", "2280000000", "micorreo@gmail.com", "Mi casa", "Mi Curp", LocalDate.of(2006, 11, 26));
        CuentaCorriente cuenta = new CuentaCorriente("CC-1", c, 100, 300);

        // 2. Ejecutar
        boolean resultado = cuenta.retirar(300);

        // 3. Comprobar
        assertTrue(resultado);
        assertEquals(-200, cuenta.getSaldo(), 0.001);
    }

    @Test
    void rechazaRetiroQueExcedeSobregiro() {
        Cliente c = new Cliente ("Andy", "Corro-Quezada", "222222222", "micorreo@gmail.com","Mi otra casa", "MiCurp", LocalDate.of(2006, 11, 26));
        CuentaCorriente cuenta = new  CuentaCorriente("CC-1", c, 100, 300);
        boolean resultado = cuenta.retirar(500);
        assertFalse(resultado);
        assertEquals(100, cuenta.getSaldo(), 0.0001);
    }


}