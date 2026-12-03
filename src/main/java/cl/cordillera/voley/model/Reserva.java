package cl.cordillera.voley.model;

import cl.cordillera.voley.exception.ValidacionException;
import java.time.LocalDate;
import java.time.LocalTime;

public abstract class Reserva {

    public static final String ESTADO_SOLICITADA = "Solicitada";
    public static final String ESTADO_CONFIRMADA = "Confirmada";
    public static final String ESTADO_JUGADA = "Jugada";
    public static final String ESTADO_CANCELADA = "Cancelada";

    private static final String PATRON_CODIGO = "^VB-\\d{4}$";

    private String codigo;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private int duracionHoras;
    private String estado;
    private Equipo equipo;

    protected Reserva(String codigo, LocalDate fecha, LocalTime horaInicio,
                      int duracionHoras, String estado, Equipo equipo) throws ValidacionException {
        setCodigo(codigo);
        setFecha(fecha);
        setHoraInicio(horaInicio);
        setDuracionHoras(duracionHoras);
        setEstado(estado);
        setEquipo(equipo);
    }

    public abstract int calcularCosto();

    public int calcularCosto(double porcentajeDescuento) throws ValidacionException {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            throw new ValidacionException("El porcentaje de descuento debe estar entre 0 y 100.");
        }
        int base = calcularCosto();
        return (int) Math.round(base * (1.0 - (porcentajeDescuento / 100.0)));
    }

    public abstract String getTipo();

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) throws ValidacionException {
        if (codigo == null || !codigo.trim().toUpperCase().matches(PATRON_CODIGO)) {
            throw new ValidacionException("El codigo debe tener el formato VB-0000 (ej: VB-0012).");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) throws ValidacionException {
        if (fecha == null) {
            throw new ValidacionException("Debe indicar la fecha de la reserva.");
        }
        this.fecha = fecha;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) throws ValidacionException {
        if (horaInicio == null) {
            throw new ValidacionException("Debe indicar la hora de inicio.");
        }
        this.horaInicio = horaInicio;
    }

    public int getDuracionHoras() {
        return duracionHoras;
    }

    public void setDuracionHoras(int duracionHoras) throws ValidacionException {
        if (duracionHoras < 1 || duracionHoras > 6) {
            throw new ValidacionException("La duracion debe estar entre 1 y 6 horas.");
        }
        this.duracionHoras = duracionHoras;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) throws ValidacionException {
        if (estado == null || (!estado.equalsIgnoreCase(ESTADO_SOLICITADA)
                && !estado.equalsIgnoreCase(ESTADO_CONFIRMADA)
                && !estado.equalsIgnoreCase(ESTADO_JUGADA)
                && !estado.equalsIgnoreCase(ESTADO_CANCELADA))) {
            throw new ValidacionException("Debe seleccionar un estado valido.");
        }
        this.estado = estado;
    }

    public Equipo getEquipo() {
        return equipo;
    }

    public void setEquipo(Equipo equipo) throws ValidacionException {
        if (equipo == null) {
            throw new ValidacionException("Debe asociar un equipo a la reserva.");
        }
        this.equipo = equipo;
    }
}