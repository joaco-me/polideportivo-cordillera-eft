package cl.cordillera.voley.model;

import cl.cordillera.voley.exception.ValidacionException;
import java.time.LocalDate;
import java.time.LocalTime;

public class PartidoAmistoso extends Reserva implements Arbitrable {

    public static final String TIPO = "Partido amistoso";
    private static final int TARIFA_BASE = 15000;
    private static final int RECARGO_CINCO_SETS = 5000;

    private String categoria;
    private int setsDisputar;

    public PartidoAmistoso(String codigo, LocalDate fecha, LocalTime horaInicio, int duracionHoras,
                           String estado, Equipo equipo,
                           String categoria, int setsDisputar) throws ValidacionException {
        super(codigo, fecha, horaInicio, duracionHoras, estado, equipo);
        setCategoria(categoria);
        setSetsDisputar(setsDisputar);
    }

    @Override
    public int calcularCosto() {
        int costo = TARIFA_BASE;
        if (setsDisputar == 5) {
            costo += RECARGO_CINCO_SETS;
        }
        return costo;
    }

    @Override
    public int calcularCantidadArbitros() {
        if (setsDisputar == 5) {
            return 2;
        }
        return 1;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) throws ValidacionException {
        if (categoria == null || (!categoria.equalsIgnoreCase(Equipo.RAMA_DAMAS)
                && !categoria.equalsIgnoreCase(Equipo.RAMA_VARONES)
                && !categoria.equalsIgnoreCase(Equipo.RAMA_MIXTO))) {
            throw new ValidacionException("Debe seleccionar una categoria valida (Damas, Varones o Mixto).");
        }
        this.categoria = categoria;
    }

    public int getSetsDisputar() {
        return setsDisputar;
    }

    public void setSetsDisputar(int setsDisputar) throws ValidacionException {
        if (setsDisputar != 3 && setsDisputar != 5) {
            throw new ValidacionException("Los sets a disputar deben ser 3 o 5.");
        }
        this.setsDisputar = setsDisputar;
    }
}
