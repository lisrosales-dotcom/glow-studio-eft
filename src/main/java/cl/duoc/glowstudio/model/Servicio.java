package cl.duoc.glowstudio.model;

public abstract class Servicio {

    public static final int BLOQUES_MINIMO = 1; //30MIN
    public static final int BLOQUES_MAXIMO = 8; //4HORAS

    private final String codigo; //C5
    private String nombreServicio;
    private String profesional;
    private int bloques;
    private EstadoServicio estado;
    private Cliente cliente;

    //C6 - CONSTRUCTOR PARA NUEVO SERV.

    protected Servicio(String codigo, String nombreServicio, String profesional, int bloques, Cliente cliente) {
        this(codigo, nombreServicio, profesional, bloques, EstadoServicio.inicial(), cliente);
    }
    protected Servicio(String codigo, String nombreServicio, String profesional, int bloques,
                       EstadoServicio estado, Cliente cliente) {
        TipoServicio tipo = getTipo();
        this.codigo = Validador.formato("Codigo", codigo, tipo.patronCodigo(), tipo.getLetra() + " -0001")
                .toUpperCase();
        setNombreServicio(nombreServicio);
        setProfesional(profesional);
        setBloques(bloques);
        setEstado(estado);
        setCliente(cliente);
    }
    //------METODOS ABSTRACTOS-----

    public abstract TipoServicio getTipo();
    public abstract int calcularCosto();

    public int calcularTotal() {
        int total = calcularCosto();
        if (this instanceof ConInsumos) {
            ConInsumos conInsumos = (ConInsumos) this;
            total = total + conInsumos.calcularInsumos();
        }
        return total;
    }
    public String getDuracionTexto() {
        int minutos = bloques * 30;
        int horas = minutos / 60;
        int resto = minutos % 60;
        if (horas == 0) {
            return resto + " min";
        } else if (resto == 0) {
            return horas + " h";
        } else {
            return horas + " h" + resto + " min";
        }
    }
    public String getCodigo(){
        return codigo;
    }
    public String getNombreServicio() {
        return nombreServicio;
    }
    public void setNombreServicio(String nombreServicio) {
        this.nombreServicio = Validador.texto("Nombre del servicio", nombreServicio, 40);
    }
    public String getProfesional() {
        return profesional;
    }
    public void setProfesional(String profesional) {
        this.profesional = Validador.texto("Profesional", profesional, 40);
    }
    public int getBloques() {
        return bloques;
    }
    public void setBloques(int bloques) {
        this.bloques = Validador.rango("Bloques de 30 minutos", bloques, BLOQUES_MINIMO, BLOQUES_MAXIMO);
    }
    public EstadoServicio getEstado() {
        return estado;
    }
    public void setEstado(EstadoServicio estado) {
        this.estado = Validador.seleccion("Estado", estado);
    }
    public Cliente getCliente() {
        return cliente;
    }
    public void setCliente(Cliente cliente) {
        this.cliente = Validador.seleccion("Cliente", cliente);
    }
    public String getTipoTexto() {
        return getTipo().getEtiqueta();
    }

    public String getDescripcion() {
        return nombreServicio + " (" + getDuracionTexto() + ")";
    }

    public String getClienteTexto() {
        return cliente.getNombre() + " (" + cliente.getRut() + ")";
    }

    public String getEstadoTexto() {
        return estado.getEtiqueta();
    }

    public int getTotal() {
        return calcularTotal();
    }
    @Override
    public String toString() {
        return getTipo() + " " + codigo + " -" + nombreServicio +" (" + estado + " , $" + calcularTotal() + " )";
    }
}
