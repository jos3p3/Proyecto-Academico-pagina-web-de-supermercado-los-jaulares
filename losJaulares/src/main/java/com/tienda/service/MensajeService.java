package com.tienda.service;

import com.tienda.domain.Mensaje;
import com.tienda.domain.Usuario;
import com.tienda.repository.MensajeRepository;
import com.tienda.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/* Chat de soporte: guarda los mensajes del cliente y una respuesta automática */
@Service
@RequiredArgsConstructor
public class MensajeService {

    private final MensajeRepository mensajeRepository;
    private final UsuarioRepository usuarioRepository;
    private final MessageSource messageSource;

    @Transactional(readOnly = true)
    public List<Mensaje> getMensajes(String username) {
        return usuarioRepository.findByUsername(username)
                .map(u -> mensajeRepository.findByUsuario_IdUsuarioOrderByFechaAscIdMensajeAsc(u.getIdUsuario()))
                .orElse(List.of());
    }

    @Transactional
    public void enviar(String username, String texto, Locale locale) {
        if (texto == null || texto.isBlank()) {
            throw new NegocioException("chat.error.vacio");
        }
        String limpio = texto.trim();
        if (limpio.length() > 500) {
            limpio = limpio.substring(0, 500);
        }
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new NegocioException("usuario.error01"));
        mensajeRepository.save(crear(usuario, limpio, false));
        String respuesta = messageSource.getMessage(claveRespuesta(limpio), null, locale);
        mensajeRepository.save(crear(usuario, respuesta, true));
    }

    private Mensaje crear(Usuario usuario, String texto, boolean deSoporte) {
        Mensaje mensaje = new Mensaje();
        mensaje.setUsuario(usuario);
        mensaje.setTexto(texto);
        mensaje.setDeSoporte(deSoporte);
        mensaje.setFecha(LocalDateTime.now());
        return mensaje;
    }

    /* Respuesta automática según palabras clave del mensaje */
    private String claveRespuesta(String texto) {
        String t = texto.toLowerCase(Locale.ROOT);
        if (t.contains("pedido") || t.contains("orden") || t.contains("order")) {
            return "chat.respuesta.pedido";
        }
        if (t.contains("pago") || t.contains("tarjeta") || t.contains("pay") || t.contains("card")) {
            return "chat.respuesta.pago";
        }
        if (t.contains("envio") || t.contains("envío") || t.contains("entrega") || t.contains("deliver")) {
            return "chat.respuesta.envio";
        }
        if (t.contains("horario") || t.contains("hora") || t.contains("abren") || t.contains("hours")) {
            return "chat.respuesta.horario";
        }
        return "chat.respuesta.general";
    }
}
