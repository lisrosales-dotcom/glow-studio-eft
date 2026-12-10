package cl.duoc.glowstudio.model;

public class Peluqueria extends Servicio implements ConInsumos {

    public static final int TARIFA_BLOQUE = 11000;
    public static final int RECARGO_LARGO_BLOQUE = 4000;
    public static final int PORCENTAJE_INSUMOS = 10;

    private Tecnica tecnica;
    private LargoCabello largoCabello;

    //SERVICIO NUEVO
    public Peluqueria(String codigo, String nombreServicio, String profesional, int bloques,
                      Cliente cliente, Tecnica tecnica, LargoCabello largoCabello) {
        super(codigo, nombreServicio, profesional, bloques, cliente);
        setTecnica(tecnica);
        setLargoCabello(largoCabello);
    }

    //SERVICIO EXISTENTE
    public Peluqueria(String codigo, String nombreServicio, String profesional, int bloques,
                      EstadoServicio estado, Cliente cliente, Tecnica tecnica, LargoCabello largoCabello) {
        super(codigo, nombreServicio, profesional, bloques, estado, cliente);
        setTecnica(tecnica);
        setLargoCabello(largoCabello);
    }

    @Override
    public TipoServicio getTipo() {
        return TipoServicio.PELUQUERIA;
    }

    @Override
    public int calcularCosto() {
        int tarifa = TARIFA_BLOQUE;
        if (largoCabello == LargoCabello.LARGO) {
            tarifa = tarifa + RECARGO_LARGO_BLOQUE;
        }
        return tarifa * getBloques();
    }

    @Override
    public int calcularInsumos() {
        return calcularCosto() * PORCENTAJE_INSUMOS / 100;
    }

    public Tecnica getTecnica() {
        return tecnica;
    }

    public void setTecnica(Tecnica tecnica) {
        this.tecnica = Validador.seleccion("Tecnica", tecnica);
    }

    public LargoCabello getLargoCabello() {
        return largoCabello;
    }

    public void setLargoCabello(LargoCabello largoCabello) {
        this.largoCabello = Validador.seleccion("Largo del cabello", largoCabello);
    }

    public enum Tecnica {
        CORTE("Corte"),
        COLOR("Color"),
        PEINADO("Peinado"),
        ALISADO("Alisado");

        private final String etiqueta;

        Tecnica(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    public enum LargoCabello {
        CORTO("Corto"),
        MEDIO("Medio"),
        LARGO("Largo");

        private final String etiqueta;

        LargoCabello(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }
}
