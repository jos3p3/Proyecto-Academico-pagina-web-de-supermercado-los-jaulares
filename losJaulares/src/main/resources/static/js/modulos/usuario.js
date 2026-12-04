// Carga los datos del usuario en el modal Agregar o Editar
document.addEventListener('DOMContentLoaded', function () {
    const modal = document.getElementById('usuarioModal');
    if (!modal) {
        return;
    }
    const form = document.getElementById('usuarioForm');
    const header = document.getElementById('usuarioModalHeader');
    const titulo = document.getElementById('usuarioModalTitulo');
    const id = document.getElementById('usuarioId');
    const username = document.getElementById('usuarioUsername');
    const clave = document.getElementById('usuarioClave');
    const claveAyuda = document.getElementById('usuarioClaveAyuda');
    const primerNombre = document.getElementById('usuarioPrimerNombre');
    const segundoNombre = document.getElementById('usuarioSegundoNombre');
    const correo = document.getElementById('usuarioCorreo');
    const telefono = document.getElementById('usuarioTelefono');
    const activo = document.getElementById('usuarioActivo');
    const imagenFile = document.getElementById('usuarioImagenFile');
    const preview = document.getElementById('usuarioPreview');
    const roles = document.querySelectorAll('.usuario-rol');

    imagenFile.addEventListener('change', function () {
        mostrarImagen(this, 'usuarioPreview');
    });

    modal.addEventListener('show.bs.modal', function (event) {
        const button = event.relatedTarget;
        if (!button) {
            return;
        }
        form.reset();
        id.value = '';
        preview.removeAttribute('src');
        preview.classList.add('d-none');
        titulo.textContent = button.getAttribute('data-titulo') || '';
        header.classList.remove('bg-agregar', 'bg-editar');
        if (button.getAttribute('data-modo') === 'editar') {
            id.value = button.getAttribute('data-id') || '';
            username.value = button.getAttribute('data-username') || '';
            primerNombre.value = button.getAttribute('data-primer-nombre') || '';
            segundoNombre.value = button.getAttribute('data-segundo-nombre') || '';
            correo.value = button.getAttribute('data-correo') || '';
            telefono.value = button.getAttribute('data-telefono') || '';
            activo.checked = button.getAttribute('data-activo') === 'true';
            const asignados = (button.getAttribute('data-roles') || '').split(',').map(r => r.trim());
            roles.forEach(r => r.checked = asignados.includes(r.getAttribute('data-rol')));
            const imagen = button.getAttribute('data-imagen');
            if (imagen) {
                preview.src = imagen;
                preview.classList.remove('d-none');
            }
            // Al editar, la contraseña es opcional (vacía = se conserva la actual)
            clave.required = false;
            claveAyuda.classList.remove('d-none');
            header.classList.add('bg-editar');
        } else {
            activo.checked = true;
            roles.forEach(r => r.checked = r.getAttribute('data-rol') === 'USER');
            clave.required = true;
            claveAyuda.classList.add('d-none');
            header.classList.add('bg-agregar');
        }
    });
});
