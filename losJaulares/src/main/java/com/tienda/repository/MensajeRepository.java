package com.tienda.repository;

import com.tienda.domain.Mensaje;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MensajeRepository extends JpaRepository<Mensaje, Integer> {

    public List<Mensaje> findByUsuario_IdUsuarioOrderByFechaAscIdMensajeAsc(Integer idUsuario);

    public void deleteByUsuario_IdUsuario(Integer idUsuario);
}
