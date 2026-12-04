package com.tienda.service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/*
 * Almacena las imágenes que se suben desde los formularios en una carpeta local
 * (propiedad app.upload.dir) y devuelve la ruta pública /uploads/... para guardarla
 * en la base de datos. Cumple el mismo papel que FirebaseStorageService del proyecto
 * de referencia, sin necesitar credenciales de la nube.
 */
@Slf4j
@Service
public class LocalStorageService {

    private static final Set<String> EXTENSIONES = Set.of(".png", ".jpg", ".jpeg", ".gif", ".webp");

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    private Path carpetaRaiz;

    @PostConstruct
    public void inicializar() throws IOException {
        carpetaRaiz = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(carpetaRaiz);
        log.info("Las imágenes subidas se guardan en {}", carpetaRaiz);
    }

    //Guarda la imagen y devuelve la ruta pública con la que se mostrará en las vistas
    public String uploadImage(MultipartFile localFile, String folder, Integer id) throws IOException {
        String contentType = localFile.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw new IOException("El archivo seleccionado no es una imagen.");
        }
        String extension = obtenerExtension(localFile.getOriginalFilename());
        // Se genera el nombre del archivo con un formato consistente.
        String fileName = "img" + getFormattedNumber(id) + extension;
        Path carpeta = carpetaRaiz.resolve(folder).normalize();
        if (!carpeta.startsWith(carpetaRaiz)) {
            throw new IOException("Carpeta de destino inválida.");
        }
        Files.createDirectories(carpeta);
        try (InputStream entrada = localFile.getInputStream()) {
            Files.copy(entrada, carpeta.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        }
        // El parámetro v evita que el navegador muestre una versión anterior en caché
        return "/uploads/" + folder + "/" + fileName + "?v=" + System.currentTimeMillis();
    }

    private String obtenerExtension(String originalName) {
        if (originalName != null && originalName.contains(".")) {
            String ext = originalName.substring(originalName.lastIndexOf('.')).toLowerCase(Locale.ROOT);
            if (EXTENSIONES.contains(ext)) {
                return ext;
            }
        }
        return ".png";
    }

    /**
     * Genera un string numérico con un formato de 14 dígitos, rellenado con
     * ceros a la izquierda.
     */
    private String getFormattedNumber(long id) {
        return String.format("%014d", id);
    }
}
