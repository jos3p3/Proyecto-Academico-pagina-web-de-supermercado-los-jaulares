// Mis pedidos: pasa el número de orden al modal "Cancelar orden"
document.addEventListener('DOMContentLoaded', function () {
    const modal = document.getElementById('cancelarModal');
    if (!modal) {
        return;
    }
    modal.addEventListener('show.bs.modal', function (event) {
        document.getElementById('cancelarId').value = event.relatedTarget.getAttribute('data-id');
    });
});
