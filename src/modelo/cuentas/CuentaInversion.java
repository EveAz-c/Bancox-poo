package modelo.cuentas;

import java.time.LocalDate;
import modelo.personas.Cliente;

/** Cuenta de inversión a plazo: no permite retiros antes de su vencimiento. */
public class CuentaInversion extends Cuenta {
    private int plazoDias;
    private double tasaAnual;
    private LocalDate fechaVencimiento;

    /** Crea una cuenta de inversión sin datos. */
    public CuentaInversion() {
    }

    /**
     * Crea una cuenta de inversión y calcula su fecha de vencimiento.
     *
     * @param numeroCuenta número de la cuenta
     * @param titular cliente dueño de la cuenta
     * @param saldoInicial saldo con el que se abre
     * @param plazoDias duración de la inversión en días
     * @param tasaAnual tasa anual en decimal, por ejemplo 0.08
     */
    public CuentaInversion(String numeroCuenta, Cliente titular, double saldoInicial, int plazoDias, double tasaAnual) {
        super(numeroCuenta, titular, saldoInicial);
        if (plazoDias <= 0) {
            throw new IllegalArgumentException("El plazo debe ser mayor a cero");
        }
        if (tasaAnual < 0) {
            throw new IllegalArgumentException("La tasa anual no puede ser negativa");
        }
        this.plazoDias = plazoDias;
        this.tasaAnual = tasaAnual;
        this.fechaVencimiento = fechaApertura.plusDays(plazoDias);
    }

    /**
     * Calcula el interés de todo el plazo.
     *
     * @return saldo por la tasa anual y los días del plazo, entre 365
     */
    @Override
    public double calcularInteres() {
        return saldo * tasaAnual * plazoDias / 365.0;
    }

    /**
     * Permite retirar si la inversión ya venció y alcanza el saldo.
     *
     * @param monto cantidad por retirar
     * @return {@code true} si se permite el retiro
     */
    @Override
    protected boolean puedeRetirar(double monto) {
        return haVencido() && monto <= saldo;
    }

    /**
     * Indica si la inversión ya venció.
     *
     * @return {@code true} desde la fecha de vencimiento
     */
    public boolean haVencido() {
        return LocalDate.now().isAfter(fechaVencimiento) || LocalDate.now().isEqual(fechaVencimiento);
    }

}
