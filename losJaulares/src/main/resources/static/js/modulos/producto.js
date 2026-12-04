// Carga los datos del producto en el modal Agregar o Editar
document.addEventListener('DOMContentLoaded', function () {
    const modal = document.getElementById('productoModal');
    if (!modal) {
        return;
    }
    const form = document.getElementById('productoForm');
    const header = document.getElementById('productoModalHeader');
    const titulo = document.getElementById('productoModalTitulo');
    const campos = {
        id: document.getElementById('productoId'),
        categoria: document.getElementById('productoCategoria'),
        codigo: document.getElementById('productoCodigo'),
        descripcion: document.getElementById('productoDescripcion'),
        subcategoria: document.getElementById('productoSubcategoria'),
        detalle: document.getElementById('productoDetalle'),
        caracteristicas: document.getElementById('productoCaracteristicas'),
        precio: document.getElementById('productoPrecio'),
        existencias: document.getElementById('productoExistencias')
    };
    const destacado = document.getElementById('productoDestacado');
    const activo = document.getElementById('productoActivo');
    const rutaImagen = document.getElementById('productoRutaImagen');
    const imagenFile = document.getElementById('productoImagenFile');
    const preview = document.getElementById('productoPreview');

    function limpiarPreview() {
        preview.removeAttribute('src');
        preview.classList.add('d-none');
    }

    imagenFile.addEventListener('change', function () {
        mostrarImagen(this, 'productoPreview');
    });

    modal.addEventListener('show.bs.modal', function (event) {
        const button = event.relatedTarget;
        if (!button) {
            return;
        }
        const modo = button.getAttribute('data-modo');
        // Limpia información de una apertura anterior
        form.reset();
        Object.values(campos).forEach(c => c.value = '');
        rutaImagen.value = '';
        imagenFile.value = '';
        limpiarPreview();
        titulo.textContent = button.getAttribute('data-titulo') || '';
        header.classList.remove('bg-agregar', 'bg-editar');
        if (modo === 'editar') {
            Object.keys(campos).forEach(function (nombre) {
                campos[nombre].value = button.getAttribute('data-' + nombre) || '';
            });
            destacado.checked = button.getAttribute('data-destacado') === 'true';
            activo.checked = button.getAttribute('data-activo') === 'true';
            rutaImagen.value = button.getAttribute('data-imagen') || '';
            if (rutaImagen.value) {
                preview.src = rutaImagen.value;
                preview.classList.remove('d-none');
            }
            header.classList.add('bg-editar');
        } else {
            // Producto nuevo inicia activo y con la primera categoría seleccionada
            activo.checked = true;
            destacado.checked = false;
            if (campos.categoria.options.length > 0) {
                campos.categoria.selectedIndex = 0;
            }
            header.classList.add('bg-agregar');
        }
    });
});
