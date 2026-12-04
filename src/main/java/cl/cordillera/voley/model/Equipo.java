package cl.cordillera.voley.model;

import cl.cordillera.voley.exception.ValidacionException;

public class Equipo {

    public static final String RAMA_DAMAS = "Damas";
    public static final String RAMA_VARONES = "Varones";
    public static final String RAMA_MIXTO = "Mixto";

    private int id;
    private String nombre;
    private String rama;
    private String delegado;
    private String telefono;

    public Equipo(int id, String nombre, String rama, String delegado, String telefono) throws ValidacionException {
        this.id = id;
        setNombre(nombre);
        setRama(rama);
        setDelegado(delegado);
        setTelefono(telefono);
    }

    public Equipo(String nombre, String rama, String delegado, String telefono) throws ValidacionException {
        this(0, nombre, rama, delegado, telefono);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidacionException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidacionException("El nombre del equipo es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getRama() {
        return rama;
    }

    public void setRama(String rama) throws ValidacionException {
        if (rama == null || (!rama.equalsIgnoreCase(RAMA_DAMAS)
                && !rama.equalsIgnoreCase(RAMA_VARONES)
                && !rama.equalsIgnoreCase(RAMA_MIXTO))) {
            throw new ValidacionException("Debe seleccionar una rama valida (Damas, Varones o Mixto).");
        }
        this.rama = rama;
    }

    public String getDelegado() {
        return delegado;
    }

    public void setDelegado(String delegado) throws ValidacionException {
        if (delegado == null || delegado.trim().isEmpty()) {
            throw new ValidacionException("El nombre del delegado es obligatorio.");
        }
        this.delegado = delegado.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws ValidacionException {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new ValidacionException("El telefono debe contener exactamente 9 digitos numericos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombre + " (" + rama + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Equipo)) return false;
        Equipo otro = (Equipo) obj;
        return this.id > 0 && this.id == otro.id;
    }
}
