package com.tienda.repository;

import com.tienda.domain.EstadoPedido;
import com.tienda.domain.Pedido;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    //Pedidos de un usuario según su estado (pestañas "Pedidos" y "Pedidos anteriores")
    public List<Pedido> findByUsuario_IdUsuarioAndEstadoInOrderByFechaDesc(Integer idUsuario, Collection<EstadoPedido> estados);

    public List<Pedido> findAllByOrderByFechaDesc();

    public long countByUsuario_IdUsuario(Integer idUsuario);
}
