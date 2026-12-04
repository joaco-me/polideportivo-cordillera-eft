package cl.cordillera.voley.repository;

import cl.cordillera.voley.dao.ReservaDAO;
import cl.cordillera.voley.exception.PersistenciaException;
import cl.cordillera.voley.exception.ReglaNegocioException;
import cl.cordillera.voley.model.Reserva;

import java.util.ArrayList;
import java.util.List;

public class ReservaRepository {

    public static final int MAX_RESERVAS_POR_EQUIPO = 4;

    private final ReservaDAO reservaDAO;
    private List<Reserva> reservas;

    public ReservaRepository(ReservaDAO reservaDAO) {
        this.reservaDAO = reservaDAO;
        this.reservas = new ArrayList<>();
    }

    public List<Reserva> obtenerTodas() throws PersistenciaException {
        this.reservas = new ArrayList<>(reservaDAO.listarTodas());
        return new ArrayList<>(reservas);
    }

    public void registrar(Reserva reserva) throws PersistenciaException, ReglaNegocioException {
        if (reservaDAO.buscarPorCodigo(reserva.getCodigo()) != null) {
            throw new ReglaNegocioException("Ya existe una reserva registrada con el codigo " + reserva.getCodigo() + ".");
        }

        // Regla R2: maximo 4 reservas por equipo
        int cantidadEquipo = contarReservasDeEquipo(reserva.getEquipo().getId(), null);
        if (cantidadEquipo >= MAX_RESERVAS_POR_EQUIPO) {
            throw new ReglaNegocioException("El equipo '" + reserva.getEquipo().getNombre()
                    + "' ya alcanzo el maximo de " + MAX_RESERVAS_POR_EQUIPO + " reservas permitidas.");
        }

        reservaDAO.guardar(reserva);
        reservas.add(reserva);
    }

    public void actualizar(Reserva reserva) throws PersistenciaException, ReglaNegocioException {
        Reserva existente = reservaDAO.buscarPorCodigo(reserva.getCodigo());
        if (existente == null) {
            throw new ReglaNegocioException("No se encontro la reserva " + reserva.getCodigo() + ".");
        }

        // Regla R2: validar limite si se cambia el equipo al editar
        int cantidadEquipo = contarReservasDeEquipo(reserva.getEquipo().getId(), reserva.getCodigo());
        if (cantidadEquipo >= MAX_RESERVAS_POR_EQUIPO) {
            throw new ReglaNegocioException("El equipo '" + reserva.getEquipo().getNombre()
                    + "' ya alcanzo el maximo de " + MAX_RESERVAS_POR_EQUIPO + " reservas permitidas.");
        }

        reservaDAO.actualizar(reserva);
        for (int i = 0; i < reservas.size(); i++) {
            if (reservas.get(i).getCodigo().equals(reserva.getCodigo())) {
                reservas.set(i, reserva);
                break;
            }
        }
    }

    public void eliminar(String codigo) throws PersistenciaException, ReglaNegocioException {
        Reserva existente = reservaDAO.buscarPorCodigo(codigo);
        if (existente == null) {
            throw new ReglaNegocioException("No se encontro la reserva " + codigo + ".");
        }

        reservaDAO.eliminar(codigo);
        for (int i = 0; i < reservas.size(); i++) {
            if (reservas.get(i).getCodigo().equals(codigo)) {
                reservas.remove(i);
                break;
            }
        }
    }

    private int contarReservasDeEquipo(int idEquipo, String codigoExcluir) throws PersistenciaException {
        List<Reserva> todas = reservaDAO.listarTodas();
        int contador = 0;
        for (Reserva r : todas) {
            boolean esMismoEquipo = r.getEquipo().getId() == idEquipo;
            boolean noEsLaMismaReserva = (codigoExcluir == null) || !r.getCodigo().equalsIgnoreCase(codigoExcluir);
            if (esMismoEquipo && noEsLaMismaReserva) {
                contador++;
            }
        }
        return contador;
    }

    public List<Reserva> buscar(String filtroTexto) {
        return buscar(filtroTexto, "Todos");
    }

    public List<Reserva> buscar(String filtroTexto, String tipoSeleccionado) {
        String texto = (filtroTexto == null) ? "" : filtroTexto.trim().toLowerCase();
        String tipo = (tipoSeleccionado == null) ? "Todos" : tipoSeleccionado;

        List<Reserva> resultado = new ArrayList<>();
        for (Reserva r : reservas) {
            boolean coincideTipo = tipo.equals("Todos") || r.getTipo().equalsIgnoreCase(tipo);
            boolean coincideTexto = texto.isEmpty()
                    || r.getCodigo().toLowerCase().contains(texto)
                    || r.getEquipo().getNombre().toLowerCase().contains(texto)
                    || r.getEquipo().getDelegado().toLowerCase().contains(texto);

            if (coincideTipo && coincideTexto) {
                resultado.add(r);
            }
        }
        return resultado;
    }

    public int calcularMontoFinal(Reserva reserva) {
        return reserva.calcularCosto();
    }

    public int calcularTotalRecaudado(List<Reserva> lista) {
        int total = 0;
        for (Reserva r : lista) {
            total += calcularMontoFinal(r);
        }
        return total;
    }
}
