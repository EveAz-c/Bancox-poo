package modelo.cuentas;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.transacciones.Transaccion;

public class HistorialMovimientos {
    private String numeroCuenta;
    private List<Transaccion> movimientos = new ArrayList<>();

    public HistorialMovimientos(String numeroCuenta) {
        this.numeroCuenta = numeroCuenta;
    }

    public void registrar(Transaccion t) {
        movimientos.add(t);
    }

    public List<Transaccion> consultarPorFecha(LocalDate fecha) {
        List<Transaccion> transaccionesPorFecha = new ArrayList<>();
        for(Transaccion t: movimientos) {
            if (t.getFechaHora().toLocalDate().isEqual(fecha)) {
                transaccionesPorFecha.add(t);
            }
        }
        return transaccionesPorFecha;
    }

    public List<Transaccion> consultarPorFecha(LocalDate desde, LocalDate hasta) {
        List<Transaccion> transaccionesPorFecha = new ArrayList<>();
        for(Transaccion t: movimientos) {
            if(t.getFechaHora().toLocalDate().isBefore(hasta) && t.getFechaHora().toLocalDate().isAfter(desde) || (t.getFechaHora().toLocalDate().isEqual(desde) || t.getFechaHora().toLocalDate().isEqual(hasta))){
                transaccionesPorFecha.add(t);
            }
        }
        return transaccionesPorFecha;
    }

    public List<Transaccion> obtenerMovimientos() {
        return new ArrayList<>(movimientos);
    }

}
