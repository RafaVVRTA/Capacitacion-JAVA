/**
 * Repositorio en memoria para la gestión y persistencia temporal de Clientes.
 * Garantiza la unicidad mediante Set y optimiza las búsquedas por DNI mediante HashMap,
 * aislando el acceso a datos de la capa de control.
 */

package repository;

import entidades.Cliente;
import excepciones.ClienteNoEncontradoException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ClienteRepository {

    private Set<Cliente> clientesBanco;
    private Map<Integer, Cliente> clientesBuscador;

    public ClienteRepository(){
        this.clientesBanco = new HashSet<>();
        this.clientesBuscador = new HashMap<>();
    }

    public boolean agregarCliente(Cliente cliente){
        if(this.clientesBanco.add(cliente)){
            this.clientesBuscador.put(cliente.getNumeroDocumento(),cliente);
            return true;
        }
        return false;
    }
    //NOTA Si encuentra devuelve objeto, caso contrario null.
    public Cliente buscarCliente(int nroDocumento) throws ClienteNoEncontradoException {
        Cliente cliente = this.clientesBuscador.get(nroDocumento);
        if (cliente == null) {
            throw new ClienteNoEncontradoException("No se encontró un cliente con el DNI: " + nroDocumento);
        }
        return cliente;
    }
}
