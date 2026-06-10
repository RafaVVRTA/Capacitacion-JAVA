/* OBJETIVO DE LA CLASE ABSTRACTA "Cuenta":
 - Servir como nexo o puente entre la interfaz (OperacionesCuentas) y las cuentas reales.
 - Centralizar y reutilizar el código de los atributos comunes (saldo, clienteAsociado)
   y de los métodos cuyo comportamiento es idéntico para todas las cuentas (depositar y consultarSaldo),
   evitando por completo la duplicación de código.
 - Aplicar el principio de Abstracción al impedir que se puedan crear instancias genéricas
   de "Cuenta" (new Cuenta()) en el Main, obligando al sistema a trabajar siempre con tipos
   específicos (Caja de Ahorro o Cuenta Corriente).

 APLICACIÓN DE LA HERENCIA Y POLIMORFISMO:
 - Mediante la herencia (extends), le transmite automáticamente sus atributos protegidos (protected)
   y métodos ya programados a las clases hijas, ahorrando líneas de código.
 - Al dejar pendiente o delegar el metodo "extraer", obliga a que las clases hijas resuelvan
   su propia lógica de negocios obligatoriamente.
 - Facilita el Polimorfismo, ya que va a poder agrupar diferentes cuentas bajo el tipo genérico
   "Cuenta", permitiendo que el sistema ejecute la extracción correcta según el objeto real
   que esté guardado en memoria.
*/
package entidades;
import entidades.Cliente;
import interfaces.OperacionesCuentas;

public abstract class Cuenta implements OperacionesCuentas {

    //ATRIBUTOS COMPARTIDOS:
    protected double saldo;
    protected Cliente clienteAsociado;

    //CONSTRUCTOR:
    public Cuenta (double saldo, Cliente cliente){
        this.saldo = saldo;
        this.clienteAsociado = cliente;
    }

    //SETTER
    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }
    public void setClienteAsociado(Cliente cliente) {
        this.clienteAsociado = cliente;
    }

    //GETTERS

    public double getSaldo(){
        return saldo;
    }

    public Cliente getClienteAsociado() {
        return  clienteAsociado;
    }

    //metodos
    @Override
    public void depositar(double monto) {
        saldo = saldo + monto;
    }
    @Override
    public double consultarSaldo() {
        return saldo;
    }
}

