package modelo.transacciones;

import java.time.LocalDateTime;

/** Comprobante de una transacción, con folio consecutivo. */
public class Comprobante {
    protected int folio;
    protected LocalDateTime fechaEmision;
    protected Transaccion transaccion;
    private static int totalEmitidos = 0;
    protected double montoTotal = 0;
    protected double comision = 0;

    /**
     * Emite un comprobante con el siguiente folio.
     *
     * @param transaccion transacción que se comprueba
     */
    public Comprobante(Transaccion transaccion) {
        this.folio= ++totalEmitidos;
        this.fechaEmision=LocalDateTime.now();
        this.transaccion=transaccion;
        this.montoTotal=transaccion.getMontoTotal();
        this.comision = transaccion.calcularComision();
    }

    /**
     * Genera el texto imprimible del comprobante.
     *
     * @return folio, fechas, tipo, estado, monto y descripción de la transacción
     */
    public String generarTexto() {
        return "COMPROBANTE #" + folio + "\n"
                + "Fecha: " + fechaEmision + "\n"
                + "Tipo: " + transaccion.getClass().getSimpleName() + "\n"
                + "Estado: " + transaccion.getEstado() + "\n"
                + "Fecha/hora: " + transaccion.getFechaHora() + "\n"
                + "Monto: $" + transaccion.getMonto() + "\n"
                + "Comision: $" + comision + "\n"
                + "Total: $" + montoTotal + "\n"
                + transaccion;
    }

}
