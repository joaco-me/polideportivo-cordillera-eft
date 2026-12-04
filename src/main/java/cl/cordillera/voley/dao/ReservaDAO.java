package cl.cordillera.voley.dao;

import cl.cordillera.voley.exception.PersistenciaException;
import cl.cordillera.voley.model.Reserva;
import java.util.List;

public interface ReservaDAO {
    List<Reserva> listarTodas() throws PersistenciaException;
    Reserva buscarPorCodigo(String codigo) throws PersistenciaException;
    void guardar(Reserva reserva) throws PersistenciaException;
    void actualizar(Reserva reserva) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
