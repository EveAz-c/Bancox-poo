package modelo.transacciones;

/** Canal por el que se hace una operación, con su porcentaje de comisión. */
public enum Canal {
    /** Cajero de otro banco: 5 % de comisión. */
    CAJERO_EXTERNO(0.05),
    /** Cajero del banco: sin comisión. */
    CAJERO_PROPIO(0),
    /** Transferencia entre cuentas: 1 % de comisión. */
    TRANSFERENCIA(0.01);

    private final double porcentaje;

    /**
     * Asigna el porcentaje de comisión del canal.
     *
     * @param porcentaje porcentaje en decimal
     */
    Canal(double porcentaje){
        this.porcentaje=porcentaje;
    }

    /**
     * Obtiene el porcentaje de comisión.
     *
     * @return porcentaje en decimal
     */
    public double getPorcentaje(){
        return porcentaje;
    }
}
