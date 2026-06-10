import controllers.Controllers;

import java.util.Scanner;
/* 1. Programación Orientada a Objetos
 El objetivo de este ejercicio es repasar los siguientes conceptos básicos:
     - Clases, objetos y métodos
     - Herencia y polimorfismo
     - Interfaces y clases abstractas.

 Enunciado:
 Un cliente necesita registrar Personas (Clientes) y Cuentas Bancarias.
 Existen dos tipos de cuentas: Caja de Ahorro (no permite saldos negativos)
 y Cuenta Corriente (permite un descubierto autorizado).
 Ambas cuentas deben implementar una interfaz que defina operaciones básicas.

 * * ====================================================================================
- Clase y objetos
    - Se define clase Main como punto de entrada y se instancia objeto Controllers y Scanner en memoria.
    - Se invoca el metodo estatico principal "main".
    - El Main no contiene logica de negocions delega la orquestacion completa al controlodor.
 * * ====================================================================================
*/

public class Main {

    public static void main(String[] args) {
        Controllers controllers = new Controllers();
        Scanner leer = new Scanner(System.in);
        controllers.registrarCliente(leer);
        controllers.menu(leer);
    }
}