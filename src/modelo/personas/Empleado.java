package modelo.personas;

import java.time.LocalDate;

/** Persona que trabaja en el banco. */
public abstract class Empleado extends Persona {
    protected String numeroEmpleado;
    protected LocalDate fechaIngreso;

    /**
     * Crea un empleado con fecha de ingreso de hoy.
     *
     * @param nombre nombre
     * @param apellido apellido
     * @param telefono teléfono
     * @param correo correo electrónico
     * @param numeroEmpleado número de empleado
     */
    public Empleado(String nombre, String apellido, String telefono, String correo, String numeroEmpleado) {
        super(nombre, apellido, telefono, correo);
        this.numeroEmpleado = numeroEmpleado;
        this.fechaIngreso = LocalDate.now();
    }

    /**
     * Obtiene el número de empleado.
     *
     * @return número de empleado
     */
    public String getNumeroEmpleado() {
        return numeroEmpleado;
    }

    /**
     * Obtiene la fecha de ingreso.
     *
     * @return fecha de ingreso
     */
    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }
}