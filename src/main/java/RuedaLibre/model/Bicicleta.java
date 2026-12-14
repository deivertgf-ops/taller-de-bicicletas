package RuedaLibre.model;

import java.util.List;

public abstract class Bicicleta implements ICertificableSeguridad {
    public static final List<String> MATERIALES_VALIDOS = List.of("Aluminio", "Acero", "Carbono");
    public static final List<String> ESTADOS_VALIDOS = List.of(
            "Recepcionada",
            "En diagnóstico",
            "En reparación",
            "Lista para entrega"
    );

    private final String ordenTrabajo; // Inmutable una vez registrada (C5)
    private String marca;
    private int aro;
    private String materialMarco;
    private String estado;
    private Ciclista ciclista;

    public Bicicleta(String ordenTrabajo, String marca, int aro, String materialMarco, String estado, Ciclista ciclista) {
        if (ordenTrabajo == null || !ordenTrabajo.trim().matches("^OT-(UR|MT)[0-9]{4}$")) {
            throw new IllegalArgumentException("Orden de trabajo inválida. Formato requerido: OT-UR0000 o OT-MT0000.");
        }
        this.ordenTrabajo = ordenTrabajo.trim().toUpperCase();
        setMarca(marca);
        setAro(aro);
        setMaterialMarco(materialMarco);
        setEstado(estado == null || estado.isBlank() ? "Recepcionada" : estado);
        setCiclista(ciclista);
    }

    // Cálculo base por tipo (C2)
    public abstract int calcularCostoBase();

    // Regla R4: 10% de descuento si el ciclista tiene 3 o más bicicletas registradas
    public int calcularCostoFinal(int cantidadBicicletasCiclista) {
        int costo = calcularCostoBase();
        if (cantidadBicicletasCiclista >= 3) {
            costo = (int) Math.round(costo * 0.90);
        }
        return costo;
    }

    public abstract String getTipoNombre();

    public abstract String getDetalleEspecifico();

    public String getOrdenTrabajo() {
        return ordenTrabajo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca de la bicicleta es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public int getAro() {
        return aro;
    }

    public void setAro(int aro) {
        if (aro < 16 || aro > 29) {
            throw new IllegalArgumentException("El aro de rueda debe ser un entero entre 16 y 29.");
        }
        this.aro = aro;
    }

    public String getMaterialMarco() {
        return materialMarco;
    }

    public void setMaterialMarco(String materialMarco) {
        if (materialMarco == null || !MATERIALES_VALIDOS.contains(materialMarco)) {
            throw new IllegalArgumentException("Material inválido. Opciones permitidas: Aluminio, Acero, Carbono.");
        }
        this.materialMarco = materialMarco;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado)) {
            throw new IllegalArgumentException("Estado no válido: " + estado);
        }
        this.estado = estado;
    }

    public Ciclista getCiclista() {
        return ciclista;
    }

    public void setCiclista(Ciclista ciclista) {
        if (ciclista == null) {
            throw new IllegalArgumentException("Debe asociar un ciclista dueño de la bicicleta.");
        }
        this.ciclista = ciclista;
    }

    public String getRutCiclista() {
        return ciclista.getRut();
    }

    public String getNombreCiclista() {
        return ciclista.getNombreCompleto();
    }
}
