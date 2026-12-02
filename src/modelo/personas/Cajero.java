package modelo.personas;

/** Empleado de caja que trabaja en un turno. */
public class Cajero extends Empleado {
    private String turno;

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
     * Cambia el turno.
     *
     * @param turno nuevo turno
     * @throws IllegalArgumentException si es nulo o está vacío
     */
    public void setTurno(String turno) {
        this.turno = exigirTexto(turno, "El turno");
    }

    /**
     * Indica el rol.
     *
     * @return el texto "Cajero"
     */
    @Override
    public String obtenerRol() {
        return "Cajero";
    }

}
