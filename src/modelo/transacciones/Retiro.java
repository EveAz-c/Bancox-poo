package modelo.transacciones;

import java.time.LocalDateTime;
import modelo.cuentas.Cuenta;

/** Cargo a una cuenta. La comisión se cobra además del monto retirado. */
public class Retiro extends Transaccion implements Comisionable {
    private Canal canal;

    /**
     * Crea un retiro pendiente.
     *
     * @param monto cantidad por retirar
     * @param cuentaOrigen cuenta de la que sale el dinero
     * @param canal canal de la operación
     */
    public Retiro(double monto, Cuenta cuentaOrigen, Canal canal) {
        super(monto, cuentaOrigen);
        this.canal = canal;
    }

    /** Retira el monto más la comisión. Si la cuenta lo rechaza, queda rechazado. */
    @Override
    public void ejecutar() {
        if (estado != EstadoTransaccion.PENDIENTE) return;

        double total = monto+calcularComision();
        if (cuentaOrigen.retirar(total)) {
            estado = EstadoTransaccion.APLICADA;
            comprobante = new Comprobante(this);
        } else {
            estado = EstadoTransaccion.RECHAZADA;
        }
        fechaHora = LocalDateTime.now();
    }

    /**
     * Calcula la comisión según el canal.
     *
     * @return monto por el porcentaje del canal
     */
    @Override
    public double calcularComision() {
        return monto*canal.getPorcentaje();
    }

    /**
     * Describe el retiro.
     *
     * @return canal utilizado
     */
    @Override
    public String toString() {
        return "Retiro{" + "canal=" + canal + "}";
    }

}
