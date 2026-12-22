/*
OBJETIVO DE LA CLASE Movimiento:
    - Se crea la entidad "Movimiento" responsable de registrar la
      trazabilidad de cada operación bancaria (fecha, tipo y monto).

      Crear la clase Movimiento: Entidad responsable de registrar la trazabilidad de cada operación bancaria
 (fecha, tipo y monto). OK
 */
package entidades;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;

public class Movimiento {

    //ATRIBUTOS.
    private LocalDateTime fecha;
    private String tipo;
    private Double monto;

    //CONSTRUCTOR
    public Movimiento(){}

    public Movimiento(String tipo, Double monto){
        this.fecha = LocalDateTime.now();
        this.tipo = tipo;
        this.monto = monto;
    }

    //GETTERS
    public LocalDateTime getFecha(){
        return this.fecha;
    }

    public String getTipo(){
        return this.tipo;
    }

    public Double getMonto(){
        return this.monto;
    }

    //SETTERS


    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public void setMonto(Double monto) {
        this.monto = monto;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public static Comparator<Movimiento> porMonto = new Comparator<Movimiento>() {
        @Override
        public int compare(Movimiento o1, Movimiento o2) {
            return o1.getMonto().compareTo(o2.getMonto());
        }
    };
    /**
     * sobreescribo toString para la impresion de los resumenes en consola
     */
    @Override
    public String toString(){
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return "[" + fecha.format(formato) + "] " + tipo  + " $" + monto;
    }
}
