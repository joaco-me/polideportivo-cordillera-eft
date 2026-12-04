package cl.cordillera.voley.repository;

import cl.cordillera.voley.dao.EquipoDAO;
import cl.cordillera.voley.exception.PersistenciaException;
import cl.cordillera.voley.exception.ReglaNegocioException;
import cl.cordillera.voley.model.Equipo;

import java.util.ArrayList;
import java.util.List;

public class EquipoRepository {
    private final EquipoDAO equipoDAO;
    private List<Equipo> equipos;

    public EquipoRepository(EquipoDAO equipoDAO) {
        this.equipoDAO = equipoDAO;
        this.equipos = new ArrayList<>();
    }

    public List<Equipo> obtenerTodos() throws PersistenciaException {
        this.equipos = new ArrayList<>(equipoDAO.listarTodos());
        return new ArrayList<>(equipos);
    }

    public void registrar(Equipo equipo) throws PersistenciaException, ReglaNegocioException {
        if (equipoDAO.existePorNombre(equipo.getNombre())) {
            throw new ReglaNegocioException("Ya existe un equipo registrado con el nombre '" + equipo.getNombre() + "'.");
        }
        equipoDAO.guardar(equipo);
        equipos.add(equipo);
    }
}
