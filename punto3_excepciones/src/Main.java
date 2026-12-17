import controllers.Controllers;

import java.util.Scanner;
/* 2. Colecciones
 El objetivo de este ejercicio es repasar los siguientes conceptos básicos:
     - List, Set, HashMap
     - Iteradores y comparadores.

 Enunciado:
La entidad bancaria requiere, una evolucion en el sistema para soportar una cartera de clientes.

Requerimientos de Negocio:
 1. Registro Centralizado y Unicidad: El sistema debe poder empadronar a múltiples
    clientes.
     - No pueden existir clientes duplicados en el padrón (dos clientes no pueden tener el mismo DNI).
 2. Búsqueda Eficiente: Se necesita un mecanismo de búsqueda inmediata que, a partir de un número de documento,
    devuelva el perfil del cliente y sus cuentas sin tener que revisar todo el padrón uno por uno.
 3. Trazabilidad de Operaciones: Las cuentas bancarias ya no pueden limitarse a
    sobrescribir un simple "saldo actual". Toda transacción (depósito o extracción)
    debe registrarse como un movimiento individual, generando un historial detallado.
 4. Emisión de Resúmenes: El cliente debe poder solicitar un "Resumen de Cuenta"
    que liste todos sus movimientos. Además, debe existir la opción de emitir este
    reporte ordenado por el monto de la transacción (de mayor a menor) para que el
    cliente identifique rápidamente sus mayores gastos o ingresos.

paso a paso:
Crear la clase Movimiento: Entidad responsable de registrar la trazabilidad de cada operación bancaria
 (fecha, tipo y monto). OK

Modificar la clase abstracta Cuenta: Incorporar una List<Movimiento> y actualizar los métodos depositar()
y extraer() para que, además de modificar el saldo, agreguen un nuevo objeto Movimiento a la lista. OK

Actualizar la clase Cliente: Redefinir los métodos nativos equals y hashCode basándose en el DNI para que el
sistema reconozca inequívocamente la identidad de cada sujeto. OK

Persistencia en Memoria: Crear ClienteRepository usando Set (unicidad) y HashMap (búsqueda rápida).OK

Generar Reportes (Iterator y Comparator): Armar los métodos en el controlador que consuman la lista de movimientos de
 un cliente, la recorran con un Iterator y la ordenen por monto usando un Comparator. OK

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
        controllers.cargarDatosDePrueba();
        controllers.menu(leer);
    }
}