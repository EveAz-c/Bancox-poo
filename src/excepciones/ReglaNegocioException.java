package excepciones;

// EXCEPCIONES: excepción propia para las reglas de negocio del banco.
/**
 * Se lanza cuando una operación no cumple una regla de negocio, por ejemplo dar de baja
 * a un cliente con saldo o reactivar una cuenta cerrada. Los datos nulos o vacíos se
 * siguen rechazando con {@link IllegalArgumentException}.
 */
public class ReglaNegocioException extends RuntimeException {

    /**
     * Crea la excepción con la explicación de la regla que no se cumplió.
     *
     * @param mensaje regla que no se cumplió
     */
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
