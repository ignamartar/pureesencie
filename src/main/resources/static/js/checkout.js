const radiosEntrega = document.querySelectorAll('input[name="entrega"]');
const radiosPago = document.querySelectorAll('input[name="medioPago"]');
const bloqueEnvio = document.getElementById('bloque-envio');
const bloqueRetiro = document.getElementById('bloque-retiro');
const resumen = document.querySelector('.checkout-resumen');
const textoEnvio = document.getElementById('resumen-envio');
const textoTotal = document.getElementById('resumen-total');

const subtotal = parseFloat(resumen.dataset.subtotal);
const costoEnvio = parseFloat(resumen.dataset.envio);
const formatear = numero => '$ ' + numero.toLocaleString('es-UY', { maximumFractionDigits: 0 });

function eligioEnvio() {
    const elegido = document.querySelector('input[name="entrega"]:checked');
    return elegido !== null && elegido.value === 'ENVIO';
}

function actualizar() {
    const esEnvio = eligioEnvio();

    bloqueEnvio.hidden = !esEnvio;
    if (bloqueRetiro) {
        bloqueRetiro.hidden = esEnvio;
    }

    // El efectivo es solo para retiro
    radiosPago.forEach(radio => {
        if (radio.value !== 'EFECTIVO') {
            return;
        }
        radio.disabled = esEnvio;
        if (esEnvio && radio.checked) {
            const transferencia = document.querySelector('input[name="medioPago"][value="TRANSFERENCIA"]');
            if (transferencia) {
                transferencia.checked = true;
            }
        }
    });

    const envio = esEnvio ? costoEnvio : 0;
    if (!esEnvio) {
        textoEnvio.textContent = 'Sin costo (retiro)';
    } else {
        textoEnvio.textContent = envio === 0 ? 'Gratis' : formatear(envio);
    }
    textoTotal.textContent = formatear(subtotal + envio);
}

radiosEntrega.forEach(radio => radio.addEventListener('change', actualizar));
actualizar();