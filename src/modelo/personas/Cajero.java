package modelo.personas;

/** Empleado de caja que trabaja en un turno. */
public class Cajero extends Empleado {
    protected String turno;

    /**
     * Crea un cajero.
     *
     * @param nombre nombre
     * @param apellido apellido
     * @param telefono teléfono
     * @param correo correo electrónico
     * @param numeroEmpleado número de empleado
     * @param turno turno de trabajo
     */
    public Cajero(String nombre, String apellido, String telefono, String correo, String numeroEmpleado, String turno) {
        super(nombre, apellido, telefono, correo, numeroEmpleado);
        this.turno = turno;
    }

    /**
     * Obtiene el turno.
     *
     * @return turno de trabajo
     */
    public String getTurno() {
        return turno;
    }

    /**
     * Indica el rol con su turno.
     *
     * @return rol y turno
     */
    @Override
    public String obtenerRol() {
        return "Cajero, turno " + getTurno();
    }

}
