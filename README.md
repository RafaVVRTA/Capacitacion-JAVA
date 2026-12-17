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
## Ejecución

1. Clonar el repositorio:
   ```bash
   git clone [https://github.com/RafaVVRTA/Capacitacion-JAVA.git](https://github.com/RafaVVRTA/Capacitacion-JAVA.git)
