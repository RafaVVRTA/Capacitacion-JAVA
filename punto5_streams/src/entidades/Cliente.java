/*
OBJETIVO DE LA CLASE CLIENTE:
    - Se crea la entidad "Cliente" como plantilla unica de los datos  minimos necesarios
      que se requieren de una persona para vincularla tanto a una "CuentaCorriente" como a una "CajaAhorro".

      Actualizar la clase Cliente: Redefinir los métodos nativos equals y hashCode basándose en el DNI para que el
      sistema reconozca inequívocamente la identidad de cada sujeto.

      -Actualizacion:
       Ahora Cliente también guarda referencias a sus cuentas (cajaDeAhorro y cuentaCorriente).
 */
package entidades;

import java.util.Objects;

public class Cliente {
    //ATRIBUTOS
    private String nombre;
    private String apellido;
    private int numeroDocumento;
    private Cuenta cajaDeAhorro;
    private Cuenta cuentaCorriente;

    // CONSTRUCTOR:

    /**
     * Constructor por defecto
     */
    public Cliente() {

    }
    public Cliente(String nombre, String apellido, int numeroDocumento) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.numeroDocumento = numeroDocumento;
    }
    /**
     *
     * @param nombre
     * @param apellido
     * @param numeroDocumento
     * @param cajaDeAhorro
     * @param cuentaCorriente
     */
    public Cliente(String nombre, String apellido, int numeroDocumento, Cuenta cajaDeAhorro, Cuenta cuentaCorriente) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.numeroDocumento = numeroDocumento;
        this.cajaDeAhorro = cajaDeAhorro;
        this.cuentaCorriente = cuentaCorriente;
    }

    //SETTERS
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public void setNumeroDocumento(int numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    public void setCajaDeAhorro(Cuenta cajaDeAhorro){this.cajaDeAhorro = cajaDeAhorro;}

    public void setCuentaCorriente(Cuenta cuentaCorriente){this.cuentaCorriente = cuentaCorriente;}

    //GETTERS
    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public int getNumeroDocumento() {
        return numeroDocumento;
    }

    public Cuenta getCajaDeAhorro(){
        return this.cajaDeAhorro;
    }

    public Cuenta getCuentaCorriente(){
        return this.cuentaCorriente;
    }
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Cliente cliente = (Cliente) o;
        return numeroDocumento == cliente.numeroDocumento;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(numeroDocumento);
    }
}
