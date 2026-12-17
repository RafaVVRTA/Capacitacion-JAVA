/* OBJETIVO DE LA CLASE ABSTRACTA "Cuenta":
 - Servir como nexo o puente entre la interfaz (OperacionesCuentas) y las cuentas reales.
 - Centralizar y reutilizar el código de los atributos comunes (saldo, clienteAsociado)
   y de los métodos cuyo comportamiento es idéntico para todas las cuentas (depositar y consultarSaldo),
   evitando por completo la duplicación de código.
 - Aplicar el principio de Abstracción al impedir que se puedan crear instancias genéricas
   de "Cuenta" (new Cuenta()) en el Main, obligando al sistema a trabajar siempre con tipos
   específicos (Caja de Ahorro o Cuenta Corriente).

  Modificar la clase abstracta Cuenta: Incorporar una List<Movimiento> y actualizar los métodos depositar()
y extraer() para que, además de modificar el saldo, agreguen un nuevo objeto Movimiento a la lista.
*/
package entidades;
import excepciones.MontoInvalidoException;
import interfaces.OperacionesCuentas;
import java.util.ArrayList;
import java.util.List;


public abstract class Cuenta implements OperacionesCuentas {

    //ATRIBUTOS COMPARTIDOS:
    protected double saldo;
    protected Cliente clienteAsociado;
    protected List<Movimiento> movimientos;

    //CONSTRUCTOR:
    public Cuenta (double saldo, Cliente cliente){
        this.saldo = saldo;
        this.clienteAsociado = cliente;
        this.movimientos = new ArrayList<>();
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

    public List<Movimiento> getMovimientos() {
        return movimientos;
    }

    //metodos
    @Override
    public void depositar(double monto) {
        if (monto <= 0) {
            this.movimientos.add(new Movimiento("Deposito Fallido", monto));
            throw new MontoInvalidoException("El monto a depositar debe ser mayor a 0.");
        }
        saldo = saldo + monto;
        this.movimientos.add(new Movimiento("Deposito", monto));
    }
    @Override
    public double consultarSaldo() {
        return saldo;
    }
}

