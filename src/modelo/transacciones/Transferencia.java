package modelo.transacciones;

import modelo.cuentas.Cuenta;

import java.time.LocalDateTime;

/** Envío de dinero de una cuenta a otra. La comisión la paga la cuenta de origen. */
public class Transferencia extends Transaccion implements Comisionable {
    private Canal canal;

    /**
     * Crea una transferencia pendiente.
     *
     * @param monto cantidad por transferir
     * @param cuentaOrigen cuenta que envía
     * @param cuentaDestino cuenta que recibe
     * @param canal canal de la operación
     */
    public Transferencia(double monto, Cuenta cuentaOrigen, Cuenta cuentaDestino, Canal canal) {
        super(monto, cuentaOrigen);
        this.cuentaDestino = cuentaDestino;
        this.canal = canal;
    }

    /**
     * Retira el monto más la comisión del origen y abona el monto al destino. Si el
     * abono falla, devuelve el dinero y queda rechazada.
     */
    @Override
    public void ejecutar() {
        if (estado != EstadoTransaccion.PENDIENTE) return;

        if (cuentaDestino == null || !cuentaDestino.puedeRecibir(monto)) {
            estado = EstadoTransaccion.RECHAZADA;
        }  else if (cuentaOrigen.retirar(monto + calcularComision())) {
           if (cuentaDestino.depositar(monto)) {
               estado = EstadoTransaccion.APLICADA;
               comprobante = new Comprobante(this);
           } else {
               cuentaOrigen.depositar(monto + calcularComision());  // reversión
               estado = EstadoTransaccion.RECHAZADA;
           }
       } else {
           estado = EstadoTransaccion.RECHAZADA;
       }
        fechaHora= LocalDateTime.now();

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
     * Describe la transferencia.
     *
     * @return canal utilizado
     */
    @Override
    public String toString() {
        return "Transferencia{" + "canal=" + canal + "}";
    }

}
