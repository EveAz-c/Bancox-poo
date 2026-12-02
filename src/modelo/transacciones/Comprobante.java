package modelo.transacciones;

import java.time.LocalDateTime;

/** Comprobante de una transacción, con folio consecutivo. */
public class Comprobante {
    private int folio;
    private LocalDateTime fechaEmision;
    private Transaccion transaccion;
    private static int totalEmitidos = 0;
    private double montoTotal = 0;
    private double comision = 0;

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
        if (transaccion instanceof Comisionable operacion) {
            this.comision = operacion.calcularComision();
        }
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

    /**
     * Obtiene el folio.
     *
     * @return número de folio
     */
    public int getFolio() {
        return folio;
    }

}
