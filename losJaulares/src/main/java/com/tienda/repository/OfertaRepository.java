package com.tienda.repository;

import com.tienda.domain.Oferta;
import com.tienda.domain.TipoOferta;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OfertaRepository extends JpaRepository<Oferta, Integer> {

    //Consulta JPQL: ofertas activas, no vencidas y de productos activos
    @Query("SELECT o FROM Oferta o WHERE o.activo = true AND o.producto.activo = true"
            + " AND (o.fechaFin IS NULL OR o.fechaFin >= :hoy) ORDER BY o.idOferta ASC")
    public List<Oferta> buscarVigentes(@Param("hoy") LocalDate hoy);

    //Igual que la anterior, filtrando por tipo (pestañas "2X1" y "Descuentos")
    @Query("SELECT o FROM Oferta o WHERE o.activo = true AND o.producto.activo = true"
            + " AND (o.fechaFin IS NULL OR o.fechaFin >= :hoy) AND o.tipo = :tipo ORDER BY o.idOferta ASC")
    public List<Oferta> buscarVigentesPorTipo(@Param("hoy") LocalDate hoy, @Param("tipo") TipoOferta tipo);

    public List<Oferta> findAllByOrderByIdOfertaAsc();
}
