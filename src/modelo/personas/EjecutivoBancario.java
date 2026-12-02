package modelo.personas;

/** Empleado de un área que autoriza la apertura de cuentas. */
public class EjecutivoBancario extends Empleado {
    protected String area;
    protected double limiteAutorizacion;

    /**
     * Crea un ejecutivo bancario.
     *
     * @param nombre nombre
     * @param apellido apellido
     * @param telefono teléfono
     * @param correo correo electrónico
     * @param numeroEmpleado número de empleado
     * @param area área en la que trabaja
     * @param limiteAutorizacion monto máximo que puede autorizar
     * @throws IllegalArgumentException si el límite de autorización es negativo
     */
    public EjecutivoBancario(String nombre, String apellido, String telefono, String correo, String numeroEmpleado, String area, double limiteAutorizacion) {
        super(nombre, apellido, telefono, correo, numeroEmpleado);
        if (limiteAutorizacion < 0) {
            throw new IllegalArgumentException("El límite de autorización no puede ser negativo");
        }
        this.area = area;
        this.limiteAutorizacion = limiteAutorizacion;
    }

    // SOBRESCRITURA: a diferencia de un empleado común, el ejecutivo sí autoriza aperturas, hasta su límite.
    /**
     * Revisa si un cliente puede abrir una cuenta con el saldo indicado.
     *
     * @param cliente cliente por revisar
     * @param saldoInicial saldo con el que se abrirá la cuenta
     * @return {@code true} si el cliente existe, es mayor de edad, tiene CURP y el saldo
     *         inicial no supera el límite de autorización
     */
    @Override
    public boolean autorizarApertura(Cliente cliente, double saldoInicial) {
        return cliente != null && cliente.esMayorDeEdad() && cliente.getCurp() != null
                && saldoInicial <= limiteAutorizacion;
    }

    /**
     * Indica el rol con su área y su límite de autorización.
     *
     * @return rol, área y límite
     */
    @Override
    public String obtenerRol() {
        return "Ejecutivo bancario, area " + area + ", autoriza hasta $" + limiteAutorizacion;
    }

}
