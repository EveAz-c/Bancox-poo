package modelo.cuentas;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.transacciones.Transaccion;

/** Movimientos de una cuenta, con consultas completas o por fecha. */
public class HistorialMovimientos {
    private String numeroCuenta;
    private List<Transaccion> movimientos = new ArrayList<>();

    /**
     * Crea un historial vacío.
     *
     * @param numeroCuenta número de la cuenta a la que pertenece
     */
    public HistorialMovimientos(String numeroCuenta) {
        this.numeroCuenta = numeroCuenta;
    }

    /**
     * Agrega un movimiento al historial.
     *
     * @param t transacción por registrar
     */
    public void registrar(Transaccion t) {
        movimientos.add(t);
    }

    /**
     * Consulta los movimientos de un día.
     *
     * @param fecha día por consultar
     * @return movimientos de esa fecha
     */
    public List<Transaccion> consultarPorFecha(LocalDate fecha) {
        List<Transaccion> transaccionesPorFecha = new ArrayList<>();
        for(Transaccion t: movimientos) {
            if (t.getFechaHora().toLocalDate().isEqual(fecha)) {
                transaccionesPorFecha.add(t);
            }
        }
        return transaccionesPorFecha;
    }

    /**
     * Consulta los movimientos de un rango, incluidos sus extremos.
     *
     * @param desde fecha inicial
     * @param hasta fecha final
     * @return movimientos dentro del rango
     * @throws IllegalArgumentException si alguna fecha es nula o "desde" es posterior a "hasta"
     */
    public List<Transaccion> consultarPorFecha(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            throw new IllegalArgumentException("Las fechas no pueden ser nulas");
        }
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la final");
        }
        List<Transaccion> transaccionesPorFecha = new ArrayList<>();
        for (Transaccion t : movimientos) {
            LocalDate dia = t.getFechaHora().toLocalDate();
            if (!dia.isBefore(desde) && !dia.isAfter(hasta)) {
                transaccionesPorFecha.add(t);
            }
        }
        return transaccionesPorFecha;
    }

    /**
     * Obtiene todos los movimientos.
     *
     * @return copia de la lista de movimientos
     */
    public List<Transaccion> obtenerMovimientos() {
        return new ArrayList<>(movimientos);
    }

}