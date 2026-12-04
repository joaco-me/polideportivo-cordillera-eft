package cl.cordillera.voley.dao;

import cl.cordillera.voley.exception.PersistenciaException;
import cl.cordillera.voley.model.Equipo;
import java.util.List;

public interface EquipoDAO {
    List<Equipo> listarTodos() throws PersistenciaException;
    Equipo buscarPorId(int id) throws PersistenciaException;
    boolean existePorNombre(String nombre) throws PersistenciaException;
    void guardar(Equipo equipo) throws PersistenciaException;
}
