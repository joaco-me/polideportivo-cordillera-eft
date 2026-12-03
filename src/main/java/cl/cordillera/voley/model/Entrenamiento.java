package cl.cordillera.voley.model;

import cl.cordillera.voley.exception.ValidacionException;
import java.time.LocalDate;
import java.time.LocalTime;

public class Entrenamiento extends Reserva {

    public static final String TIPO = "Entrenamiento";
    public static final String NIVEL_INICIAL = "Inicial";
    public static final String NIVEL_INTERMEDIO = "Intermedio";
    public static final String NIVEL_AVANZADO = "Avanzado";

    private static final int TARIFA_POR_HORA = 8000;
    private static final int RECARGO_AVANZADO = 3000;

    private int numeroJugadores;
    private String nivelGrupo;

    public Entrenamiento(String codigo, LocalDate fecha, LocalTime horaInicio, int duracionHoras,
                         String estado, Equipo equipo,
                         int numeroJugadores, String nivelGrupo) throws ValidacionException {
        super(codigo, fecha, horaInicio, duracionHoras, estado, equipo);
        setNumeroJugadores(numeroJugadores);
        setNivelGrupo(nivelGrupo);
    }

    @Override
    public int calcularCosto() {
        int costo = TARIFA_POR_HORA * getDuracionHoras();
        if (NIVEL_AVANZADO.equalsIgnoreCase(nivelGrupo)) {
            costo += RECARGO_AVANZADO;
        }
        return costo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    public int getNumeroJugadores() {
        return numeroJugadores;
    }

    public void setNumeroJugadores(int numeroJugadores) throws ValidacionException {
        if (numeroJugadores < 6 || numeroJugadores > 24) {
            throw new ValidacionException("El numero de jugadores debe estar entre 6 y 24.");
        }
        this.numeroJugadores = numeroJugadores;
    }

    public String getNivelGrupo() {
        return nivelGrupo;
    }

    public void setNivelGrupo(String nivelGrupo) throws ValidacionException {
        if (nivelGrupo == null || (!nivelGrupo.equalsIgnoreCase(NIVEL_INICIAL)
                && !nivelGrupo.equalsIgnoreCase(NIVEL_INTERMEDIO)
                && !nivelGrupo.equalsIgnoreCase(NIVEL_AVANZADO))) {
            throw new ValidacionException("Debe seleccionar un nivel de grupo valido.");
        }
        this.nivelGrupo = nivelGrupo;
    }
}
