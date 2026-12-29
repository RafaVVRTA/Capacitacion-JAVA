/*
  - Checked (hereda de Exception):
    se lanza cuando el DNI consultado no existe en el repositorio.
    Al ser checked garantiza que el controlador maneje la ausencia del registro en lugar de propagar un null.
 */
package excepciones;

public class ClienteNoEncontradoException extends Exception {
    public ClienteNoEncontradoException(String message) {
        super(message);
    }
}
