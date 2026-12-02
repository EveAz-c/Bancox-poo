package modelo.personas;

// ABSTRACCIÓN: clase abstracta; no existe una persona sin un rol concreto.
/** Datos comunes de las personas relacionadas con el banco. */
public abstract class Persona {
    // ENCAPSULAMIENTO: atributos accesibles solo para la clase, su paquete y sus hijas.
    protected String nombre;
    protected String apellido;
    protected String telefono;
    protected String correo;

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
     * @return nombre completo
     */
    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    /**
     * Obtiene el teléfono.
     *
     * @return teléfono
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * Obtiene el correo.
     *
     * @return correo electrónico
     */
    public String getCorreo() {
        return correo;
    }

    /**
     * Cambia el teléfono.
     *
     * @param telefono nuevo teléfono
     * @throws IllegalArgumentException si es nulo o está vacío
     */
    public void setTelefono(String telefono) {
        this.telefono = exigirTexto(telefono, "El teléfono");
    }

    /**
     * Cambia el correo.
     *
     * @param correo nuevo correo electrónico
     * @throws IllegalArgumentException si es nulo o está vacío
     */
    public void setCorreo(String correo) {
        this.correo = exigirTexto(correo, "El correo");
    }

    /**
     * Valida que un texto no sea nulo ni esté vacío.
     *
     * @param valor texto por validar
     * @param campo nombre del dato, para el mensaje de error
     * @return el texto sin espacios en los extremos
     * @throws IllegalArgumentException si el texto es nulo o está vacío
     */
    protected static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " no puede estar vacío");
        }
        return valor.trim();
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
