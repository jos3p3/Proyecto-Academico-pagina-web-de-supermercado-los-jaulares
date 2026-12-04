package com.tienda.controller;

import com.tienda.domain.Categoria;
import com.tienda.domain.Producto;
import com.tienda.domain.TipoOferta;
import com.tienda.service.CategoriaService;
import com.tienda.service.OfertaService;
import com.tienda.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/tienda")
public class TiendaController {

    private final CategoriaService categoriaService;
    private final ProductoService productoService;
    private final OfertaService ofertaService;
    private final MessageSource messageSource;

    /* Pantallas "General / Opción 1 / Opción 2": productos de una categoría con pestañas por subcategoría */
    @GetMapping("/categoria/{idCategoria}")
    public String categoria(@PathVariable("idCategoria") Integer idCategoria,
            @RequestParam(value = "sub", required = false) String subcategoria,
            Model model, RedirectAttributes redirectAttributes) {
        var categoriaOptional = categoriaService.getCategoria(idCategoria).filter(Categoria::isActivo);
        if (categoriaOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", mensaje("categoria.error01"));
            return "redirect:/";
        }
        String sub = subcategoria == null || subcategoria.isBlank() ? null : subcategoria;
        model.addAttribute("categoria", categoriaOptional.get());
        model.addAttribute("subcategorias", productoService.getSubcategorias(idCategoria));
        model.addAttribute("subActual", sub);
        model.addAttribute("productos", productoService.getProductosPorCategoria(idCategoria, sub));
        model.addAttribute("mapaOfertas", ofertaService.getMapaOfertasVigentes());
        return "tienda/categoria";
    }

    /* "Ver más" de Ofertas: pestañas General / 2X1 / Descuentos */
    @GetMapping("/ofertas")
    public String ofertas(@RequestParam(value = "tipo", required = false) String tipo, Model model) {
        TipoOferta tipoOferta = null;
        String pestana = "general";
        if ("2x1".equalsIgnoreCase(tipo)) {
            tipoOferta = TipoOferta.DOS_POR_UNO;
            pestana = "2x1";
        } else if ("descuentos".equalsIgnoreCase(tipo)) {
            tipoOferta = TipoOferta.DESCUENTO;
            pestana = "descuentos";
        }
        model.addAttribute("pestana", pestana);
        model.addAttribute("ofertas", ofertaService.getOfertasVigentes(tipoOferta));
        return "tienda/ofertas";
    }

    /* "Vista del producto" con pestañas Descripción / Características */
    @GetMapping("/producto/{idProducto}")
    public String producto(@PathVariable("idProducto") Integer idProducto, Model model,
            RedirectAttributes redirectAttributes) {
        var productoOptional = productoService.getProducto(idProducto).filter(Producto::isActivo);
        if (productoOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", mensaje("producto.error01"));
            return "redirect:/";
        }
        model.addAttribute("producto", productoOptional.get());
        model.addAttribute("oferta", ofertaService.getMapaOfertasVigentes().get(idProducto));
        return "tienda/producto";
    }

    private String mensaje(String llave) {
        return messageSource.getMessage(llave, null, LocaleContextHolder.getLocale());
    }
}
