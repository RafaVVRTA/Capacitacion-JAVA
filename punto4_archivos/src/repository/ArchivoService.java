/*
  CLASE ArchivoService:
   - Objetivo: Centralizar las operaciones de entrada/salida (lectura y escritura de archivos),
     manteniendo la separación de responsabilidades respecto al controlador y las entidades.
   - Tareas:
     1. Exportar resúmenes de movimientos a un archivo de texto utilizando BufferedWriter.
     2. Leer y cargar el padrón inicial de clientes (y sus cuentas) desde un archivo
        mediante File/Scanner o BufferedReader.
   - Manejo de errores: Gestiona excepciones de E/S (IOException).
 */
package repository;

import entidades.CajaAhorro;
import entidades.Cliente;
import entidades.CuentaCorriente;
import entidades.Movimiento;

import java.io.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ArchivoService {
    /**
     * Escribe un csv con los movimientos proporcionados.
     * @param nombreArchivo
     * @param movimientos
     */
    public void exportarReportes(String nombreArchivo, List<Movimiento> movimientos){
        //Le doy formato a la fecha del reporte para la escritura legible.
        DateTimeFormatter fechaFormato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

        try{

            BufferedWriter escritor = new BufferedWriter(new FileWriter(nombreArchivo));
            //encabezado csv
            escritor.write("Fecha,Tipo,Monto");
            escritor.newLine();
            
            for(int i = 0; i < movimientos.size(); i ++){
                Movimiento movimiento = movimientos.get(i);
                //declaro linea
                String linea = movimiento.getFecha().format(fechaFormato) + "," +
                        movimiento.getTipo() + "," +
                        movimiento.getMonto();
                escritor.write(linea);//Escribe la linea creada en la vuelta del bucle.
                escritor.newLine(); //Escribe de manera inteligente el salto de linea.
            }
            //Cierra el Buffer
            escritor.close();
            System.out.println("\nReporte generado con exito en: " + nombreArchivo);
        } catch (IOException e) {//IOException permite catchear close() y escritor por que es la super clase.
            System.out.println("\nError al generar el reporte! " + e.getMessage());
        }
    }


    /**
     * Lee clientes de un archivo  y klos crea.
     * @param rutaArchivo
     * @param repo
     */
    public void cargarClienteDesdeArchivo(String rutaArchivo, ClienteRepository repo){

        File archivo = new File(rutaArchivo);
        if(!archivo.exists()){
            System.out.println("\nEl archivo no existe en la ruta: " + rutaArchivo);
            return;
        }
        try{
            //FileReader abre el archivo para leerlo car por car.
            //BufferedReader Lo envuelve con buffer en memoria  para leerlo mas rapido y leerlo linea comleta
            //con readLine()
            BufferedReader lector = new BufferedReader(new FileReader(archivo));
            String linea;
            boolean lineaPrimera = true;

            //Mientras la la linea leida sea diferente de null continua
            while((linea = lector.readLine()) != null){
                //salteamos la linea de los encabezados:
                if(lineaPrimera){
                    lineaPrimera = false;
                    continue;
                }
                //Saltar lineas vacias
                if(linea.trim().isEmpty()){
                    continue;
                }
                //Parseo de los datos obtenidos.
                String[] datos = linea.split(",");
                String nombre = datos[0].trim();
                String apellido = datos[1].trim();
                int dni = Integer.parseInt(datos[2].trim());
                double saldoCajaAhorro = Double.parseDouble(datos[3].trim());
                double saldoCuentaCorriente = Double.parseDouble(datos[4].trim());
                double descubierto = Double.parseDouble(datos[5].trim());

                //creo nuevo cliente
                Cliente cliente = new Cliente(nombre, apellido, dni);
                CajaAhorro ca = new CajaAhorro(saldoCajaAhorro, cliente);
                CuentaCorriente cc = new CuentaCorriente(descubierto, saldoCuentaCorriente, cliente);
                cliente.setCajaDeAhorro(ca);
                cliente.setCuentaCorriente(cc);

                repo.agregarCliente(cliente);
            }
            lector.close();
            System.out.println("\nCliente cargado desde " + rutaArchivo + " Correctamente.");
        }catch(IOException e){
            System.out.println("\nError al leer el archivo " + e.getMessage());
        }catch(NumberFormatException | ArrayIndexOutOfBoundsException e){
            System.out.println("\nError en formato de una linea del CSV: " + e.getMessage());
        }
    }

}
