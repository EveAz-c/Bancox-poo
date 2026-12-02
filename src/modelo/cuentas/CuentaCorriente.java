package modelo.cuentas;

import modelo.personas.Cliente;

/** Cuenta corriente: permite sobregiro, no genera interés y cobra comisión de manejo. */
public class CuentaCorriente extends Cuenta {
    private double limiteSobregiro;
    private static final double COMISION_MANEJO = 100;

    /** Crea una cuenta corriente sin datos. */
    public CuentaCorriente() {
    }

    /**
     * Crea una cuenta corriente.
     *
     * @param numeroCuenta número de la cuenta
     * @param titular cliente dueño de la cuenta
     * @param saldoInicial saldo con el que se abre
     * @param limiteSobregiro cantidad que el saldo puede quedar por debajo de cero
     */
    public CuentaCorriente(String numeroCuenta, Cliente titular, double saldoInicial, double limiteSobregiro) {
        super(numeroCuenta, titular, saldoInicial);
        if (limiteSobregiro < 0) {
            throw new IllegalArgumentException("El límite de sobregiro no puede ser negativo");
        }
        this.limiteSobregiro = limiteSobregiro;
    }

    /**
     * La cuenta corriente no genera interés.
     *
     * @return siempre cero
     */
    @Override
    public double calcularInteres() {
        return 0;
    }

    // POLIMORFISMO:
    /**
     * Permite retirar hasta el saldo más el límite de sobregiro.
     *
     * @param monto cantidad por retirar
     * @return {@code true} si se permite el retiro
     */
    @Override
    protected boolean puedeRetirar(double monto) {
        return monto <= saldo + limiteSobregiro;
    }

    /**
     * Retira la comisión de manejo.
     *
     * @return la cantidad cobrada, o cero si no se pudo cobrar
     */
    public double cobrarComisionManejo() {
        if(!retirar(COMISION_MANEJO)) return 0;
        return COMISION_MANEJO;
    }

}
