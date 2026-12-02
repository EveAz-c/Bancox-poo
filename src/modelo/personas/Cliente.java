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

    private String direccion;
    private String curp;
    private LocalDate fechaNacimiento;
    // ASOCIACIÓN: el cliente se relaciona con sus cuentas.
    private List<Cuenta> cuentas = new ArrayList<>();

    /** Crea un cliente sin datos. */
    public Cliente() {
    }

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

    // SOBRESCRITURA: reemplaza el método heredado de Persona.
    /**
     * Une el nombre y el apellido.
     *
     * @return nombre completo
     */
    @Override
    public String getNombreCompleto() {
        return nombre + " " + apellido;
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

    /**
     * Describe al cliente.
     *
     * @return dirección, CURP y fecha de nacimiento
     */
    @Override
    public String toString() {
        return "Cliente{" + "direccion=" + direccion + ", curp=" + curp + ", fechaNacimiento=" + fechaNacimiento + "}";
    }
}