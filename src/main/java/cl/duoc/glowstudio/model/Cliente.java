package cl.duoc.glowstudio.model;

import java.util.Objects;

public class Cliente {

    public static final String PATRON_RUT = "\\d{7, 8}-[\\dkK]";
    public static final String PATRON_TELEFONO = "9\\d{8}";

    private final String rut;
    private String nombre;
    private String telefono;

    public Cliente(String rut, String nombre, String telefono) {
        this.rut = Validador.formato("RUT", rut, PATRON_RUT, "12345678-9").toUpperCase();
        set.Nombre(nombre);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validador.texto("Nombre del cliente", nombre, 80);
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = Validador.formato("Telefono", telefono, PATRON_TELEFONO, "912345678");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente)) return false;
        return rut.equals (((Cliente) o).rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }

    @Override
    public String toString() {
        return nombre + "(" +rut + ")";
    }
}
