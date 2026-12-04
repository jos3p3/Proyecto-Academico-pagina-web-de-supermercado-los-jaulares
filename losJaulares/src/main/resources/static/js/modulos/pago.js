// Pantalla de pago: alterna Envío (domicilio / tienda) y método de pago (tarjeta / efectivo)
document.addEventListener('DOMContentLoaded', function () {
    const form = document.getElementById('formPago');
    if (!form) {
        return;
    }
    const bloqueDomicilio = document.getElementById('bloqueDomicilio');
    const bloqueTienda = document.getElementById('bloqueTienda');
    const bloqueTarjeta = document.getElementById('bloqueTarjeta');

    function actualizar() {
        const tienda = document.getElementById('entregaTienda').checked;
        bloqueDomicilio.classList.toggle('d-none', tienda);
        bloqueTienda.classList.toggle('d-none', !tienda);
        const efectivo = document.getElementById('pagoEfectivo').checked;
        bloqueTarjeta.classList.toggle('d-none', efectivo);
    }
    form.querySelectorAll('[data-alternar]').forEach(r => r.addEventListener('change', actualizar));
    actualizar();

    // Formato del número de tarjeta (grupos de 4) y de la fecha MM/YY
    const numero = document.getElementById('numeroTarjeta');
    numero.addEventListener('input', function () {
        const digitos = numero.value.replace(/\D/g, '').substring(0, 19);
        numero.value = digitos.replace(/(.{4})/g, '$1 ').trim();
    });
    const vencimiento = form.querySelector('input[name="vencimiento"]');
    vencimiento.addEventListener('input', function () {
        let v = vencimiento.value.replace(/\D/g, '').substring(0, 4);
        if (v.length > 2) {
            v = v.substring(0, 2) + '/' + v.substring(2);
        }
        vencimiento.value = v;
    });
});
