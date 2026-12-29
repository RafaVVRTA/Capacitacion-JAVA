# Capacitación Java — Sistema de Gestión Bancaria

Repositorio con el desarrollo incremental de una simulación de sistema bancario en Java, diseñado para aplicar buenas prácticas de Programación Orientada a Objetos, arquitectura en capas, manejo de colecciones y evolución progresiva de reglas de negocio.

---

## Estructura del Proyecto

El repositorio está dividido en etapas evolutivas:

### Punto 1: Programación Orientada a Objetos (`punto1_poo`)
Implementación de la base del dominio bancario y la interacción inicial por consola para un cliente:
* **Abstracción e Interfaces:** Definición del contrato `OperacionesCuentas` y la clase abstracta `Cuenta` para centralizar atributos y comportamientos comunes (`saldo`, `depositar`, `consultarSaldo`).
* **Herencia y Polimorfismo:** Especialización en `CajaAhorro` (sin saldo negativo) y `CuentaCorriente` (con límite de descubierto autorizado), cada una implementando sus propias reglas de extracción.
* **Separación de Responsabilidades:** Aislamiento de la lógica de negocio (entidades) respecto a la captura de datos y navegación por menú en consola (`Controllers` y `Main`).

---

### Punto 2: Colecciones y Reportes (`punto2_colecciones`)
Evolución del sistema para soportar una cartera de múltiples clientes, trazabilidad de operaciones y emisión de resúmenes:
* **Unicidad y Búsqueda Eficiente (`Set` y `HashMap`):** Incorporación de `ClienteRepository` para empadronar clientes evitando duplicados por DNI (mediante la sobrescritura de `equals` y `hashCode` en `Cliente`) y permitir búsquedas directas.
* **Composición Bidireccional:** Vinculación entre `Cliente` y sus cuentas (`CajaAhorro` y `CuentaCorriente`).
* **Historial de Transacciones (`List`):** Creación de la entidad `Movimiento` (fecha, tipo y monto) y registro automático de cada operación (depósitos, extracciones y rechazos) dentro de cada cuenta.
* **Ordenamiento y Recorrido Seguro (`Comparator` e `Iterator`):** Emisión de resúmenes de cuenta en `Controllers` utilizando copias superficiales para preservar el orden cronológico original, criterios de ordenamiento por monto mediante `Comparator` y recorrido visual con `Iterator`.

---
### Punto 3: Manejo de Excepciones (`punto3_excepciones`)
Evolución del sistema incorporando control de errores y reglas de negocio mediante excepciones personalizadas para garantizar un flujo seguro sin interrupciones inesperadas:
- **Excepciones *Checked* (`Exception`):**
  - `ClienteNoEncontradoException`: Se lanza desde `ClienteRepository` cuando el DNI consultado no existe en el padrón, obligando al controlador a gestionar la ausencia del cliente.
  - `SaldoInsuficienteException`: Controla intentos de extracción que superen el saldo disponible (o el límite de descubierto en `CuentaCorriente`).
- **Excepciones *Unchecked* (`RuntimeException`):**
  - `MontoInvalidoException`: Valida entradas de negocio impidiendo depósitos o extracciones con montos menores o iguales a cero.
- **Control en Capa de Orquestación (`Controllers`):** Uso de bloques `try-catch` para capturar tanto las excepciones de negocio como `NumberFormatException` en entradas por consola, manteniendo la trazabilidad de operaciones fallidas en el historial de movimientos.

---
### Punto 4: Entrada y Salida de Archivos (`punto4_archivos`)
Evolución del sistema para incorporar persistencia básica en formato CSV mediante operaciones de lectura y escritura de archivos, manteniendo la separación de responsabilidades:
- **Servicio Dedicado (`ArchivoService`):** Creación de una clase en el paquete `repository` para centralizar la entrada/salida de archivos (`BufferedReader` y `BufferedWriter`), aislando estas operaciones de las entidades y del controlador.
- **Carga de Clientes desde CSV:** Implementación de `cargarClienteDesdeArchivo` para leer el padrón inicial (nombre, apellido, DNI, saldos y descubierto) desde `punto4_archivos/data/clientes.csv`, parsear cada línea y poblar `ClienteRepository` reemplazando los datos *hardcodeados*.
- **Exportación de Reportes a CSV:** Implementación de `exportarReportes` para generar archivos CSV con los movimientos de una cuenta (con fecha formateada mediante `DateTimeFormatter`, tipo y monto).
- **Orquestación en el Menú (`Controllers`):** Eliminación de la carga inicial desde `Main` para delegar todo el control al usuario: se añadió la opción de carga de clientes en el menú principal y la exportación del reporte ordenado dentro de `menuReporte`.
- **Manejo de Errores:** Gestión de excepciones de E/S (`IOException`), validaciones de existencia de archivo y captura de errores de formato en el CSV (`NumberFormatException` y `ArrayIndexOutOfBoundsException`).

---
### Punto 5: Java Streams y Expresiones Lambda (`punto5_streams`)
Evolución del sistema incorporando programación funcional para filtrar, transformar y resumir el historial de movimientos de cada cuenta de forma declarativa:
- **Filtrado con `filter`:** Implementación en `Cuenta` (`filtraMontoMinimo`) para obtener únicamente los movimientos iguales o mayores a un monto determinado sin modificar la lista original.
- **Transformación con `map`:** Implementación de `obtenerResumenTexto` para convertir la `List<Movimiento>` en una `List<String>` con formato legible (`Tipo - $Monto`).
- **Agregación con `reduce`:** Implementación de `calcularTotalPorTipo` para calcular el monto total acumulado según el tipo de operación (`Deposito` o `Extraccion`).
- **Integración en Reportes (`Controllers`):** Incorporación de las nuevas opciones dentro de `menuReporte` utilizando expresiones lambda (por ejemplo, `forEach`) para mostrar los resúmenes y totales por consola.

---
### Punto 6: Multithreading y Concurrencia (`punto6_concurrencia`)
Evolución del sistema para simular operaciones bancarias en paralelo sobre una misma cuenta, garantizando la integridad de los datos mediante sincronización y administración eficiente de hilos:
- **Servicio de Simulación (`SimuladorConcurrencia`):** Creación de una clase dedicada en el paquete `repository` para aislar la lógica de concurrencia respecto a las entidades y al controlador del menú.
- **Manejo de Hilos (`Thread` y `Runnable`):** Implementación de `simularConHilos` para modelar múltiples canales operando en simultáneo sobre una misma `Cuenta` (transferencias recibidas, cajero automático y débito automático), lanzando los hilos con `start()` y sincronizando su finalización con `join()`.
- **Ejecutor de Tareas (`ExecutorService`):** Implementación de `simularConExecutor` utilizando un pool fijo de hilos reutilizables (`Executors.newFixedThreadPool`) para despachar operaciones concurrentes con `submit()` y realizar un cierre ordenado mediante `shutdown()` y `awaitTermination()`.
- **Sincronización y *Thread-Safety* (`synchronized`):** Protección de los métodos que acceden o modifican el estado compartido (`saldo` y `movimientos`) en `Cuenta`, `CajaAhorro` y `CuentaCorriente` para evitar condiciones de carrera (*race conditions*).
- **Integración en el Menú (`Controllers`):** Incorporación de la opción de simulación concurrente en el menú principal, verificando la sesión del cliente activo y permitiendo seleccionar la cuenta sobre la cual ejecutar las pruebas.

---
## Ejecución

1. Clonar el repositorio:
   ```bash
   git clone [https://github.com/RafaVVRTA/Capacitacion-JAVA.git](https://github.com/RafaVVRTA/Capacitacion-JAVA.git)
