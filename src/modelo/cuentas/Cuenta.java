package modelo.cuentas;

import java.time.LocalDate;
import modelo.personas.Cliente;

/**
 * Cuenta bancaria. Reúne el saldo, el estado, el titular y el historial que comparten
 * todos los tipos de cuenta.
 */
public abstract class Cuenta {
    protected String numeroCuenta;
    protected double saldo;
    protected LocalDate fechaApertura;
    protected EstadoCuenta estado;
    private static int totalCuentas = 0;
    protected Cliente titular;
    protected HistorialMovimientos historial;

    /** Crea una cuenta sin datos. */
    public Cuenta() {
    }

    /**
     * Crea una cuenta activa, con fecha de apertura de hoy y un historial vacío.
     *
     * @param numeroCuenta número de la cuenta
     * @param titular cliente dueño de la cuenta
     * @param saldoInicial saldo con el que se abre
     */
    public Cuenta(String numeroCuenta, Cliente titular, double saldoInicial) {
        this.numeroCuenta = numeroCuenta;
        this.titular = titular;
        this.saldo = saldoInicial;
        this.estado = EstadoCuenta.ACTIVA;
        this.fechaApertura = LocalDate.now();
        this.historial = new HistorialMovimientos(numeroCuenta);
        totalCuentas++;
    }

    /**
     * Obtiene el estado de la cuenta.
     *
     * @return estado actual
     */
    public EstadoCuenta getEstado() {
        return estado;
    }

    /**
     * Abona dinero a la cuenta.
     *
     * @param monto cantidad por abonar
     * @return {@code true} si la cuenta está activa y el monto es mayor a cero
     */
    public boolean depositar(double monto) {
        if (estado==EstadoCuenta.ACTIVA && monto>0){
            saldo+=monto;
            return true;
        }
        return false;
    }

    /**
     * Retira dinero si la cuenta está activa, el monto es mayor a cero y la regla del
     * tipo de cuenta lo permite.
     *
     * @param monto cantidad por retirar
     * @return {@code true} si se realizó el retiro
     */
    public boolean retirar(double monto) {
        if (estado != EstadoCuenta.ACTIVA || monto <= 0){
            return false;
        }
        if(!puedeRetirar(monto)){
            return false;
        }
        saldo-=monto;
        return true;
    }

    /**
     * Consulta el saldo.
     *
     * @return el saldo, o cero si la cuenta no está activa
     */
    public double consultarSaldo() {
        if(estado==EstadoCuenta.ACTIVA){
            return saldo;
        }
        return 0;
    }

    /**
     * Cambia el estado de la cuenta.
     *
     * @param nuevo estado que tendrá la cuenta
     */
    public void cambiarEstado(EstadoCuenta nuevo) {
        estado = nuevo;
    }

    /**
     * Indica si la cuenta puede recibir un abono.
     *
     * @param monto cantidad por recibir
     * @return {@code true} si está activa y el monto es mayor a cero
     */
    public boolean puedeRecibir(double monto) {
        return estado == EstadoCuenta.ACTIVA && monto > 0;
    }

    /**
     * Calcula el interés según el tipo de cuenta. No modifica el saldo.
     *
     * @return interés generado
     */
    public abstract double calcularInteres();

    /**
     * Regla de retiro propia de cada tipo de cuenta.
     *
     * @param monto cantidad por retirar
     * @return {@code true} si la regla permite el retiro
     */
    protected abstract boolean puedeRetirar(double monto);

    /**
     * Describe la cuenta.
     *
     * @return número, saldo, fecha de apertura y estado
     */
    @Override
    public String toString() {
        return "Cuenta{" + "numeroCuenta=" + numeroCuenta + ", saldo=" + saldo + ", fechaApertura=" + fechaApertura + ", estado=" + estado + "}";
    }

    /**
     * Obtiene el número de la cuenta.
     *
     * @return número de cuenta
     */
    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    /**
     * Obtiene el titular.
     *
     * @return cliente dueño de la cuenta
     */
    public Cliente getTitular() {
        return titular;
    }

    /**
     * Obtiene el historial de la cuenta.
     *
     * @return historial de movimientos
     */
    public HistorialMovimientos getHistorial() {
        return historial;
    }
}
