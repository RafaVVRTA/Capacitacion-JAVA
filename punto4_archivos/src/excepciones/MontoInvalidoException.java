/*
 - Unchecked (hereda de RuntimeException): se utiliza para validar datos de entrada (montos menores o iguales a cero).
 Al ser unchecked evita declarar throws en cada firma de métodoya que corresponde a un error de validación
 en tiempo de ejecución.
 */
package excepciones;

public class MontoInvalidoException extends RuntimeException {
    public MontoInvalidoException(String message) {
        super(message);
    }
}
