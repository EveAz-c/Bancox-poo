package modelo.transacciones;

import java.time.LocalDateTime;
import modelo.cuentas.Cuenta;

// INTERFAZ: toda transacción cobra una comisión; cada tipo implementa calcularComision().
/** Operación de dinero sobre una cuenta. Nace pendiente y cada tipo define cómo se ejecuta. */
public abstract class Transaccion implements Comisionable {
    protected String idTransaccion;
    protected double monto;
    protected LocalDateTime fechaHora;
    protected EstadoTransaccion estado;
    private static int contador = 0;
    protected Cuenta cuentaOrigen;
    protected Cuenta cuentaDestino;
    // COMPOSICIÓN: la transacción crea su comprobante al aplicarse y lo posee.
    protected Comprobante comprobante;

    /**
     * Crea una transacción pendiente con identificador consecutivo.
     *
     * @param monto cantidad de la operación
     * @param cuentaOrigen cuenta sobre la que se opera
     */
    public Transaccion(double monto, Cuenta cuentaOrigen) {
        if (cuentaOrigen == null) {
            throw new IllegalArgumentException("La cuenta de origen no puede ser nula");
        }
        this.idTransaccion = "ID-" + (++contador);
        this.monto = monto;
        this.cuentaOrigen = cuentaOrigen;
        this.estado = EstadoTransaccion.PENDIENTE;
        this.fechaHora = LocalDateTime.now();
    }

    /** Aplica la operación y actualiza su estado. */
    public abstract void ejecutar();

    /**
     * Marca la transacción como aplicada, emite su comprobante y la registra en el
     * historial de la cuenta de origen y, si existe, de la de destino.
     */
    protected void marcarAplicada() {
        estado = EstadoTransaccion.APLICADA;
        comprobante = new Comprobante(this);
        cuentaOrigen.getHistorial().registrar(this);
        if (cuentaDestino != null) {
            cuentaDestino.getHistorial().registrar(this);
        }
    }

    /**
     * Calcula lo que mueve realmente la operación, con su comisión. Por defecto es el monto.
     *
     * @return monto total de la operación
     */
    public double getMontoTotal() {
        return monto;
    }

    /**
     * Obtiene el monto.
     *
     * @return monto de la operación
     */
    public double getMonto() {
        return monto;
    }

    /**
     * Obtiene el estado.
     *
     * @return estado actual
     */
    public EstadoTransaccion getEstado() {
        return estado;
    }

    /**
     * Obtiene el comprobante.
     *
     * @return comprobante, o {@code null} si no se aplicó
     */
    public Comprobante getComprobante() {
        return comprobante;
    }

    /**
     * Obtiene la cuenta de origen.
     *
     * @return cuenta de origen
     */
    public Cuenta getCuentaOrigen() {
        return cuentaOrigen;
    }

    /**
     * Obtiene la cuenta de destino.
     *
     * @return cuenta de destino, o {@code null} si no tiene
     */
    public Cuenta getCuentaDestino() {
        return cuentaDestino;
    }

    /**
     * Obtiene la fecha y hora.
     *
     * @return momento de creación o de la última ejecución
     */
    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    /**
     * Describe la transacción.
     *
     * @return identificador, monto, fecha y estado
     */
    @Override
    public String toString() {
        return "Transaccion{" + "idTransaccion=" + idTransaccion + ", monto=" + monto + ", fechaHora=" + fechaHora + ", estado=" + estado + "}";
    }

}
