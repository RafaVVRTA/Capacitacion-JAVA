/*
OBJETIVO DE LA INTERFACE "OperacionesCuentas":
    El objetivo es definir un contrato de comportamiento que contemple las operaciones obligatorias
    que cualquiero objeto Cuenta deba poder realizar.

 APLICACIÓN DEL POLIMORFISMO:
 - Funciona como el molde genérico del sistema. Permite aplicar polimorfismo al darnos
   la capacidad de declarar variables con el tipo de la interfaz (OperacionesCuentas)
   y asignarle en memoria cualquier objeto real (CajaAhorro o CuentaCorriente).
   Así, el código puede interactuar con las cuentas de forma unificada, pero cada objeto
   responderá con su propio comportamiento específico al momento de ejecutar los métodos.
*/
package interfaces;
import excepciones.SaldoInsuficienteException;

public interface OperacionesCuentas {
     void depositar (double monto);
     double consultarSaldo();
     void extraer (double monto) throws SaldoInsuficienteException;
}
