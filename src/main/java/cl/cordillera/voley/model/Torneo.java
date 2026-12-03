package cl.cordillera.voley.model;

import cl.cordillera.voley.exception.ValidacionException;
import java.time.LocalDate;
import java.time.LocalTime;

public class Torneo extends Reserva implements Arbitrable {

    public static final String TIPO = "Torneo";
    private static final int TARIFA_BASE = 30000;
    private static final int VALOR_POR_CANCHA = 12000;

    private int equiposInscritos;
    private int canchasUtilizadas;

    public Torneo(String codigo, LocalDate fecha, LocalTime horaInicio, int duracionHoras,
                  String estado, Equipo equipo,
                  int equiposInscritos, int canchasUtilizadas) throws ValidacionException {
        super(codigo, fecha, horaInicio, duracionHoras, estado, equipo);
        setEquiposInscritos(equiposInscritos);
        setCanchasUtilizadas(canchasUtilizadas);
    }

    @Override
    public int calcularCosto() {
        return TARIFA_BASE + (VALOR_POR_CANCHA * canchasUtilizadas);
    }

    @Override
    public int calcularCantidadArbitros() {
        return canchasUtilizadas * 2;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    public int getEquiposInscritos() {
        return equiposInscritos;
    }

    public void setEquiposInscritos(int equiposInscritos) throws ValidacionException {
        if (equiposInscritos < 4 || equiposInscritos > 16) {
            throw new ValidacionException("Los equipos inscritos deben estar entre 4 y 16.");
        }
        this.equiposInscritos = equiposInscritos;
    }

    public int getCanchasUtilizadas() {
        return canchasUtilizadas;
    }

    public void setCanchasUtilizadas(int canchasUtilizadas) throws ValidacionException {
        if (canchasUtilizadas < 1 || canchasUtilizadas > 4) {
            throw new ValidacionException("Las canchas utilizadas deben estar entre 1 y 4.");
        }
        this.canchasUtilizadas = canchasUtilizadas;
    }
}
