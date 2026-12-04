package com.tienda.controller;

import com.tienda.service.CategoriaService;
import com.tienda.service.OfertaService;
import com.tienda.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class IndexController {

    // Las últimas versiones de Spring recomiendan utilizar final y constructor en lugar de @Autowired
    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    private final OfertaService ofertaService;

    /* Pantalla "menu" del prototipo: categorías, carrusel de ofertas y productos destacados */
    @GetMapping("/")
    public String cargarPaginaInicio(Model model) {
        model.addAttribute("categorias", categoriaService.getCategorias(true));
        var ofertas = ofertaService.getOfertasVigentes();
        model.addAttribute("ofertasCarrusel", ofertas.size() > 5 ? ofertas.subList(0, 5) : ofertas);
        model.addAttribute("productos", productoService.getDestacados());
        model.addAttribute("mapaOfertas", ofertaService.getMapaOfertasVigentes());
        return "index";
    }

    /* Barra de búsqueda del encabezado */
    @GetMapping("/buscar")
    public String buscar(@RequestParam(value = "q", required = false) String texto, Model model) {
        model.addAttribute("texto", texto);
        model.addAttribute("productos", productoService.buscar(texto));
        model.addAttribute("mapaOfertas", ofertaService.getMapaOfertasVigentes());
        return "tienda/busqueda";
    }
}
