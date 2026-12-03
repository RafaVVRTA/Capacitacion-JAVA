/*
CLASE CajaAhorro:
    - OBJETIVO: Representar una cuenta bancaria cuya regla principal es
      que no permite saldo negativo.
    - HERENCIA: reutiliza atributos y metodos de la clase padre "Cuenta". No se duplica codigo.
    - POLIMORFISMO: Implementa obligatoriamente el metodo abstracto "extraer" definiendo su propio comportamiento,
      segun la reglas definidas para esta clase.
 */

package entidades;

public final class CajaAhorro extends Cuenta{


    public CajaAhorro(double saldo, Cliente cliente) {
        super(saldo, cliente);
    }

    @Override
    public boolean extraer(double monto) {
      boolean salida;
        if(saldo <= 0 || monto <= 0 || (monto > saldo)) {
            salida = false;
            movimientos.add(new Movimiento("Extraccion Fallida", monto));
        } else {
            this.saldo = saldo-monto;
            salida = true;
            movimientos.add(new Movimiento("Extraccion", monto));
        }
        return salida;
    }
}
