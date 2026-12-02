package modelo.cuentas;

import java.time.YearMonth;
import modelo.personas.Cliente;

/** Cuenta de ahorro: genera interés, no admite saldo negativo y limita el número de retiros. */
public class CuentaAhorro extends Cuenta {
    private double tasaInteres;
    private int retirosMensuales;
    private YearMonth mesDeConteo = YearMonth.now();
    private static final int LIMITE_RETIROS = 5;

    /** Crea una cuenta de ahorro sin datos. */
    public CuentaAhorro() {
    }

    /**
     * Crea una cuenta de ahorro.
     *
     * @param numeroCuenta número de la cuenta
     * @param titular cliente dueño de la cuenta
     * @param saldoInicial saldo con el que se abre
     * @param tasaInteres tasa anual en decimal, por ejemplo 0.04
     */
    public CuentaAhorro(String numeroCuenta, Cliente titular, double saldoInicial, double tasaInteres) {
        super(numeroCuenta, titular, saldoInicial);
        if (tasaInteres < 0) {
            throw new IllegalArgumentException("La tasa de interés no puede ser negativa");
        }
        this.tasaInteres = tasaInteres;
    }

    /**
     * Calcula el interés de un mes.
     *
     * @return saldo por la tasa anual, entre 12
     */
    @Override
    public double calcularInteres() {
        return saldo * tasaInteres / 12.0;
    }

    // POLIMORFISMO: cada tipo de cuenta aplica su propia regla de retiro.
    /**
     * Permite retirar si alcanza el saldo y no se llegó al límite de retiros.
     *
     * @param monto cantidad por retirar
     * @return {@code true} si se permite el retiro
     */
    @Override
    protected boolean puedeRetirar(double monto) {
        reiniciarContadorSiCambioElMes();
        return monto <= saldo && retirosMensuales < LIMITE_RETIROS;
    }

    /** Pone el contador en cero cuando ya empezó un mes distinto al que se estaba contando. */
    private void reiniciarContadorSiCambioElMes() {
        YearMonth actual = YearMonth.now();
        if (!actual.equals(mesDeConteo)) {
            mesDeConteo = actual;
            retirosMensuales = 0;
        }
    }

    /**
     * Describe la cuenta de ahorro.
     *
     * @return tasa de interés y retiros realizados
     */
    @Override
    public String toString() {
        return "CuentaAhorro{" + "tasaInteres=" + tasaInteres + ", retirosMensuales=" + retirosMensuales + "}";
    }

    /**
     * Retira dinero y cuenta el retiro. El contador se reinicia al empezar cada mes.
     *
     * @param monto cantidad por retirar
     * @return {@code true} si se realizó el retiro
     */
    @Override
    public boolean retirar(double monto) {
       reiniciarContadorSiCambioElMes();
       if (!super.retirar(monto)) return false;
       retirosMensuales++;
       return true;
    }
}
