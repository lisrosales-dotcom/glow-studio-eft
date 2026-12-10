package cl.duoc.glowstudio.dao;

import cl.duoc.glowstudio.model.Cliente;

import java.util.List;

public interface ClienteDAO {

    // CREATE - C
    boolean insertar(Cliente cliente);

    //READ - R
    List<Cliente> obtenerTodos();
}
