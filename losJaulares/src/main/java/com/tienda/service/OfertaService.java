package com.tienda.service;

import com.tienda.domain.Oferta;
import com.tienda.domain.TipoOferta;
import com.tienda.repository.OfertaRepository;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OfertaService {

    private final OfertaRepository ofertaRepository;

    @Transactional(readOnly = true)
    public List<Oferta> getOfertas() {
        return ofertaRepository.findAllByOrderByIdOfertaAsc();
    }

    @Transactional(readOnly = true)
    public List<Oferta> getOfertasVigentes() {
        return ofertaRepository.buscarVigentes(LocalDate.now());
    }

    @Transactional(readOnly = true)
    public List<Oferta> getOfertasVigentes(TipoOferta tipo) {
        if (tipo == null) {
            return getOfertasVigentes();
        }
        return ofertaRepository.buscarVigentesPorTipo(LocalDate.now(), tipo);
    }

    //Mapa idProducto -> oferta vigente, para marcar los productos en las tarjetas y en el carrito
    @Transactional(readOnly = true)
    public Map<Integer, Oferta> getMapaOfertasVigentes() {
        Map<Integer, Oferta> mapa = new LinkedHashMap<>();
        for (Oferta oferta : getOfertasVigentes()) {
            mapa.putIfAbsent(oferta.getProducto().getIdProducto(), oferta);
        }
        return mapa;
    }

    @Transactional(readOnly = true)
    public Optional<Oferta> getOferta(Integer idOferta) {
        return ofertaRepository.findById(idOferta);
    }

    @Transactional
    public void save(Oferta oferta) {
        if (oferta.getProducto() == null || oferta.getProducto().getIdProducto() == null) {
            throw new IllegalArgumentException("Debe seleccionar un producto.");
        }
        if (oferta.getTipo() == TipoOferta.DESCUENTO) {
            if (oferta.getPorcentaje() == null || oferta.getPorcentaje() < 1 || oferta.getPorcentaje() > 99) {
                throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 1 y 99.");
            }
        } else {
            // En una oferta 2x1 no se usa porcentaje
            oferta.setPorcentaje(null);
        }
        ofertaRepository.save(oferta);
    }

    @Transactional
    public void delete(Integer idOferta) {
        if (!ofertaRepository.existsById(idOferta)) {
            throw new IllegalArgumentException("La oferta con ID " + idOferta + " no existe.");
        }
        try {
            ofertaRepository.deleteById(idOferta);
            ofertaRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar la oferta. Tiene datos asociados.", e);
        }
    }
}
