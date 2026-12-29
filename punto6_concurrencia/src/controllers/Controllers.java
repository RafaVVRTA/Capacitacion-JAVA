/*
Clase Controllers (Orquestación y flujo)
    - Objetivo: Centralizar la captura de datos por consola, validar entradas sin excepciones
      y guiar al usuario a través del menú principal y de reportes.
    - Encapsulamiento y Estado: Mantiene el estado de la sesión activa (clienteActivo, cajaAhorro,
      cuentaCorriente) y gestiona el padrón completo mediante ClienteRepository.
    - Separación de Responsabilidades: Aísla por completo la lectura del Scanner
      y los mensajes de consola de las reglas de negocio del banco.
    - Delegación, Polimorfismo y Colecciones: Delega las operaciones matemáticas en las cuentas
      concretas y utiliza Comparator e Iterator para ordenar y emitir resúmenes de movimientos
      sin alterar el historial original.


    ACTUALIZACION - Manejo de Excepciones:
    Se implementaron excepciones personalizadas (checked y unchecked) para controlar
    reglas de negocio y errores de entrada sin interrumpir la ejecución del programa:
    - ClienteNoEncontradoException (checked): al buscar un DNI inexistente en el repositorio.
    - SaldoInsuficienteException (checked): al intentar extraer más del saldo/descubierto disponible.
    - MontoInvalidoException (unchecked): al ingresar montos menores o iguales a cero.
    - Captura de NumberFormatException en consola mediante bloques try-catch.

   ACTUALIZACION - Entrada y Salida de Archivos:
    Se integró ArchivoService para gestionar la persistencia básica en formato CSV:
    - Carga de clientes: se incorporó la opción en el menú principal para leer el padrón inicial
    desde punto4_archivos/data/clientes.csv (reemplazando la carga de datos hardcodeada).
    - Exportación de reportes: se agregó la opción en menuReporte para exportar la lista
    de movimientos ordenada a un archivo CSV por cliente.
    - Orquestación: se eliminó la carga inicial del Main para delegar todo el control al menú.

   ACTUALIZACION - Java Streams y Expresiones Lambda:
     Se implementan los metodos creados en la clase Cuenta. en "menuReporte"

 */
package controllers;

import entidades.*;
import excepciones.ClienteNoEncontradoException;
import excepciones.MontoInvalidoException;
import excepciones.SaldoInsuficienteException;
import repository.ArchivoService;
import repository.ClienteRepository;
import repository.SimuladorConcurrencia;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;

public class Controllers {
    private Cliente clienteActivo;
    private CajaAhorro cajaAhorro;
    private CuentaCorriente cuentaCorriente;
    private ClienteRepository clienteRepository;
    private ArchivoService archivoService = new ArchivoService();
    private SimuladorConcurrencia simulador = new SimuladorConcurrencia();

    public Controllers() {
        this.clienteRepository = new ClienteRepository();
    }

    /**
     * Registra un cliente, solicita sus datos y le asocia cuenta cajaAhorro y cuentaCorriente
     * @param leer
     */
    public void registrarCliente (Scanner leer){
        String nombreIngresado = "";
        String apellidoIngresado = "";
        int numeroDocumentoIngresado = 0;

        System.out.println("***** INGRESAR NUEVO CLIENTE *****");
        System.out.println("\n" + " - INGRESE SU NOMBRE: ");
        nombreIngresado = leer.nextLine();
        System.out.println("\n" + "INGRESE APELLIDO: ");
        apellidoIngresado = leer.nextLine();
        System.out.println("\n" + "INGRESE SU NUMERO DE DOCUMENTO: ");
        numeroDocumentoIngresado = Integer.parseInt(leer.nextLine());
        this.clienteActivo = new Cliente(nombreIngresado, apellidoIngresado, numeroDocumentoIngresado);
        crearCuenta();
    }

    /**
     * Crea las cuentas para el usuario en curso al registrarse
     */
    public void crearCuenta (){
        this.cajaAhorro = new CajaAhorro(0,this.clienteActivo);
        this.cuentaCorriente = new CuentaCorriente(10000,0, this.clienteActivo);
        this.clienteActivo.setCajaDeAhorro(this.cajaAhorro);
        this.clienteActivo.setCuentaCorriente(this.cuentaCorriente);
        this.clienteRepository.agregarCliente(this.clienteActivo);
    }

    /**
     *Permite al usuario seleccionar e ingresar dinero en alguna de sus cuentas.
     * @param leer
     */
    public void depositar (Scanner leer){
        if(!verificarClienteActivo(leer)){return;}
        String opcion = null;
        double monto = 0;
        System.out.println("--- DEPOSITAR ----" + "\n");
        System.out.println("- SELECCIONAR CUENTA" + "\n");
        System.out.println("- 1 CAJA DE AHORRO." +
                "\n" + "- 2 CUENTA CORRIENTE." +
                "\n" + "OPCION: ");
        opcion = leer.nextLine();
        System.out.println("\n" + "INGRESE MONTO A DEPOSITAR: " +
                "MONTO: ");
        try {
            monto = Double.parseDouble(leer.nextLine());
            if (opcion.equals("1")) {
                this.cajaAhorro.depositar(monto);
                System.out.println("DEPOSITO TERMINADO.");
                return;
            } else if (opcion.equals("2")) {
                this.cuentaCorriente.depositar(monto);
                System.out.println("DEPOSITO TERMINADO.");
                return;
            } else {
                System.out.println("\n" + " - LA OPCION IGRESADA NO ES VALIDA. -");
                return;
            }
        }catch(NumberFormatException e){
            System.out.println("\nError debe ingresar un numero valido.");
        }catch(MontoInvalidoException e){
            System.out.println("\nError en el deposito." + e.getMessage());
        }
    }

    /**
     * Metodo que permite seleccionar una cuenta e imprime por pantalla el saldo de la misma
     */
    public void consultarSaldo (Scanner leer){
        if(!verificarClienteActivo(leer)){return;}
        System.out.println("--- CONSULTAR SALDO ---" +
                "\n" + "- SALDO CAJA DE AHORRO: $" + cajaAhorro.getSaldo() + "\n" +
                "- SALDO CUENTA CORRIENTE: $" + cuentaCorriente.getSaldo() + "\n" +
                "FIN");
    }

    /**
     * Metodo extraer permite al usuario seleccionar y extraer dinero de una de las cuentas que tenga asociada
     * @param leer
     */
    public void extraer(Scanner leer) {
        if (!verificarClienteActivo(leer)) {
            return;
        }

        System.out.println("--- EXTRAER ---\n");
        System.out.println("- SELECCIONAR CUENTA - \n");
        System.out.println("- 1 CAJA DE AHORRO.\n- 2 CUENTA CORRIENTE.\nOPCION: ");
        String opcion = leer.nextLine().trim();

        Cuenta cuentaSeleccionada;
        if (opcion.equals("1")) {
            cuentaSeleccionada = this.cajaAhorro;
        } else if (opcion.equals("2")) {
            cuentaSeleccionada = this.cuentaCorriente;
        } else {
            System.out.println("\n - LA OPCION INGRESADA NO ES VALIDA. -");
            return;
        }

        System.out.println("\nINGRESE MONTO A EXTRAER:\nMONTO: ");
        try {
            double monto = Double.parseDouble(leer.nextLine().trim());
            cuentaSeleccionada.extraer(monto);
            System.out.println("- EXTRACCION REALIZADA CON EXITO.\nSU SALDO ACTUAL ES: $" + cuentaSeleccionada.getSaldo());
        } catch (NumberFormatException e) {
            System.out.println("\n - DEBE INGRESAR UN NUMERO VALIDO. -");
        } catch (SaldoInsuficienteException | MontoInvalidoException e) {
            System.out.println("- NO ES POSIBLE LA EXTRACCION: " + e.getMessage());
        }
    }

    /**
     * Metodo principal que orquesta un menu y los metodos de clase segun la opcion seleccionada.
     * @param leer
     */
    public void menu (Scanner leer){
        boolean finMenu = false;

        while(!finMenu) {
            String opcion = null;
            System.out.println("----- MENU ------" +
                    "\n" + "SELECCIONE UNA DE LAS SIGUIENTES OPCIONES:" +
                    "\n" + "- [1] CONSULTAR SALDO DE LAS CUENTAS" +
                    "\n" + "- [2] REALIZAR UN DEPOSITO." +
                    "\n" + " -[3] REALIZAR UNA EXTRACCION." +
                    "\n" + " -[4] REPORTES" +
                    "\n" + " -[5] REGISTRAR UN NUEVO CLIENTE" +
                    "\n" + " -[6] CARGAR CLIENTES DESDE ARCHIVO" +
                    "\n" + " -[7] CORRER SIMULACION DE CONCURRENCIA" +
                    "\n" + " -[8] SALIR.");

            boolean flag = false;
            while (!flag) {
                System.out.println("- INGRESA EL NUMERO DE OPCION: ");
                opcion = leer.nextLine();
                if (opcion.equals("1") || opcion.equals("2") || opcion.equals("3") || opcion.equals("4") || opcion.equals("5") || opcion.equals("6")
                || opcion.equals("7") || opcion.equals("8")) {
                    flag = true;
                } else {
                    System.out.println("OPCION INCORRECTA INTENTA DE NUEVO");
                }
            }
            switch (opcion) {
                case "1":
                    consultarSaldo(leer);
                    break;
                case "2":
                    depositar(leer);
                    break;
                case "3":
                    extraer(leer);
                    break;
                case "4":
                    reportes(leer);
                    break;
                case "5":
                    registrarCliente(leer);
                    break;
                case "6":
                    archivoService.cargarClienteDesdeArchivo("punto6_concurrencia/data/clientes.csv", this.clienteRepository);
                    break;
                case "7":
                    if (!verificarClienteActivo(leer)) {
                        break;
                    }
                    Cuenta cuentaSimulacion = null;
                    do {
                        cuentaSimulacion = seleccionarCuenta(leer, this.clienteActivo);
                    } while (cuentaSimulacion == null);

                    System.out.println("\nSIMULAR HILOS:\n");
                    simulador.simularConHilos(cuentaSimulacion, 1000, 10);
                    System.out.println("\nSIMULAR CON EXECUTOR:\n");
                    simulador.simularConExecutor(cuentaSimulacion, 1000, 10);
                    break;
                case "8":
                    finMenu = true;
                    break;
            }
        }
    }
//------------------------------------------------------------------------------------------
//                                        RESUMENES                                        -
//------------------------------------------------------------------------------------------
    /**
     * Orquesta la emisión de reportes por cliente:
     * 1. Busca al cliente por DNI mediante ClienteRepository (con validación de entrada y reintentos).
     * 2. Permite seleccionar la cuenta (Caja de Ahorro o Cuenta Corriente).
     * 3. Delega en menuReporte el ordenamiento mediante Comparator (sobre una copia de la lista
     *    para preservar el historial original) y la impresión por pantalla utilizando Iterator.
     *
     * @param leer Scanner activo para la lectura por consola
     */
    public void reportes (Scanner leer) {
        Cuenta cuenta = null;
        boolean salir = false;
        int dni = 0;

        while (!salir) {

            System.out.println("*---- REPORTES ----*" +
                    "\n" + " Ingrese numero de documento: ");
            while (!leer.hasNextInt()) {
                System.out.println("\n" + "Debe ingresar unicamente numeros.!");
                leer.next();
                System.out.println("\n" + "Ingrese numero de documento: ");
            }

            dni = leer.nextInt();
            leer.nextLine();

            try {
                Cliente cliente = this.clienteRepository.buscarCliente(dni);
                do {
                    cuenta = seleccionarCuenta(leer, cliente);
                } while (cuenta == null);
                menuReporte(leer, cuenta, cliente);
                salir = true;
            } catch (ClienteNoEncontradoException e) {
                if (!preguntaSiNo(leer, e.getMessage())) {
                    salir = true;
                }
            }

        }
    }

    public void menuReporte(Scanner leer, Cuenta cuenta, Cliente cliente){
        if(cuenta.getMovimientos().isEmpty()){
            System.out.println("\n" + "Esta cuenta aun no tiene movimientos.");
            return;
        }
        //Se realiza una copia  superficial para  no alterar el historial original de la cuenta.
        List<Movimiento> listaAordenar = new ArrayList<>(cuenta.getMovimientos());
        boolean volver = false;

        while(!volver){
            System.out.println("\n*---- OPCIONES DE REPORTE ----*");
            System.out.println("1. Ordenar de más antiguo a más nuevo");
            System.out.println("2. Ordenar de mayor monto a menor monto");
            System.out.println("3. Filtrar por monto minimo.");
            System.out.println("4. Ver resumen de texto: Tipo  - $Monto.");
            System.out.println("5. Ver totales por tipo de movimiento.");
            System.out.println("6. Exportar reporte actual a archivo CSV.");
            System.out.println("7. Volver");
            System.out.print("Opción: ");

            String opcion = leer.nextLine().trim();

            switch(opcion){
                case "1":
                    //Al venir copiado de lista original se respeta el orden cronologico.
                    listaAordenar = new ArrayList<>(cuenta.getMovimientos());
                    mostrarReportes(listaAordenar);
                    break;
                case "2":
                    listaAordenar.sort(Movimiento.porMonto.reversed());
                    mostrarReportes(listaAordenar);
                    break;
                case "3":
                    System.out.println("\nIngrese monto minimo a filtrar");
                    try{
                        double montoMinimo = Double.parseDouble(leer.nextLine().trim());
                        listaAordenar = cuenta.filtraMontoMinimo(montoMinimo);
                        if(listaAordenar.isEmpty()){
                            System.out.println("\nNo hay mnivimientos iguales o mayores a $" + montoMinimo);
                        } else{
                            mostrarReportes(listaAordenar);
                        }
                    } catch(NumberFormatException e){
                        System.out.println("\nERROR debe ingresar un numero valido");
                    }
                    break;
                case "4":
                    System.out.println("\n--- RESUMEN DE MOVIMIENTO ----");
                    //llama al metodo obtenerResumen...  recorre e imprime cada linea,
                    cuenta.obtenerResumenTexto().forEach(linea -> System.out.println(linea));
                    break;
                case "5":
                    boolean salir = false;
                    String tipoBuscado = null;
                    while(!salir){
                        System.out.println("\nSeleccione un tipo de movimiento: ");
                        System.out.println("1. Deposito.");
                        System.out.println("2. Extraccion");
                        System.out.println("Opcion: ");
                        String opcionTipo = leer.nextLine().trim();
                        if(opcionTipo.equals("1")){
                            tipoBuscado = "Deposito";
                            salir = true;
                        } else if(opcionTipo.equals("2")){
                            tipoBuscado = "Extraccion";
                            salir = true;
                        } else {
                            System.out.println("\n La opcion ingresada no es valida.");
                        }
                    }
                    double total = cuenta.calcularTotalPorTipo(tipoBuscado);
                    System.out.println("\nTotal para " + tipoBuscado + ": $" + total);
                    break;
                case "6":
                    String nombrArchivo = "punto6_concurrencia/data/reporte_"+ cliente.getNombre() + "_" + cliente.getApellido() + ".csv";
                    archivoService.exportarReportes(nombrArchivo, listaAordenar);
                    break;
                case "7":
                    volver = true;
                    break;
                default:
                    System.out.println("\nOpcion invalida.");
            }
        }
    }

    public void mostrarReportes(List<Movimiento> movimientos) {
        System.out.println("\nEstos son tus movimientos:\n");
        Iterator<Movimiento> it = movimientos.iterator();

        while (it.hasNext()) {
            Movimiento mov = it.next();
            System.out.println(mov);
        }
    }

    public Cuenta seleccionarCuenta (Scanner leer, Cliente cliente){
        Cuenta cuenta = null;
        System.out.println("\n" + "- SELECCIONAR CUENTA" + "\n");
        System.out.println("- 1 CAJA DE AHORRO." +
                           "\n" + "- 2 CUENTA CORRIENTE." +
                           "\n" + "OPCION: ");

        String opcion = leer.nextLine().trim();
        switch (opcion){
            case "1":
                cuenta = cliente.getCajaDeAhorro();
                break;
            case "2":
                cuenta = cliente.getCuentaCorriente();
                break;
            default:
                System.out.println("\n" + "La opción ingresada no es valida. INGRESE 1 O 2.");
                break;
        }
        return cuenta;
    }

    public boolean preguntaSiNo (Scanner leer, String pregunta){
        boolean salir = false;
        boolean res = false;
        while(!salir) {
            System.out.println(pregunta +
                    "\n" + "\n¿Intentar de nuevo? (si / no): ");
            String opc = leer.nextLine().trim();
            if(opc.equalsIgnoreCase("si")){
                res = true;
                salir = true;
            } else if (opc.equalsIgnoreCase("no")){
                salir = true;
            } else {
                System.out.println("\n" + "Error.Opción inválida");
            }
        }
    return res;
    }

private boolean verificarClienteActivo(Scanner leer){
        if(this.clienteActivo != null){
            return true;
        }
    System.out.println("\nNo hay ningún cliente activo en sesión.");
    boolean salir = false;

    while (!salir) {
        System.out.print("Ingrese su número de documento para operar: ");
        while (!leer.hasNextInt()) {
            System.out.println("\nDebe ingresar únicamente números.");
            leer.next();
            System.out.print("Ingrese su número de documento: ");
        }
        int dni = leer.nextInt();
        leer.nextLine();

        try {
            Cliente encontrado = this.clienteRepository.buscarCliente(dni);
            this.clienteActivo = encontrado;
            this.cajaAhorro = (CajaAhorro) encontrado.getCajaDeAhorro();
            this.cuentaCorriente = (CuentaCorriente) encontrado.getCuentaCorriente();
            System.out.println("Bienvenido/a, " + encontrado.getNombre() + " " + encontrado.getApellido() + ".\n");
            return true;
        } catch (ClienteNoEncontradoException e) {
            if (!preguntaSiNo(leer, e.getMessage())) {
                salir = true;
            }
        }
    }
    return false;
}

}
