package com.tienda.service;

import com.tienda.domain.Producto;
import com.tienda.repository.ProductoRepository;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductoService {

    // El repositorio es final para asegurar la inmutabilidad
    private final ProductoRepository productoRepository;
    private final LocalStorageService localStorageService;

    @Transactional(readOnly = true)
    public List<Producto> getProductos(boolean activo) {
        if (activo) { //Sólo activos...
            return productoRepository.findByActivoTrue();
        }
        return productoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Producto> getDestacados() {
        return productoRepository.findByActivoTrueAndDestacadoTrueOrderByIdProductoAsc();
    }

    //Productos de una categoría; si se indica subcategoría se filtra por la pestaña elegida
    @Transactional(readOnly = true)
    public List<Producto> getProductosPorCategoria(Integer idCategoria, String subcategoria) {
        if (subcategoria == null || subcategoria.isBlank()) {
            return productoRepository.findByCategoria_IdCategoriaAndActivoTrueOrderByDescripcionAsc(idCategoria);
        }
        return productoRepository.findByCategoria_IdCategoriaAndSubcategoriaAndActivoTrueOrderByDescripcionAsc(idCategoria, subcategoria);
    }

    @Transactional(readOnly = true)
    public List<String> getSubcategorias(Integer idCategoria) {
        return productoRepository.subcategoriasPorCategoria(idCategoria);
    }

    @Transactional(readOnly = true)
    public List<Producto> buscar(String texto) {
        if (texto == null || texto.isBlank()) {
            return productoRepository.findByActivoTrue();
        }
        return productoRepository.buscar(texto.trim());
    }

    @Transactional(readOnly = true)
    public Optional<Producto> getProducto(Integer idProducto) {
        return productoRepository.findById(idProducto);
    }

    @Transactional(readOnly = true)
    public List<Producto> getProductosPorIds(Iterable<Integer> ids) {
        return productoRepository.findAllById(ids);
    }

    @Transactional
    public void save(Producto producto, MultipartFile imagenFile) {
        if (producto.getSubcategoria() != null && producto.getSubcategoria().isBlank()) {
            producto.setSubcategoria(null);
        }
        if (producto.getRutaImagen() != null && producto.getRutaImagen().isBlank()) {
            producto.setRutaImagen(null);
        }
        producto = productoRepository.save(producto);
        if (imagenFile != null && !imagenFile.isEmpty()) { //Si no está vacío... pasaron una imagen...
            try {
                String rutaImagen = localStorageService.uploadImage(imagenFile, "producto", producto.getIdProducto());
                producto.setRutaImagen(rutaImagen);
                productoRepository.save(producto);
            } catch (IOException e) {
                log.warn("No fue posible almacenar la imagen del producto {}", producto.getIdProducto(), e);
            }
        }
    }

    @Transactional
    public void delete(Integer idProducto) {
        // Verifica si el producto existe antes de intentar eliminarlo
        if (!productoRepository.existsById(idProducto)) {
            throw new IllegalArgumentException("El producto con ID " + idProducto + " no existe.");
        }
        try {
            productoRepository.deleteById(idProducto);
            productoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            // Tiene ofertas o pedidos asociados
            throw new IllegalStateException("No se puede eliminar el producto. Tiene datos asociados.", e);
        }
    }
}
