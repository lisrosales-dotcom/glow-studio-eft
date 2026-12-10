package cl.duoc.glowstudio.model;

public class TratamientoFacial extends Servicio implements ConInsumos {
    public static final int TARIFA_BLOQUE = 14000;
    public static final int RECARGO_PROTOCOLO_BLOQUE = 3000;
    public static final int PASOS_UMBRAL = 6;
    public static final int INSUMOS_FIJOS = 2500;
    public static final int PASOS_MINIMO = 3;
    public static final int PASOS_MAXIMO = 10;

    private TipoPiel tipoPiel;
    private int pasos;

    //SERVICIO NUEVO
    public TratamientoFacial(String codigo, String nombreServicio, String profesional, int bloques,
                             Cliente cliente, TipoPiel tipoPiel, int pasos) {
        super(codigo, nombreServicio, profesional, bloques, cliente);
        setTipoPiel(tipoPiel);
        setPasos(pasos);
    }

    //SERVICIO EXISTENTE
    public TratamientoFacial(String codigo, String nombreServicio, String profesional, int bloques,
                             EstadoServicio estado, Cliente cliente, TipoPiel tipoPiel, int pasos) {
        super(codigo, nombreServicio, profesional, bloques, estado, cliente);
        setTipoPiel(tipoPiel);
        setPasos(pasos);
    }

    @Override
    public TipoServicio getTipo() {
        return TipoServicio.FACIAL;
    }

    @Override
    public int calcularCosto() {
        int tarifa = TARIFA_BLOQUE;
        if (pasos > PASOS_UMBRAL) {
            tarifa = tarifa + RECARGO_PROTOCOLO_BLOQUE;
        }
        return tarifa * getBloques();
    }

    @Override
    public int calcularInsumos() {
        return INSUMOS_FIJOS;
    }
    public TipoPiel getTipoPiel() {
        return tipoPiel;
    }

    public void setTipoPiel(TipoPiel tipoPiel) {
        this.tipoPiel = Validador.seleccion("Tipo de piel", tipoPiel);
    }

    public int getPasos() {
        return pasos;
    }
    public void setPasos(int pasos) {
        this.pasos = Validador.rango("Pasos del protocolo", pasos, PASOS_MINIMO, PASOS_MAXIMO);
    }

    public enum TipoPiel {
        NORMAL("Normal"),
        MIXTA("Mixta"),
        SECA("Seca"),
        GRASA("Grasa"),
        SENSIBLE("Sensible");

        private final String etiqueta;

        TipoPiel(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }
}
