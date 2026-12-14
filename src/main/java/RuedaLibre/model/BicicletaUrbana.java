package RuedaLibre.model;

import java.util.List;

public class BicicletaUrbana extends Bicicleta {
    public static final List<String> FRENOS_VALIDOS = List.of("V-Brake", "Disco Mecánico", "Contrapedal");
    public static final List<String> ACCESORIOS_VALIDOS = List.of("Sí", "No");

    private String tipoFreno;
    private String incluyeAccesorios;

    public BicicletaUrbana(String ordenTrabajo, String marca, int aro, String materialMarco, String estado, Ciclista ciclista, String tipoFreno, String incluyeAccesorios) {
        super(ordenTrabajo, marca, aro, materialMarco, estado, ciclista);
        if (!ordenTrabajo.toUpperCase().startsWith("OT-UR")) {
            throw new IllegalArgumentException("Una Bicicleta Urbana debe tener orden de trabajo con prefijo OT-UR.");
        }
        setTipoFreno(tipoFreno);
        setIncluyeAccesorios(incluyeAccesorios);
    }

    @Override
    public int calcularCostoBase() {
        int costo = 18000;
        if ("Disco Mecánico".equals(tipoFreno)) {
            costo += 4000;
        }
        if ("Sí".equals(incluyeAccesorios)) {
            costo += 2000;
        }
        return costo;
    }

    @Override
    public String generarChecklistSeguridad() {
        return "CHECKLIST DE SEGURIDAD - BICICLETA URBANA [" + getOrdenTrabajo() + "]\n" +
                "• Marca / Aro / Marco: " + getMarca() + " | Aro " + getAro() + " | " + getMaterialMarco() + "\n" +
                "• [OK] Ajuste y tensión de freno (" + tipoFreno + ")\n" +
                "• [OK] Torque de pernos de potencia, manubrio y ejes de rueda\n" +
                "• [OK] Presión de neumáticos urbanos (45 - 65 PSI)\n" +
                "• [OK] Lubricación y estado de transmisión urbana\n" +
                ("Sí".equals(incluyeAccesorios)
                        ? "• [OK] Fijación firme de parrilla y tapabarros"
                        : "• [N/A] Sin accesorios adicionales instalados");
    }

    @Override
    public String getTipoNombre() {
        return "Urbana";
    }

    @Override
    public String getDetalleEspecifico() {
        return "Freno: " + tipoFreno + " | Accesorios: " + incluyeAccesorios;
    }

    public String getTipoFreno() {
        return tipoFreno;
    }

    public void setTipoFreno(String tipoFreno) {
        if (tipoFreno == null || !FRENOS_VALIDOS.contains(tipoFreno)) {
            throw new IllegalArgumentException("Tipo de freno inválido. Opciones: V-Brake, Disco Mecánico, Contrapedal.");
        }
        this.tipoFreno = tipoFreno;
    }

    public String getIncluyeAccesorios() {
        return incluyeAccesorios;
    }

    public void setIncluyeAccesorios(String incluyeAccesorios) {
        if (incluyeAccesorios == null || !ACCESORIOS_VALIDOS.contains(incluyeAccesorios)) {
            throw new IllegalArgumentException("Opción de accesorios inválida. Use 'Sí' o 'No'.");
        }
        this.incluyeAccesorios = incluyeAccesorios;
    }
}