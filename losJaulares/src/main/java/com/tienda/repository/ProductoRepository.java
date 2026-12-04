package com.tienda.repository;

import com.tienda.domain.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    public List<Producto> findByActivoTrue();

    //Consulta derivada: productos destacados para la página de inicio
    public List<Producto> findByActivoTrueAndDestacadoTrueOrderByIdProductoAsc();

    //Consulta derivada navegando la relación con Categoria (categoria.idCategoria)
    public List<Producto> findByCategoria_IdCategoriaAndActivoTrueOrderByDescripcionAsc(Integer idCategoria);

    //Consulta derivada: productos de una categoría filtrados por subcategoría (pestaña)
    public List<Producto> findByCategoria_IdCategoriaAndSubcategoriaAndActivoTrueOrderByDescripcionAsc(Integer idCategoria, String subcategoria);

    //Consulta JPQL para la barra de búsqueda (nombre, subcategoría o categoría)
    @Query(value = "SELECT p FROM Producto p WHERE p.activo = true AND ("
            + " LOWER(p.descripcion) LIKE LOWER(CONCAT('%', :texto, '%'))"
            + " OR LOWER(p.subcategoria) LIKE LOWER(CONCAT('%', :texto, '%'))"
            + " OR LOWER(p.categoria.descripcion) LIKE LOWER(CONCAT('%', :texto, '%')))"
            + " ORDER BY p.descripcion ASC")
    public List<Producto> buscar(@Param("texto") String texto);

    //Consulta SQL nativa: subcategorías (pestañas) de una categoría
    @Query(nativeQuery = true,
            value = "SELECT DISTINCT p.subcategoria FROM producto p"
            + " WHERE p.id_categoria = :idCategoria AND p.activo = true"
            + " AND p.subcategoria IS NOT NULL AND p.subcategoria <> ''"
            + " ORDER BY p.subcategoria")
    public List<String> subcategoriasPorCategoria(@Param("idCategoria") Integer idCategoria);

    public boolean existsByCodigo(String codigo);
}
