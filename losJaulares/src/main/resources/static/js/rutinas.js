// funcion para hacer un preview de una imagen
function mostrarImagen(input, previewId = 'blah') {
    if (input.files && input.files[0]) {
        const imagen = input.files[0];
        const maximo = 1024 * 1024; //Se limita el tamaño a 1 MB las imágenes.
        if (imagen.size <= maximo) {
            const lector = new FileReader();
            lector.onload = function (e) {
                const preview = document.getElementById(previewId);
                preview.src = e.target.result;
                preview.classList.remove('d-none');
            };
            lector.readAsDataURL(imagen);
        } else {
            alert("La imagen seleccionada es muy grande... no debe superar 1 MB!");
            input.value = '';
        }
    }
}

// Muestra un mensaje temporal (toast) generado desde JavaScript
function mostrarAviso(texto) {
    let contenedor = document.querySelector('.lj-toasts');
    if (!contenedor) {
        contenedor = document.createElement('div');
        contenedor.className = 'toast-container position-fixed top-0 end-0 p-3 lj-toasts';
        document.body.appendChild(contenedor);
    }
    const toast = document.createElement('div');
    toast.className = 'toast show lj-toast lj-toast-info';
    toast.setAttribute('role', 'status');
    toast.innerHTML = '<div class="toast-header"><i class="fa-solid fa-circle-info me-2"></i>'
            + '<strong class="me-auto">Los Jaulares</strong>'
            + '<button type="button" class="btn-close" data-bs-dismiss="toast" aria-label="Cerrar"></button></div>'
            + '<div class="toast-body"></div>';
    toast.querySelector('.toast-body').textContent = texto;
    contenedor.appendChild(toast);
    setTimeout(() => toast.classList.remove('show'), 4000);
}

//Para insertar información en el modal de confirmación según el registro...
document.addEventListener('DOMContentLoaded', function () {
    const confirmModal = document.getElementById('confirmModal');
    if (!confirmModal) {
        return;
    }
    confirmModal.addEventListener('show.bs.modal', function (event) {
        const button = event.relatedTarget;
        document.getElementById('modalId').value = button.getAttribute('data-bs-id');
        document.getElementById('modalDescripcion').textContent = button.getAttribute('data-bs-descripcion');
    });
});

//Para quitar los toast después de unos segundos
document.addEventListener('DOMContentLoaded', function () {
    setTimeout(() => {
        document.querySelectorAll('.toast').forEach(toast => toast.classList.remove('show'));
    }, 5000);
});

//Abre automáticamente las ventanas modales marcadas con data-mostrar="true"
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('.modal[data-mostrar="true"]').forEach(function (modal) {
        bootstrap.Modal.getOrCreateInstance(modal).show();
    });
});

//Botones "ver contraseña" (ícono de ojo)
document.addEventListener('click', function (event) {
    const boton = event.target.closest('[data-ver-clave]');
    if (!boton) {
        return;
    }
    const campo = document.getElementById(boton.getAttribute('data-ver-clave'));
    const icono = boton.querySelector('i');
    if (campo.type === 'password') {
        campo.type = 'text';
        icono.classList.replace('fa-eye', 'fa-eye-slash');
    } else {
        campo.type = 'password';
        icono.classList.replace('fa-eye-slash', 'fa-eye');
    }
});

//Botones - y + de un campo de cantidad (Vista del producto)
document.addEventListener('click', function (event) {
    const boton = event.target.closest('[data-cantidad]');
    if (!boton) {
        return;
    }
    const campo = boton.parentElement.querySelector('input[type="number"]');
    const minimo = parseInt(campo.min || '1', 10);
    const maximo = parseInt(campo.max || '9999', 10);
    let valor = (parseInt(campo.value, 10) || minimo) + parseInt(boton.getAttribute('data-cantidad'), 10);
    campo.value = Math.min(Math.max(valor, minimo), maximo);
});

//Campos de archivo que envían su formulario al seleccionar (Cambiar imagen)
document.addEventListener('change', function (event) {
    const campo = event.target;
    if (campo.matches('input[type="file"][data-autoenviar="true"]') && campo.files.length > 0) {
        campo.form.submit();
    }
});

//Botones de redes sociales del inicio de sesión (todavía no implementados)
document.addEventListener('click', function (event) {
    const boton = event.target.closest('.lj-btn-social[data-mensaje]');
    if (boton) {
        mostrarAviso(boton.getAttribute('data-mensaje'));
    }
});
