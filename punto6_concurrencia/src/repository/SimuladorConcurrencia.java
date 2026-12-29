/*
Clase SimuladorConcurrencia (Simulación de operaciones en paralelo)
- Objetivo: Ejecutar depósitos y extracciones simultáneos sobre una misma Cuenta
      para poner a prueba la seguridad de los hilos (thread-safety) y la sincronización.
- Separación de Responsabilidades: Aísla toda la lógica de creación, ejecución y cierre
      de hilos respecto a las entidades del dominio y al controlador del menú.
- Thread y Runnable (`simularConHilos`): Modela múltiples canales operando a la vez
      sobre la misma cuenta (transferencias, cajero y débito automático) y espera
      su finalización mediante join().
- ExecutorService (`simularConExecutor`): Gestiona un pool fijo de hilos reutilizables
      (newFixedThreadPool) para procesar tareas en paralelo y realiza un cierre ordenado
      con shutdown() y awaitTermination().
- Integridad de Datos: Trabaja sobre los métodos sincronizados de Cuenta (synchronized)
      para evitar condiciones de carrera (race conditions) sobre el saldo y el historial
      de movimientos.
 */
package repository; // o services, según cómo lo quieras organizar

import entidades.Cuenta;
import excepciones.MontoInvalidoException;
import excepciones.SaldoInsuficienteException;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class SimuladorConcurrencia {

    /**
     * Simula 3 canales operando en simultáneo sobre la misma cuenta usando Thread y Runnable.
     */
    public void simularConHilos(Cuenta cuenta, int repeticiones, double monto) {
        double saldoInicial = cuenta.getSaldo();
        System.out.println("\n--- SIMULACION CON THREAD / RUNNABLE ---");
        System.out.println("Saldo inicial: $" + saldoInicial);

        // 1. defino las tareas (Runnable)
        Runnable tareaTransferencia = () -> {
            for (int i = 0; i < repeticiones; i++) {
                try {
                    cuenta.depositar(monto);
                } catch (MontoInvalidoException e) {
                    System.out.println("\nError Monto invalido." + e.getMessage());
                }
            }
        };

        Runnable tareaCajero = () -> {
            for (int i = 0; i < repeticiones; i++) {
                try {
                    cuenta.extraer(monto);
                } catch (SaldoInsuficienteException | MontoInvalidoException e) {
                    System.out.println("\nError en la extraccion." + e.getMessage());
                }
            }
        };

        // 2. creo los hilos con nombres descriptivos
        Thread hiloTransferencia = new Thread(tareaTransferencia, "Transferencia-Recibida");
        Thread hiloCajero = new Thread(tareaCajero, "Cajero-Automatico");
        Thread hiloDebito = new Thread(tareaCajero, "Debito-Automatico");

        // 3. arranco los hilos en paralelo
        hiloTransferencia.start();
        hiloCajero.start();
        hiloDebito.start();

        // 4. espero a que todos terminen antes de mostrar el resultado
        try {
            hiloTransferencia.join();
            hiloCajero.join();
            hiloDebito.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("La simulación fue interrumpida.");
        }

        System.out.println("Simulación finalizada.");
        System.out.println("Saldo final: $" + cuenta.getSaldo());
        System.out.println("Total de movimientos registrados: " + cuenta.getMovimientos().size());
    }

    /**
     * Simula múltiples operaciones en paralelo usando un pool de hilos con ExecutorService.
     */
    public void simularConExecutor(Cuenta cuenta, int cantidadTareas, double monto) {
        double saldoInicial = cuenta.getSaldo();
        System.out.println("\n--- SIMULACION CON EXECUTOR SERVICE ---");
        System.out.println("Saldo inicial: $" + saldoInicial);

        // Pool de 4 hilos fijos reutilizables
        ExecutorService executor = Executors.newFixedThreadPool(4);

        for (int i = 0; i < cantidadTareas; i++) {
            // Enviamos un depósito y una extracción por cada vuelta
            executor.submit(() -> {
                try {
                    cuenta.depositar(monto);
                } catch (MontoInvalidoException e) {
                    System.out.println(e.getMessage());
                }
            });

            executor.submit(() -> {
                try {
                    cuenta.extraer(monto);
                } catch (SaldoInsuficienteException | MontoInvalidoException e) {
                    System.out.println(e.getMessage());
                }
            });
        }

        // cierro  pool para que no acepte más tareas
        executor.shutdown();
        try {
            // se espera hasta 10 segundos a que terminen las tareas en curso
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                System.out.println("Algunas tareas no terminaron a tiempo.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("La espera del ExecutorService fue interrumpida.");
        }

        System.out.println("Simulación con ExecutorService finalizada.");
        System.out.println("Saldo final: $" + cuenta.getSaldo());
        System.out.println("Total de movimientos registrados: " + cuenta.getMovimientos().size());
    }
}