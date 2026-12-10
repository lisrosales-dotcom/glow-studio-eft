package cl.duoc.glowstudio.dao;

import cl.duoc.glowstudio.model.Servicio;
import java.util.List;

public interface ServicioDAO {

    // CREATE
    boolean insertar(Servicio servicio);

    //READ
    List<Servicio> obtenerTodos();

    //UPDATE
    boolean actualizar(Servicio servicio);

    //DELETE
    boolean eliminar(String codigo);
}
