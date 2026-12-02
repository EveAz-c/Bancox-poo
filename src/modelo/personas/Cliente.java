package modelo.personas;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import modelo.cuentas.Cuenta;

// HERENCIA: Cliente reutiliza los atributos y métodos de Persona.
/** Persona titular de cuentas en el banco. */
public class Cliente extends Persona {
    // STATIC: constante compartida por todos los clientes.
    private static final int MAYORIA_DE_EDAD = 18;

    protected String direccion;
    protected String curp;
    protected LocalDate fechaNacimiento;
    // ASOCIACIÓN: el cliente se relaciona con sus cuentas.
    protected List<Cuenta> cuentas = new ArrayList<>();

    /**
     * Crea un cliente sin cuentas.
     *
     * @param nombre nombre
     * @param apellido apellido
     * @param telefono teléfono
     * @param correo correo electrónico
     * @param direccion dirección
     * @param curp CURP
     * @param fechaNacimiento fecha de nacimiento
     */
    public Cliente(String nombre, String apellido, String telefono, String correo, String direccion, String curp, LocalDate fechaNacimiento) {
        super(nombre, apellido, telefono, correo);
        this.direccion = direccion;
        this.curp = (curp == null) ? null : curp.trim().toUpperCase();
        this.fechaNacimiento = fechaNacimiento;
    }

    /**
     * Obtiene las cuentas del cliente.
     *
     * @return copia de la lista de cuentas
     */
    public List<Cuenta> getCuentas() {
        return new ArrayList<>(cuentas);
    }

    /**
     * Vincula una cuenta con el cliente.
     *
     * @param cuenta cuenta por agregar
     * @throws IllegalArgumentException si la cuenta es nula
     */
    public void agregarCuenta(Cuenta cuenta) {
        if (cuenta == null) {
            throw new IllegalArgumentException("La cuenta no puede ser nula");
        }
        cuentas.add(cuenta);
    }

    /**
     * Desvincula una cuenta del cliente.
     *
     * @param cuenta cuenta por quitar
     * @return {@code true} si la cuenta era del cliente
     */
    public boolean removerCuenta(Cuenta cuenta) {
        return cuentas.remove(cuenta);
    }

    /**
     * Indica si el cliente tiene al menos 18 años.
     *
     * @return {@code false} si es menor o no tiene fecha de nacimiento
     */
    public boolean esMayorDeEdad() {
        if (fechaNacimiento == null) {
            return false;
        }
        return Period.between(fechaNacimiento, LocalDate.now()).getYears() >= MAYORIA_DE_EDAD;
    }

    /**
     * Obtiene la dirección.
     *
     * @return dirección
     */
    public String getDireccion() {
        return direccion;
    }

    /**
     * Cambia la dirección.
     *
     * @param direccion nueva dirección
     * @throws IllegalArgumentException si es nula o está vacía
     */
    public void setDireccion(String direccion) {
        this.direccion = exigirTexto(direccion, "La dirección");
    }

    /**
     * Obtiene la CURP.
     *
     * @return CURP del cliente
     */
    public String getCurp() {
        return curp;
    }

    /**
     * Indica el rol.
     *
     * @return el texto "Cliente"
     */
    @Override
    public String obtenerRol() {
        return "Cliente";
    }

    // SOBRESCRITURA: reemplaza el toString() de Persona y agrega los datos propios del cliente.
    /**
     * Describe al cliente.
     *
     * @return nombre, datos de contacto, dirección, CURP y fecha de nacimiento
     */
    @Override
    public String toString() {
        return "Cliente{" + "nombre=" + getNombreCompleto() + ", telefono=" + telefono + ", correo=" + correo
                + ", direccion=" + direccion + ", curp=" + curp + ", fechaNacimiento=" + fechaNacimiento + "}";
    }
}