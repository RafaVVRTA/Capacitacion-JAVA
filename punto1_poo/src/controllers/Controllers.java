/*
Clase controllers (Orquestacion y flujo)
    - Objetivo: Centralizar la captura de datos por consola y guiar al usuario a traves del menu.
    - Encapsulamiento y Estado: Mantiene atributos privados (clienteActivo, cajaAhorro, cuentaCorriente)
      protegiendo el estado de la simulación en la memoria del objeto.
    - Separación de Responsabilidades: Aísla por completo la lectura del Scanner
      y los carteles de consola de las reglas de negocio del banco.
    - Delegación y Polimorfismo: No realiza operaciones matemáticas manuales. Invoca a
      .depositar() y .extraer() delegando la ejecución en las instancias concretas,
      aprovechando el comportamiento polimórfico de las cuentas.
 */
package controllers;

import entidades.CajaAhorro;
import entidades.Cliente;
import entidades.CuentaCorriente;

import java.util.Scanner;

public class Controllers {
    private Cliente clienteActivo;
    private CajaAhorro cajaAhorro;
    private CuentaCorriente cuentaCorriente;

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
    }

    /**
     *Permite al usuario seleccionar e ingresar dinero en alguna de sus cuentas.
     * @param leer
     */
    public void depositar (Scanner leer){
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

        monto = Double.parseDouble(leer.nextLine());
        if(opcion.equals("1")){
            this.cajaAhorro.depositar(monto);
            System.out.println("DEPOSITO TERMINADO.");
            return;
        } else if(opcion.equals("2")) {
            this.cuentaCorriente.depositar(monto);
            System.out.println("DEPOSITO TERMINADO.");
            return;
        } else {
            System.out.println("\n" + " - LA OPCION IGRESADA NO ES VALIDA. -");
            return;
        }

    }

    /**
     * Metodo que permite seleccionar una cuenta e imprime por pantalla el saldo de la misma
     */
    public void consultarSaldo (){
        System.out.println("--- CONSULTAR SALDO ---" +
                "\n" + "- SALDO CAJA DE AHORRO: $" + cajaAhorro.getSaldo() + "\n" +
                "- SALDO CUENTA CORRIENTE: $" + cuentaCorriente.getSaldo() + "\n" +
                "FIN");
    }

    /**
     * Metodo extraer permite al usuario seleccionar y extraer dinero de una de las cuentas que tenga asociada
     * @param leer
     */
    public void extraer (Scanner leer){
        String opcion = null;
        double monto = 0;

        System.out.println("--- EXTRAER ---" + "\n");
        System.out.println("- SELECCIONAR CUENTA - " + "\n");
        System.out.println("- 1 CAJA DE AHORRO." +
                "\n" + "- 2 CUENTA CORRIENTE." +
                "\n" + "OPCION: ");
        opcion = leer.nextLine();
        System.out.println("\n" + "INGRESE MONTO A EXTRAER: " +
                "MONTO: ");
        monto = Double.parseDouble(leer.nextLine());

        if(opcion.equals("1")){
            boolean extraccionCajaAhorro = this.cajaAhorro.extraer(monto);
            if(extraccionCajaAhorro) {
                System.out.println("- EXTRACCION REALIZADA CON EXITO." +
                        "\n" + "SU SALDO EN CAJA DE AHORRO ES: $" + cajaAhorro.getSaldo());
                return;
            } else {
                System.out.println("- NO ES POSIBLE LA EXTRACCION EL MONTO SUPERA EL SALDO.");
                return;
            }

        } else if (opcion.equals("2")){
            boolean extraccionCuentaCorriente = this.cuentaCorriente.extraer(monto);
            if(extraccionCuentaCorriente){
                System.out.println("- EXTRACCION REALIZADA CON EXITO." +
                        "\n" + "SU SALDO EN CCUENTA CORRIENTE ES: $" + this.cuentaCorriente.getSaldo());
                return;
            } else {
                System.out.println("- NO ES POSIBLE LA EXTRACCION, EL MONTO SUPERA EL SALDO y EL DESCUBIERTO PERMITIDO.");
                return;
            }
        }else {
            System.out.println("\n" + " - LA OPCION IGRESADA NO ES VALIDA. -");
            return;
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
                    "\n" + "- [4] SALIR.");

            boolean flag = false;
            while (!flag) {
                System.out.println("- INGRESA EL NUMERO DE OPCION: ");
                opcion = leer.nextLine();
                if (opcion.equals("1") || opcion.equals("2")|| opcion.equals("3") || opcion.equals("4")) {
                    flag = true;
                } else {
                    System.out.println("OPCION INCORRECTA INTENTA DE NUEVO");
                }
            }
            switch (opcion) {
                case "1":
                    consultarSaldo();
                    break;
                case "2":
                    depositar(leer);
                    break;
                case "3":
                    extraer(leer);
                    break;
                case "4":
                    finMenu = true;
                    break;
            }
        }
    }
}
