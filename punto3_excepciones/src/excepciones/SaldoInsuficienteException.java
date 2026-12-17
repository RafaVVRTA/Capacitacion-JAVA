/*
- Checked, hereda de Exception:
  representa una regla de negocio crítica.
  Obliga a capturar el error en el controlador mediante try-catch cuando se intenta retirar un monto superior
  al saldo disponible.
 */
package excepciones;

public class SaldoInsuficienteException extends Exception {
    public SaldoInsuficienteException(String message) {
        super(message);
    }
}
