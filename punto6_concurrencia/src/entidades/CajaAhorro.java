/*
CLASE CajaAhorro:
    - OBJETIVO: Representar una cuenta bancaria cuya regla principal es
      que no permite saldo negativo.
    - HERENCIA: reutiliza atributos y metodos de la clase padre "Cuenta". No se duplica codigo.
    - POLIMORFISMO: Implementa obligatoriamente el metodo abstracto "extraer" definiendo su propio comportamiento,
      segun la reglas definidas para esta clase.

    - Excepciones: se implementa excepciones personalizadas en el metodo extraer.
 */

package entidades;
import excepciones.MontoInvalidoException;
import excepciones.SaldoInsuficienteException;

public final class CajaAhorro extends Cuenta{


    public CajaAhorro(double saldo, Cliente cliente) {
        super(saldo, cliente);
    }

    @Override
    public synchronized void extraer(double monto) throws SaldoInsuficienteException{
        if(monto <= 0) {
            movimientos.add(new Movimiento("Extraccion Fallida", monto));
            throw new MontoInvalidoException("El monto a extraer debe ser mayor a 0.");
        }
        if(monto > this.saldo){
            movimientos.add(new Movimiento("Extraccion fallida", monto));
            throw new SaldoInsuficienteException("Saldo insuficiente, disponible $" + this.saldo);
        }
        this.saldo -= monto;
        movimientos.add(new Movimiento("Extraccion", monto));
    }
}
