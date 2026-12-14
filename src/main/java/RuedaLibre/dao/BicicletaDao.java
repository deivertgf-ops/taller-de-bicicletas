package RuedaLibre.dao;

import RuedaLibre.model.Bicicleta;
import java.util.List;

public interface BicicletaDao {
    List<Bicicleta> listarTodas();
    void guardar(Bicicleta bicicleta);
    void actualizar(Bicicleta bicicleta);
    void eliminar(String ordenTrabajo);
    int contarBicicletasPorCiclista(String rutCiclista);
}