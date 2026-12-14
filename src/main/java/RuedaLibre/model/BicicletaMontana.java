package RuedaLibre.model;

import java.util.List;

public class BicicletaMontana extends Bicicleta {
    public static final List<String> SUSPENSIONES_VALIDAS = List.of("Rígida", "Delantera", "Doble");

    private String tipoSuspension;
    private int cantidadVelocidades;

    public BicicletaMontana(String ordenTrabajo, String marca, int aro, String materialMarco,
                            String estado, Ciclista ciclista, String tipoSuspension, int cantidadVelocidades) {
        super(ordenTrabajo, marca, aro, materialMarco, estado, ciclista);
        if (!ordenTrabajo.toUpperCase().startsWith("OT-MT")) {
            throw new IllegalArgumentException("Una Bicicleta de Montaña debe tener orden de trabajo con prefijo OT-MT.");
        }
        setTipoSuspension(tipoSuspension);
        setCantidadVelocidades(cantidadVelocidades);
    }

    @Override
    public int calcularCostoBase() {
        int costo = 25000;
        if ("Doble".equals(tipoSuspension)) {
            costo += 10000;
        } else if ("Delantera".equals(tipoSuspension)) {
            costo += 4000;
        }
        if ("Carbono".equals(getMaterialMarco())) {
            costo += 3000;
        }
        return costo;
    }

    @Override
    public String generarChecklistSeguridad() {
        return "CHECKLIST DE SEGURIDAD - BICICLETA DE MONTAÑA [" + getOrdenTrabajo() + "]\n" +
                "• Marca / Aro / Marco: " + getMarca() + " | Aro " + getAro() + " | " + getMaterialMarco() + "\n" +
                "• [OK] Alineación de discos, pastillas y purgado/ajuste de frenos\n" +
                "• [OK] Torque de pernos de bieletas, tee, tija y ejes pasantes\n" +
                "• [OK] Presión de neumáticos MTB (25 - 35 PSI) y sellado\n" +
                "• [OK] Indexado de transmisión de " + cantidadVelocidades + " velocidades y desgaste de cadena\n" +
                "• [OK] Rebote y bloqueo de suspensión (" + tipoSuspension + ")";
    }

    @Override
    public String getTipoNombre() {
        return "Montaña";
    }

    @Override
    public String getDetalleEspecifico() {
        return "Suspensión: " + tipoSuspension + " | Velocidades: " + cantidadVelocidades + "v";
    }

    public String getTipoSuspension() {
        return tipoSuspension;
    }

    public void setTipoSuspension(String tipoSuspension) {
        if (tipoSuspension == null || !SUSPENSIONES_VALIDAS.contains(tipoSuspension)) {
            throw new IllegalArgumentException("Tipo de suspensión inválido. Opciones: Rígida, Delantera, Doble.");
        }
        this.tipoSuspension = tipoSuspension;
    }

    public int getCantidadVelocidades() {
        return cantidadVelocidades;
    }

    public void setCantidadVelocidades(int cantidadVelocidades) {
        if (cantidadVelocidades < 7 || cantidadVelocidades > 12) {
            throw new IllegalArgumentException("La cantidad de velocidades debe estar entre 7 y 12.");
        }
        this.cantidadVelocidades = cantidadVelocidades;
    }
}
