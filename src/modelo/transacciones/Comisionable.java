package modelo.transacciones;

// INTERFAZ: contrato que cumplen las operaciones que cobran comisión.
/** Operación que genera una comisión. */
public interface Comisionable {
    /**
     * Calcula la comisión de la operación.
     *
     * @return monto de la comisión
     */
    double calcularComision();
}
