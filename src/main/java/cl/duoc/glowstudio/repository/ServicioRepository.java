package cl.duoc.glowstudio.repository;

import cl.duoc.glowstudio.dao.ClienteDAO;
import cl.duoc.glowstudio.dao.ServicioDAO;
import cl.duoc.glowstudio.exception.DatosException;
import cl.duoc.glowstudio.exception.ReglaNegocioException;
import cl.duoc.glowstudio.model.Cliente;
import cl.duoc.glowstudio.model.EstadoServicio;
import cl.duoc.glowstudio.model.Servicio;

import java.util.ArrayList;
import java.util.List;

public class ServicioRepository {
    private ServicioDAO servicioDAO;
    private ClienteDAO clienteDAO;

    private List<Servicio> servicios = new ArrayList<>();
    private List<Cliente> clientes = new ArrayList<>();

    public ServicioRepository(ServicioDAO servicioDAO, ClienteDAO clienteDAO) {
        this.servicioDAO = servicioDAO;
        this.clienteDAO = clienteDAO;
    }

    public void cargar() {
        servicios = servicioDAO.obtenerTodos();
        clientes = clienteDAO.obtenerTodos();
    }
    public List<Servicio> obtenerServicios() {
        return servicios;
    }
    public List<Cliente> obtenerClientes() {
        return clientes;
    }

    public void registrar(Servicio nuevo, boolean clienteEsNuevo) {
        if (buscarPorCodigo(nuevo.getCodigo()) != null) {
            throw new ReglaNegocioException(
                    "Código: " + nuevo.getCodigo() + " ya está registrado. Use otro código.");
        }
        if (nuevo.getEstado() != EstadoServicio.inicial()) {
            throw new ReglaNegocioException(
                    "Estado: todo servicio nuevo debe partir en " + EstadoServicio.inicial() + ".");
        }

        if (clienteEsNuevo) {
            registrarCliente(nuevo.getCliente());
        }

        if (!servicioDAO.insertar(nuevo)) {
            throw new DatosException("No se pudo guardar el servicio en la base de datos.", null);
        }
        servicios.add(nuevo);
    }

    private void registrarCliente(Cliente cliente) {
        for (Cliente c : clientes) {
            if (c.getRut().equals(cliente.getRut())) {
                throw new ReglaNegocioException(
                        "RUT: el cliente " + cliente.getRut() + " ya existe. Selecciónelo de la lista.");
            }
        }
        if (!clienteDAO.insertar(cliente)) {
            throw new DatosException("No se pudo guardar el cliente en la base de datos.", null);
        }
        clientes.add(cliente);
    }

    public void actualizar(Servicio editado) {
        Servicio original = buscarPorCodigo(editado.getCodigo());
        if (original == null) {
            throw new ReglaNegocioException("El servicio ya no existe.");
        }
        if (!puedeModificarse(original)) {
            throw new ReglaNegocioException("No se puede editar el servicio "
                    + original.getCodigo() + ": ya está " + original.getEstado() + ".");
        }
        if (!original.getEstado().permiteCambioA(editado.getEstado())) {
            throw new ReglaNegocioException("Estado: desde " + original.getEstado()
                    + " solo puede avanzar a " + original.getEstado().siguiente() + ".");
        }

        if (!servicioDAO.actualizar(editado)) {
            throw new DatosException("No se pudo actualizar el servicio en la base de datos.", null);
        }
        // reemplaza el servicio antiguo por el editado en la lista
        int posicion = servicios.indexOf(original);
        servicios.set(posicion, editado);
    }

    public void eliminar(String codigo) {
        Servicio servicio = buscarPorCodigo(codigo);
        if (servicio == null) {
            throw new ReglaNegocioException("El servicio ya no existe.");
        }
        if (!puedeModificarse(servicio)) {
            throw new ReglaNegocioException("No se puede eliminar el servicio "
                    + servicio.getCodigo() + ": ya está " + servicio.getEstado() + ".");
        }

        if (!servicioDAO.eliminar(codigo)) {
            throw new DatosException("No se pudo eliminar el servicio de la base de datos.", null);
        }
        servicios.remove(servicio);
    }

    public List<Servicio> buscar(String texto) {
        List<Servicio> resultado = new ArrayList<>();
        String criterio = texto.trim().toLowerCase();
        for (Servicio s : servicios) {
            if (criterio.isEmpty()
                    || s.getCodigo().toLowerCase().contains(criterio)
                    || s.getCliente().getNombre().toLowerCase().contains(criterio)
                    || s.getCliente().getRut().toLowerCase().contains(criterio)) {
                resultado.add(s);
            }
        }
        return resultado;
    }

    public boolean puedeModificarse(Servicio servicio) {
        return !servicio.getEstado().esUltimo();
    }

    private Servicio buscarPorCodigo(String codigo) {
        for (Servicio s : servicios) {
            if (s.getCodigo().equalsIgnoreCase(codigo)) {
                return s;
            }
        }
        return null;
    }
}
