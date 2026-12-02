package servicio;

import java.util.ArrayList;
import java.util.List;
import modelo.transacciones.Comisionable;
import modelo.transacciones.EstadoTransaccion;
import modelo.transacciones.Transaccion;

/**
 * Aplica depósitos, retiros y transferencias y lleva el registro de las comisiones de la
 * sesión. Separa esta lógica del menú de consola.
 */
public class ServicioOperaciones {
    // ASOCIACIÓN: guarda las operaciones aplicadas para sumar sus comisiones.
    protected List<Comisionable> operacionesAplicadas = new ArrayList<>();

    /**
     * Ejecuta una transacción y, si se aplicó, la registra para el total de comisiones.
     *
     * @param operacion transacción por aplicar
     * @return {@code true} si quedó aplicada; {@code false} si se rechazó
     * @throws IllegalArgumentException si la operación es nula
     */
    public boolean aplicar(Transaccion operacion) {
        if (operacion == null) {
            throw new IllegalArgumentException("La operación no puede ser nula");
        }
        operacion.ejecutar();
        if (operacion.getEstado() != EstadoTransaccion.APLICADA) {
            return false;
        }
        operacionesAplicadas.add(operacion);
        return true;
    }

    /**
     * Cuenta las operaciones aplicadas en la sesión.
     *
     * @return número de operaciones aplicadas
     */
    public int totalOperaciones() {
        return operacionesAplicadas.size();
    }

    // POLIMORFISMO: cada operación calcula su comisión según su tipo y su canal.
    /**
     * Suma las comisiones de las operaciones aplicadas.
     *
     * @return total de comisiones
     */
    public double totalComisiones() {
        double total = 0;
        for (Comisionable operacion : operacionesAplicadas) {
            total += operacion.calcularComision();
        }
        return total;
    }
}
