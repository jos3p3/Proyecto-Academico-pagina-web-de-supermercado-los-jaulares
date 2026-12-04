// Carga los datos de la oferta en el modal Agregar o Editar
document.addEventListener('DOMContentLoaded', function () {
    const modal = document.getElementById('ofertaModal');
    if (!modal) {
        return;
    }
    const form = document.getElementById('ofertaForm');
    const header = document.getElementById('ofertaModalHeader');
    const titulo = document.getElementById('ofertaModalTitulo');
    const id = document.getElementById('ofertaId');
    const producto = document.getElementById('ofertaProducto');
    const tituloOferta = document.getElementById('ofertaTitulo');
    const descripcion = document.getElementById('ofertaDescripcion');
    const tipo = document.getElementById('ofertaTipo');
    const porcentaje = document.getElementById('ofertaPorcentaje');
    const bloquePorcentaje = document.getElementById('bloquePorcentaje');
    const fechaFin = document.getElementById('ofertaFechaFin');
    const activo = document.getElementById('ofertaActivo');

    // El porcentaje solo aplica para las ofertas de tipo DESCUENTO
    function actualizarTipo() {
        const esDescuento = tipo.value === 'DESCUENTO';
        bloquePorcentaje.classList.toggle('d-none', !esDescuento);
        porcentaje.required = esDescuento;
        if (!esDescuento) {
            porcentaje.value = '';
        }
    }
    tipo.addEventListener('change', actualizarTipo);

    modal.addEventListener('show.bs.modal', function (event) {
        const button = event.relatedTarget;
        if (!button) {
            return;
        }
        form.reset();
        id.value = '';
        titulo.textContent = button.getAttribute('data-titulo') || '';
        header.classList.remove('bg-agregar', 'bg-editar');
        if (button.getAttribute('data-modo') === 'editar') {
            id.value = button.getAttribute('data-id') || '';
            producto.value = button.getAttribute('data-producto') || '';
            tituloOferta.value = button.getAttribute('data-titulo-oferta') || '';
            descripcion.value = button.getAttribute('data-descripcion') || '';
            tipo.value = button.getAttribute('data-tipo') || 'DESCUENTO';
            porcentaje.value = button.getAttribute('data-porcentaje') || '';
            fechaFin.value = button.getAttribute('data-fecha-fin') || '';
            activo.checked = button.getAttribute('data-activo') === 'true';
            header.classList.add('bg-editar');
        } else {
            activo.checked = true;
            tipo.value = 'DESCUENTO';
            header.classList.add('bg-agregar');
        }
        actualizarTipo();
    });
});
