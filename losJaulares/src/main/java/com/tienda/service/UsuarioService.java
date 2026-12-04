package com.tienda.service;

import com.tienda.domain.Rol;
import com.tienda.domain.Usuario;
import com.tienda.repository.MensajeRepository;
import com.tienda.repository.PedidoRepository;
import com.tienda.repository.RolRepository;
import com.tienda.repository.UsuarioRepository;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioService {

    public static final String ROL_USER = "USER";
    public static final String ROL_ADMIN = "ADMIN";

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PedidoRepository pedidoRepository;
    private final MensajeRepository mensajeRepository;
    private final PasswordEncoder passwordEncoder;
    private final LocalStorageService localStorageService;

    @Transactional(readOnly = true)
    public List<Usuario> getUsuarios() {
        return usuarioRepository.findAllByOrderByIdUsuarioAsc();
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuario(Integer idUsuario) {
        return usuarioRepository.findById(idUsuario);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public List<Rol> getRoles() {
        return rolRepository.findAll();
    }

    /* Registro desde la pantalla "Registro": se crea con el rol USER */
    @Transactional
    public Usuario registrar(String username, String telefono, String correo, String password) {
        validarUnicos(null, username, correo);
        Usuario usuario = new Usuario();
        usuario.setUsername(username.trim());
        usuario.setTelefono(telefono == null ? null : telefono.trim());
        usuario.setCorreo(correo.trim());
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setActivo(true);
        usuario.setRoles(new HashSet<>(Set.of(getRol(ROL_USER))));
        return usuarioRepository.save(usuario);
    }

    /* Mantenimiento de usuarios (ADMIN) */
    @Transactional
    public void save(Usuario datos, String nuevaClave, List<Integer> idRoles, MultipartFile imagenFile) {
        Usuario usuario;
        if (datos.getIdUsuario() == null) {
            if (nuevaClave == null || nuevaClave.isBlank()) {
                throw new NegocioException("usuario.error.clave");
            }
            validarUnicos(null, datos.getUsername(), datos.getCorreo());
            usuario = new Usuario();
        } else {
            usuario = usuarioRepository.findById(datos.getIdUsuario())
                    .orElseThrow(() -> new NegocioException("usuario.error01"));
            validarUnicos(usuario.getIdUsuario(), datos.getUsername(), datos.getCorreo());
        }
        usuario.setUsername(datos.getUsername().trim());
        usuario.setPrimerNombre(datos.getPrimerNombre());
        usuario.setSegundoNombre(datos.getSegundoNombre());
        usuario.setCorreo(datos.getCorreo().trim());
        usuario.setTelefono(datos.getTelefono());
        usuario.setActivo(datos.isActivo());
        if (nuevaClave != null && !nuevaClave.isBlank()) {
            usuario.setPassword(passwordEncoder.encode(nuevaClave));
        }
        Set<Rol> roles = new HashSet<>();
        if (idRoles != null) {
            roles.addAll(rolRepository.findAllById(idRoles));
        }
        if (roles.isEmpty()) {
            roles.add(getRol(ROL_USER));
        }
        usuario.setRoles(roles);
        usuario = usuarioRepository.save(usuario);
        guardarImagen(usuario, imagenFile);
    }

    /* Pantalla "Perfil": actualizar información */
    @Transactional
    public void actualizarPerfil(String username, String primerNombre, String segundoNombre, String telefono) {
        Usuario usuario = getUsuarioObligatorio(username);
        usuario.setPrimerNombre(limpiar(primerNombre));
        usuario.setSegundoNombre(limpiar(segundoNombre));
        usuario.setTelefono(limpiar(telefono));
        usuarioRepository.save(usuario);
    }

    /* Pantalla "Perfil": cambiar imagen */
    @Transactional
    public void cambiarImagen(String username, MultipartFile imagenFile) {
        if (imagenFile == null || imagenFile.isEmpty()) {
            throw new NegocioException("perfil.error.imagen");
        }
        guardarImagen(getUsuarioObligatorio(username), imagenFile);
    }

    /* Recuperar contraseña: se valida que el usuario y el correo coincidan */
    @Transactional(readOnly = true)
    public Optional<Usuario> buscarParaRecuperar(String username, String correo) {
        if (username == null || correo == null) {
            return Optional.empty();
        }
        return usuarioRepository.findByUsernameAndCorreoIgnoreCase(username.trim(), correo.trim())
                .filter(Usuario::isActivo);
    }

    @Transactional
    public void cambiarClave(String username, String nuevaClave) {
        Usuario usuario = getUsuarioObligatorio(username);
        usuario.setPassword(passwordEncoder.encode(nuevaClave));
        usuarioRepository.save(usuario);
    }

    /*
     * Pantalla "Perfil": borrar cuenta. Si el usuario tiene pedidos se desactiva
     * (para conservar el historial de ventas); si no, se elimina definitivamente.
     */
    @Transactional
    public void darDeBaja(String username) {
        Usuario usuario = getUsuarioObligatorio(username);
        mensajeRepository.deleteByUsuario_IdUsuario(usuario.getIdUsuario());
        if (pedidoRepository.countByUsuario_IdUsuario(usuario.getIdUsuario()) > 0) {
            usuario.setActivo(false);
            usuarioRepository.save(usuario);
        } else {
            usuarioRepository.delete(usuario);
        }
    }

    /* Mantenimiento de usuarios (ADMIN): eliminar */
    @Transactional
    public void delete(Integer idUsuario) {
        if (!usuarioRepository.existsById(idUsuario)) {
            throw new IllegalArgumentException("El usuario con ID " + idUsuario + " no existe.");
        }
        if (pedidoRepository.countByUsuario_IdUsuario(idUsuario) > 0) {
            throw new IllegalStateException("No se puede eliminar el usuario. Tiene pedidos asociados.");
        }
        try {
            mensajeRepository.deleteByUsuario_IdUsuario(idUsuario);
            usuarioRepository.deleteById(idUsuario);
            usuarioRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar el usuario. Tiene datos asociados.", e);
        }
    }

    private void validarUnicos(Integer idActual, String username, String correo) {
        usuarioRepository.findByUsername(username == null ? "" : username.trim())
                .filter(u -> !u.getIdUsuario().equals(idActual))
                .ifPresent(u -> {
                    throw new NegocioException("registro.error.usuarioExiste", username);
                });
        usuarioRepository.findByCorreoIgnoreCase(correo == null ? "" : correo.trim())
                .filter(u -> !u.getIdUsuario().equals(idActual))
                .ifPresent(u -> {
                    throw new NegocioException("registro.error.correoExiste", correo);
                });
    }

    private void guardarImagen(Usuario usuario, MultipartFile imagenFile) {
        if (imagenFile != null && !imagenFile.isEmpty()) {
            try {
                usuario.setRutaImagen(localStorageService.uploadImage(imagenFile, "usuario", usuario.getIdUsuario()));
                usuarioRepository.save(usuario);
            } catch (IOException e) {
                log.warn("No fue posible almacenar la imagen del usuario {}", usuario.getIdUsuario(), e);
                throw new NegocioException("perfil.error.imagen");
            }
        }
    }

    private Usuario getUsuarioObligatorio(String username) {
        return usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new NegocioException("usuario.error01"));
    }

    private Rol getRol(String nombre) {
        return rolRepository.findByRol(nombre)
                .orElseThrow(() -> new IllegalStateException("No existe el rol " + nombre + " en la base de datos."));
    }

    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
