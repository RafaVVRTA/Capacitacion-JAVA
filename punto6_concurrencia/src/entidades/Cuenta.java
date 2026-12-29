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

ACTUALIZACION - Java Streams y Expresiones Lambda:
    Se incorporaron métodos en la clase Cuenta utilizando Streams y lambdas para consultar
    y procesar el historial de movimientos sin alterar la lista original:
- filter: filtrado de movimientos según un criterio (ej. monto mínimo o tipo).
- map: transformación de datos (ej. extraer solo montos o generar resúmenes de texto).
- reduce: cálculo de totales consolidados (ej. total depositado o extraído por tipo).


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
    //synchronized: si un hilo está ejecutando depositar o extraer, el resto espera su turno en fila hasta que termine.
    @Override
    public synchronized void depositar(double monto) {
        if (monto <= 0) {
            this.movimientos.add(new Movimiento("Deposito Fallido", monto));
            throw new MontoInvalidoException("El monto a depositar debe ser mayor a 0.");
        }
        saldo = saldo + monto;
        this.movimientos.add(new Movimiento("Deposito", monto));
    }
    @Override
    public synchronized double consultarSaldo() {
        return saldo;
    }

    /**
     * Se queda únicamente con los elementos que cumplen una condición booleana (sin modificar la lista original)
     * @param montoMinimo
     * @return
     */
    public List<Movimiento> filtraMontoMinimo(double montoMinimo){
    //Stream: convierte movimientos en un flujo de daros (Srteam) para encadenar operaciones como filter, map o reduce.
        return this.movimientos.stream()
                .filter(mov -> mov.getMonto() >= montoMinimo)
                .toList();
    //".filter" se puede explicar que es como un bucle for con un if que valida cada elemento todo junt
    // " -> " significa: Para cada elemento ... en este caso mov evalua si su monto es mayor o igual a montoMinimo.
    // ".toList()" arma una nueva lista con lo recolectado
    }


    /**
     * Toma cada objeto del Stream y lo transforma en otro tipo de dato.
     * En este caso transforma los movimientos en una linea legible
     * @return
     */
    public List<String> obtenerResumenTexto(){
        return this.movimientos.stream()
                .map(mov -> mov.getTipo() + " - $" + mov.getMonto())
                .toList();
    //"map" a diferencia de filter que decide que elementos pasan map transforma cada elemento en otra cosa.
    //por cada movimiento que entra sale un Double. Entonces por cada movimiento extraelo y transformalo en una linea String
    }

    /**
     * Toma toda la colección y la reduce a un solo resultado (una suma, un máximo, un concatenado, etc.).
     * @param tipoBuscado
     * @return
     */
    public double calcularTotalPorTipo(String tipoBuscado){
        return this.movimientos.stream()
                .filter(mov -> mov.getTipo().equalsIgnoreCase(tipoBuscado))
                .map(mov -> mov.getMonto())
                .reduce(0.0,(acumulado, actual) -> acumulado + actual);
        //filtra los movimientos que son del mismo tipo que el argumento ingresado por parametro,de los movimientos
        //que hubo match los pasa por map y los transforma en el monto de cada movimiento.
        /*
        reduce:
            "0.0"(Valor inicial de la entidad) Es lo mismo que decir "double acumulado = 0.0;"
             - Arranca la suma en 0.
             - Si el filtro no trae nada no rompe , ni devuelve error, devuelve 0.0.
            (acumulado, actual) -> acumulado + actual.
            Para cada numero que va saliendo del map se ejecuta esta regla:
            -acumulado: es lo que se viene sumando, resultado parcial de la operacion (acumulado + actual)
            -actual: es el nuevo monto que llega del map.
            acumulado + actual = al acumulado para la siguiente vuelta.
         */
    }
}

