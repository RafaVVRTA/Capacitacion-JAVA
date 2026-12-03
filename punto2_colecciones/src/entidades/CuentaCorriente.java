/*
CLASE CuentaCorriente :
    - OBJETIVO: Representar una cuenta comercial que permite operar en descubierto
      hasta un limite establecido.
    - HERENCIA: reutiliza atributos y metodos de la clase padre "Cuenta". No se duplica codigo.
    - POLIMORFISMO: Implementa obligatoriamente el metodo abstracto "extraer" definiendo su propio comportamiento,
      segun la reglas definidas para esta clase.
 */

package entidades;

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
    public boolean extraer(double monto) {
        boolean salida;
        if(monto > (saldo + descubiertoAutorizado)){
            salida = false;
            movimientos.add(new Movimiento("Extraccion Fallida", monto));
        } else {
            saldo = saldo - monto;
            salida = true;
            //Recordatorio, se llama directamente por que es una variable de instancia heredada
            movimientos.add(new Movimiento("Extraccion", monto));
        }

        return salida;
    }
}
