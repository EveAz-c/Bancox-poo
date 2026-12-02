package modelo.cuentas;

import java.time.LocalDate;
import excepciones.ReglaNegocioException;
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
    // COMPOSICIÓN: la cuenta crea y posee su historial; si la cuenta se elimina, el historial también.
    protected HistorialMovimientos historial;

    /**
     * Crea una cuenta activa, con fecha de apertura de hoy y un historial vacío.
     *
     * @param numeroCuenta número de la cuenta
     * @param titular cliente dueño de la cuenta
     * @param saldoInicial saldo con el que se abre
     * @throws IllegalArgumentException si falta el número o el titular, o el saldo es negativo
     */
    public Cuenta(String numeroCuenta, Cliente titular, double saldoInicial) {
        if (numeroCuenta == null || numeroCuenta.isBlank()) {
            throw new IllegalArgumentException("El número de cuenta no puede estar vacío");
        }
        if (titular == null) {
            throw new IllegalArgumentException("La cuenta debe tener un titular");
        }
        if (saldoInicial < 0) {
            throw new IllegalArgumentException("El saldo inicial no puede ser negativo");
        }
        this.numeroCuenta = numeroCuenta;
        this.titular = titular;
        this.saldo = saldoInicial;
        this.estado = EstadoCuenta.ACTIVA;
        this.fechaApertura = LocalDate.now();
        this.historial = new HistorialMovimientos();
        totalCuentas++;
    }

    /**
     * Obtiene cuántas cuentas se han creado.
     *
     * @return total de cuentas creadas
     */
    public static int getTotalCuentas() {
        return totalCuentas;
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
        if (estado == EstadoCuenta.ACTIVA && monto > 0) {
            saldo += monto;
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
        if (estado != EstadoCuenta.ACTIVA || monto <= 0) {
            return false;
        }
        if (!puedeRetirar(monto)) {
            return false;
        }
        saldo -= monto;
        return true;
    }

    /**
     * Consulta el saldo. Una cuenta bloqueada o cerrada conserva su dinero, así que
     * el saldo se reporta igual en cualquier estado.
     *
     * @return el saldo de la cuenta
     */
    public double consultarSaldo() {
        return saldo;
    }

    /**
     * Cambia el estado de la cuenta. Una cuenta cerrada no puede volver a abrirse y
     * solo se puede cerrar una cuenta sin saldo.
     *
     * @param nuevo estado que tendrá la cuenta
     * @throws IllegalArgumentException si el estado es nulo
     * @throws ReglaNegocioException si la cuenta está cerrada y el estado nuevo es otro,
     *         o si se intenta cerrar con saldo distinto de cero
     */
    public void cambiarEstado(EstadoCuenta nuevo) {
        if (nuevo == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo");
        }
        if (estado == EstadoCuenta.CERRADA && nuevo != EstadoCuenta.CERRADA) {
            throw new ReglaNegocioException("Una cuenta cerrada no puede reactivarse");
        }
        if (nuevo == EstadoCuenta.CERRADA && estado != EstadoCuenta.CERRADA && saldo != 0) {
            throw new ReglaNegocioException("No se puede cerrar una cuenta con saldo distinto de cero");
        }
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
