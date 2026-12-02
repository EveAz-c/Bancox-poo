package modelo.banco;

import java.util.ArrayList;
import java.util.List;
import excepciones.ReglaNegocioException;
import modelo.personas.Empleado;

/** Sucursal del banco que agrupa a sus empleados. */
public class Sucursal {
    protected String clave;
    protected String nombre;
    protected String direccion;
    // AGREGACIÓN: los empleados existen aunque se quiten de la sucursal.
    protected List<Empleado> empleados = new ArrayList<>();

    /**
     * Crea una sucursal sin empleados.
     *
     * @param clave clave de la sucursal
     * @param nombre nombre de la sucursal
     * @param direccion dirección de la sucursal
     * @throws IllegalArgumentException si algún dato es nulo
     */
    public Sucursal(String clave, String nombre, String direccion) {
        if(clave == null || nombre == null || direccion == null) {
            throw new IllegalArgumentException("Los parámetros no pueden ser nulos");
        }
        this.clave = clave;
        this.nombre = nombre;
        this.direccion = direccion;
    }

    /**
     * Obtiene la clave de la sucursal.
     *
     * @return clave de la sucursal
     */
    public String getClave() {
        return clave;
    }

    /**
     * Asigna un empleado a la sucursal.
     *
     * @param empleado empleado por asignar
     * @throws IllegalArgumentException si es nulo
     * @throws ReglaNegocioException si ya está asignado
     */
    public void asignarEmpleado(Empleado empleado) {
        if (empleado == null) {
            throw new IllegalArgumentException("El empleado no puede ser nulo");
        }
        if (empleados.contains(empleado)) {
            throw new ReglaNegocioException("El empleado ya está asignado a la sucursal");
        }
        empleados.add(empleado);
    }

    /**
     * Busca un empleado de la sucursal por su número.
     *
     * @param numeroEmpleado número del empleado
     * @return el empleado, o {@code null} si no está asignado
     * @throws IllegalArgumentException si el número es nulo
     */
    public Empleado buscarEmpleado(String numeroEmpleado) {
        if (numeroEmpleado == null) {
            throw new IllegalArgumentException("El número de empleado no puede ser nulo");
        }
        for (Empleado empleado : empleados) {
            if (empleado.getNumeroEmpleado().equals(numeroEmpleado)) {
                return empleado;
            }
        }
        return null;
    }

    /**
     * Quita de la sucursal al empleado con el número indicado. El empleado no se destruye.
     *
     * @param numeroEmpleado número del empleado
     * @return {@code true} si se quitó; {@code false} si no se encontró
     * @throws IllegalArgumentException si el número es nulo
     */
    public boolean removerEmpleado(String numeroEmpleado) {
        if (numeroEmpleado == null) {
            throw new IllegalArgumentException("El número de empleado no puede ser nulo");
        }
        return empleados.removeIf(empleado -> empleado.getNumeroEmpleado().equals(numeroEmpleado));
    }

    /**
     * Lista los empleados asignados.
     *
     * @return copia de la lista de empleados
     */
    public List<Empleado> listarEmpleados() {
        return new ArrayList<>(empleados);
    }
}