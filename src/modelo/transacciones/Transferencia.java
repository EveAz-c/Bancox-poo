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
        if (canal == null) {
            throw new IllegalArgumentException("El canal no puede ser nulo");
        }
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

        if (cuentaDestino == null || esLaMismaCuenta() || !cuentaDestino.puedeRecibir(monto)) {
            estado = EstadoTransaccion.RECHAZADA;
        }  else if (cuentaOrigen.retirar(monto + calcularComision())) {
           if (cuentaDestino.depositar(monto)) {
               marcarAplicada();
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
     * Indica si el origen y el destino son la misma cuenta, por referencia o por número.
     *
     * @return {@code true} si no son dos cuentas distintas
     */
    private boolean esLaMismaCuenta() {
        return cuentaOrigen == cuentaDestino
                || (cuentaOrigen != null
                    && cuentaOrigen.getNumeroCuenta() != null
                    && cuentaOrigen.getNumeroCuenta().equals(cuentaDestino.getNumeroCuenta()));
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
     * Lo que se carga a la cuenta de origen: el monto más la comisión.
     *
     * @return monto transferido con comisión
     */
    @Override
    public double getMontoTotal() {
        return monto + calcularComision();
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
