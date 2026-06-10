/*
OBJETIVO DE LA CLASE CLIENTE:
    Se crea la entidad "Cliente" como plantilla unica de los datos  minimos necesarios
    que se requieren de una persona para vincularla tanto a una "CuentaCorriente" como a una "CajaAhorro".
 */
package entidades;

public class Cliente {
    //ATRIBUTOS
    private String nombre;
    private String apellido;
    private int numeroDocumento;

    // CONSTRUCTOR:

    /**
     * Constructor por defecto
     */
    public Cliente() {

    }

    /**
     * Constructor parametrizado
     *
     * @param nombre
     * @param apellido
     * @param numeroDocumento
     */
    public Cliente(String nombre, String apellido, int numeroDocumento) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.numeroDocumento = numeroDocumento;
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

}
