// Código de verificación: avanza automáticamente entre las 5 casillas
document.addEventListener('DOMContentLoaded', function () {
    const casillas = Array.from(document.querySelectorAll('.lj-codigo input'));
    if (casillas.length === 0) {
        return;
    }
    casillas[0].focus();
    casillas.forEach(function (casilla, i) {
        casilla.addEventListener('input', function () {
            casilla.value = casilla.value.replace(/\D/g, '').substring(0, 1);
            if (casilla.value && i < casillas.length - 1) {
                casillas[i + 1].focus();
            }
        });
        casilla.addEventListener('keydown', function (e) {
            if (e.key === 'Backspace' && !casilla.value && i > 0) {
                casillas[i - 1].focus();
            }
        });
        // Permite pegar el código completo en la primera casilla
        casilla.addEventListener('paste', function (e) {
            const texto = (e.clipboardData || window.clipboardData).getData('text').replace(/\D/g, '');
            if (texto.length > 1) {
                e.preventDefault();
                casillas.forEach((c, j) => c.value = texto[j] || '');
                casillas[Math.min(texto.length, casillas.length) - 1].focus();
            }
        });
    });
});
