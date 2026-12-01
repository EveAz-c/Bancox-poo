package modelo.transacciones;

import modelo.cuentas.Cuenta;

import java.time.LocalDateTime;

/** Abono a una cuenta. La comisión se descuenta del monto depositado. */
public class Deposito extends Transaccion implements Comisionable {
    private Canal canal;

    /** Crea un depósito sin datos. */
    public Deposito() {
    }

    /**
     * Crea un depósito pendiente.
     *
     * @param monto cantidad por depositar
     * @param cuentaOrigen cuenta que recibe el dinero
     * @param canal canal de la operación
     */
    public Deposito(double monto, Cuenta cuentaOrigen, Canal canal) {
        super(monto, cuentaOrigen);
        this.canal = canal;
    }

    /** Abona el monto menos la comisión. Si la cuenta lo rechaza, queda rechazado. */
    @Override
    public void ejecutar() {
        if (estado != EstadoTransaccion.PENDIENTE) return;

        double total = monto-calcularComision();
        if(cuentaOrigen.depositar(total)) {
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
     * Describe el depósito.
     *
     * @return canal utilizado
     */
    @Override
    public String toString() {
        return "Deposito{" + "medio=" + canal + "}";
    }

}
