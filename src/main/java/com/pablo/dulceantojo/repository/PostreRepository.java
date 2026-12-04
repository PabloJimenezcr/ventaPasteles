package com.pablo.dulceantojo.repository;

import com.pablo.dulceantojo.domain.Postre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface PostreRepository extends JpaRepository<Postre, Integer> {
    List<Postre> findByActivoTrueOrderByNombreAsc();
    List<Postre> findByActivoTrueAndCategoria_IdCategoriaOrderByNombreAsc(Integer idCategoria);

    @Query("select p from Postre p where p.activo = true and p.existencias > 0 and p.precio between :minimo and :maximo order by p.precio asc")
    List<Postre> buscarDisponiblesPorPrecio(@Param("minimo") BigDecimal minimo,
                                            @Param("maximo") BigDecimal maximo);

    @Query(value = "select p.nombre as nombre, sum(d.cantidad) as unidadesVendidas, " +
            "sum(d.cantidad * d.precio_historico) as montoTotal " +
            "from detalle_pedido d join postre p on p.id_postre = d.id_postre " +
            "join pedido pe on pe.id_pedido = d.id_pedido " +
            "where pe.estado <> 'Anulado' group by p.id_postre, p.nombre order by montoTotal desc",
            nativeQuery = true)
    List<ReporteVentaPostre> reporteVentasPorPostre();

    interface ReporteVentaPostre {
        String getNombre();
        Long getUnidadesVendidas();
        BigDecimal getMontoTotal();
    }
}
