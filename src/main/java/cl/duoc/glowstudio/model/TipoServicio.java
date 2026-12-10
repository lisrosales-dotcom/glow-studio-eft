package cl.duoc.glowstudio.model;

public enum TipoServicio {
    MANICURA("Manicura y pedicura", 'M'),
    FACIAL("Tratamiento facial", 'F'),
    PELUQUERIA("Peluqueria y estilismo",'P');

    private final String etiqueta;
    private final char letra;

    TipoServicio(String etiqueta, char letra) {
        this.etiqueta = etiqueta;
        this.letra = letra;
    }

    public String getEtiqueta(){
        return etiqueta;
    }

    public char getLetra() {
        return letra;
    }

    public String patronCodigo() {
        return letra + "-\\d{4}";
    }
}
