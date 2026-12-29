/*
CLASE CuentaCorriente :
    - OBJETIVO: Representar una cuenta comercial que permite operar en descubierto
      hasta un limite establecido.
    - HERENCIA: reutiliza atributos y metodos de la clase padre "Cuenta". No se duplica codigo.
    - POLIMORFISMO: Implementa obligatoriamente el metodo abstracto "extraer" definiendo su propio comportamiento,
      segun la reglas definidas para esta clase.
    - EXCPECIONES: se implementa excepciones personalizadas en el metodo extraer.
 */

package entidades;

import excepciones.MontoInvalidoException;
import excepciones.SaldoInsuficienteException;

public final class CuentaCorriente extends Cuenta{

    double descubiertoAutorizado = 10000;

    public CuentaCorriente(double descubiertoAutorizado, double saldo, Cliente cliente){
        super(saldo, cliente);
        this.descubiertoAutorizado = descubiertoAutorizado;

    }

    //SETTER
    void setDescubiertoAutorizado (double descubiertoAutorizado){
        this.descubiertoAutorizado = descubiertoAutorizado;
    }

    //GETTER
    public double getDescubiertoAutorizado(){
        return descubiertoAutorizado;
    }

    @Override
    public synchronized void extraer(double monto) throws SaldoInsuficienteException {
        if (monto <= 0) {
            movimientos.add(new Movimiento("Extraccion Fallida", monto));
            throw new MontoInvalidoException("El monto a extraer debe ser mayor a cero.");
        }
        if (monto > (saldo + descubiertoAutorizado)) {
            movimientos.add(new Movimiento("Extraccion Fallida", monto));
            throw new SaldoInsuficienteException("Saldo insuficiente. Límite disponible (con descubierto): $" + (saldo + descubiertoAutorizado));
        }
        saldo = saldo - monto;
        //Recordatorio, se llama directamente por que es una variable de instancia heredada
        movimientos.add(new Movimiento("Extraccion", monto));
    }
}
