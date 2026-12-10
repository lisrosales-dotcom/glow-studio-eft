package cl.duoc.glowstudio.model;

public class ManicuraPedicura extends Servicio {

    public static final int TARIFA_BLOQUE = 9000;
    public static final int RECARGO_DISENO_BLOQUE = 3000;

    private Zona zona;
    private boolean disenoArtistico;
    //SERVICIO NUEVO
    public ManicuraPedicura (String codigo, String nombreServicio, String profesional, int bloques,
                            Cliente cliente, Zona zona, boolean disenoArtistico) {
        super(codigo, nombreServicio, profesional, bloques, cliente);
        setZona(zona);
        this.disenoArtistico = disenoArtistico;
    }
    //SERVICIO EXISTENTE
    public ManicuraPedicura(String codigo, String nombreServicio, String profesional, int bloques,
                            EstadoServicio estado, Cliente cliente, Zona zona, boolean disenoArtistico) {
        super(codigo, nombreServicio, profesional, bloques, estado, cliente);
        setZona(zona);
        this.disenoArtistico = disenoArtistico;
    }

    @Override
    public TipoServicio getTipo() {
        return TipoServicio.MANICURA;
    }

    @Override
    public int calcularCosto() {
        int tarifa = TARIFA_BLOQUE;
        if (disenoArtistico) {
            tarifa = tarifa + RECARGO_DISENO_BLOQUE;
        }
        return tarifa * getBloques();
    }
    public Zona getZona() {
        return zona;
    }

    public void setZona(Zona zona) {
        this.zona = Validador.seleccion("Zona", zona);
    }
    public boolean isDisenoArtistico() {
        return disenoArtistico;
    }

    public void setDisenoArtistico(boolean disenoArtistico) {
        this.disenoArtistico = disenoArtistico;
    }

    public enum Zona {
        MANOS("Manos"),
        PIES("Pies"),
        AMBAS("Ambas");

        private final String etiqueta;

        Zona(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }
}
