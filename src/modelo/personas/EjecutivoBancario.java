package modelo.personas;

/** Empleado de un área que autoriza la apertura de cuentas. */
public class EjecutivoBancario extends Empleado {
    private String area;
    private double limiteAutorizacion;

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
     */
    public EjecutivoBancario(String nombre, String apellido, String telefono, String correo, String numeroEmpleado, String area, double limiteAutorizacion) {
        super(nombre, apellido, telefono, correo, numeroEmpleado);
        this.area = area;
        this.limiteAutorizacion = limiteAutorizacion;
    }

    // DEPENDENCIA: usa un Cliente recibido como parámetro, sin guardarlo.
    /**
     * Revisa si un cliente puede abrir una cuenta.
     *
     * @param cliente cliente por revisar
     * @return {@code true} si existe, es mayor de edad y tiene CURP
     */
    public boolean autorizarApertura(Cliente cliente) {
        if (cliente != null && cliente.esMayorDeEdad() && cliente.getCurp() != null){
            return true;
        }
        return false;
    }

    /**
     * Indica el rol.
     *
     * @return el texto "Ejecutivo bancario"
     */
    @Override
    public String obtenerRol() {
        return "Ejecutivo bancario";
    }

}
