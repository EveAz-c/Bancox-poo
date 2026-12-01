package modelo.personas;

// ABSTRACCIÓN: clase abstracta; no existe una persona sin un rol concreto.
/** Datos comunes de las personas relacionadas con el banco. */
public abstract class Persona {
    // ENCAPSULAMIENTO: atributos accesibles solo para la clase, su paquete y sus hijas.
    protected String nombre;
    protected String apellido;
    protected String telefono;
    protected String correo;

    /** Crea una persona sin datos. */
    public Persona() {
    }

    /**
     * Crea una persona con sus datos de contacto.
     *
     * @param nombre nombre
     * @param apellido apellido
     * @param telefono teléfono
     * @param correo correo electrónico
     */
    public Persona(String nombre, String apellido, String telefono, String correo) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
        this.correo = correo;
    }

    /**
     * Une el nombre y el apellido.
     *
     * @return nombre completo, con un espacio al final
     */
    public String getNombreCompleto() {
        return nombre + " " + apellido + " ";
    }

    /**
     * Cambia el teléfono.
     *
     * @param telefono nuevo teléfono
     */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /**
     * Cambia el correo.
     *
     * @param correo nuevo correo electrónico
     */
    public void setCorreo(String correo) {
        this.correo = correo;
    }

    /**
     * Indica el rol de la persona.
     *
     * @return nombre del rol
     */
    public abstract String obtenerRol();

    /**
     * Describe a la persona.
     *
     * @return nombre, apellido, teléfono y correo
     */
    @Override
    public String toString() {
        return "Persona{" + "nombre=" + nombre + ", apellido=" + apellido + ", telefono=" + telefono + ", correo=" + correo + "}";
    }

}
