package com.tienda.repository;

import com.tienda.domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    public Optional<Usuario> findByUsername(String username);

    public Optional<Usuario> findByUsernameAndCorreoIgnoreCase(String username, String correo);

    public boolean existsByUsername(String username);

    public Optional<Usuario> findByCorreoIgnoreCase(String correo);

    public List<Usuario> findAllByOrderByIdUsuarioAsc();
}
