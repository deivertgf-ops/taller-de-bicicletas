package RuedaLibre.repository;

import RuedaLibre.dao.BicicletaDao;
import RuedaLibre.model.Bicicleta;
import java.util.List;

public class BicicletaRepository {
    private final BicicletaDao dao;

    public BicicletaRepository(BicicletaDao dao) {
        this.dao = dao;
    }

    public List<Bicicleta> obtenerTodas() {
        return dao.listarTodas();
    }

    public void registrarBicicleta(Bicicleta bicicleta) {
        dao.guardar(bicicleta);
    }

    public void actualizarBicicleta(Bicicleta bicicleta) {
        dao.actualizar(bicicleta);
    }

    public void eliminarBicicleta(String ordenTrabajo) {
        dao.eliminar(ordenTrabajo);
    }

    public int obtenerCantidadPorCiclista(String rutCiclista) {
        return dao.contarBicicletasPorCiclista(rutCiclista);
    }

    // Regla R4: 10% de descuento si el ciclista tiene 3 o más bicicletas registradas
    public int calcularCostoServicio(Bicicleta bicicleta) {
        int cantidadCiclista = dao.contarBicicletasPorCiclista(bicicleta.getRutCiclista());
        return bicicleta.calcularCostoFinal(cantidadCiclista);
    }
}