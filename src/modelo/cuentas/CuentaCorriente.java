package modelo.cuentas;

import modelo.personas.Cliente;

public class CuentaCorriente extends Cuenta {
    private double limiteSobregiro;
    private static final double COMISION_MANEJO = 100;

    public CuentaCorriente() {
    }

    public CuentaCorriente(String numeroCuenta, Cliente titular, double saldoInicial, double limiteSobregiro) {
        super(numeroCuenta, titular, saldoInicial);
        this.limiteSobregiro = limiteSobregiro;
    }

    @Override
    public double calcularInteres() {
        // TODO: implementar
        return 0;
    }

    // POLIMORFISMO:
    @Override
    protected boolean puedeRetirar(double monto) {
        return monto <= saldo + limiteSobregiro;
    }

    public double cobrarComisionManejo() {
        if(!retirar(COMISION_MANEJO)) return 0;
        return COMISION_MANEJO;
    }

}
