package cl.duoc.glowstudio.model;

public enum EstadoServicio {
        AGENDADO("Agendado"),
        EN_ATENCION("En atención"),
        FINALIZADO("Finalizado");

        private final String etiqueta;

        EstadoServicio(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        public String getEtiqueta() {

            return etiqueta;
        }

        public static EstadoServicio inicial () {
            return AGENDADO;
        }

        public EstadoServicio siguiente() {
            switch (this) {
                case AGENDADO:
                    return EN_ATENCION;
                case EN_ATENCION:
                    return FINALIZADO;
                default:
                    return null;
            }
        }

        public boolean esUltimo() {
            return siguiente() == null;
    }

    public boolean permiteCambioA(EstadoServicio nuevo) {
            return nuevo == this || nuevo == siguiente();
    }
    @Override
    public String toString(){
            return etiqueta;
    }
}

