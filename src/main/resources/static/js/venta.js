// ===== Total =====
function formatear(numero) {
    return '$ ' + numero.toLocaleString('es-UY', { maximumFractionDigits: 2 });
}

function calcularTotal() {
    let subtotal = 0;
    document.querySelectorAll('.item-fila').forEach(fila => {
        const cantidad = parseFloat(fila.querySelector('.item-cantidad').value) || 0;
        const precio = parseFloat(fila.querySelector('.item-precio').value) || 0;
        subtotal += cantidad * precio;
    });
    const comision = parseFloat(document.getElementById('comision').value) || 0;
    document.getElementById('total').textContent = formatear(subtotal - comision);
}

document.addEventListener('input', evento => {
    if (evento.target.matches('.item-cantidad, .item-precio, #comision')) {
        calcularTotal();
    }
});

// ===== Buscador de productos (Tom Select) =====
function completarPrecio(select) {
    const opcion = select.selectedOptions[0];
    const fila = select.closest('.item-fila');
    fila.querySelector('.item-precio').value = opcion ? (opcion.dataset.precio || '') : '';
}

function iniciarBuscador(select) {
    new TomSelect(select, {
        dropdownParent: 'body',
        maxOptions: null,
        placeholder: 'Buscá por perfume o marca…',
        onChange: () => {
            completarPrecio(select);
            calcularTotal();
        }
    });
}

// Plantilla de fila limpia: se toma ANTES de iniciar Tom Select
const plantillaFila = document.querySelector('.item-fila').cloneNode(true);
plantillaFila.querySelectorAll('option[selected]').forEach(opcion => opcion.removeAttribute('selected'));
plantillaFila.querySelector('.item-cantidad').setAttribute('value', '1');
plantillaFila.querySelector('.item-precio').setAttribute('value', '');

document.querySelectorAll('.item-presentacion').forEach(iniciarBuscador);

// ===== Agregar y quitar filas =====
function reindexar() {
    document.querySelectorAll('.item-fila').forEach((fila, i) => {
        fila.querySelectorAll('[name]').forEach(campo => {
            campo.name = campo.name.replace(/items\[\d+\]/, `items[${i}]`);
            if (campo.id) {
                campo.id = campo.id.replace(/items\d+/, `items${i}`);
            }
        });
    });
}

document.getElementById('agregar-item').addEventListener('click', () => {
    const cuerpo = document.querySelector('.item-fila').parentElement;
    const nueva = plantillaFila.cloneNode(true);
    cuerpo.appendChild(nueva);
    reindexar();

    const select = nueva.querySelector('.item-presentacion');
    iniciarBuscador(select);
    select.tomselect.focus();
    calcularTotal();
});

document.addEventListener('click', evento => {
    const boton = evento.target.closest('.quitar-item');
    if (!boton) {
        return;
    }
    const filas = document.querySelectorAll('.item-fila');
    const fila = boton.closest('.item-fila');
    const select = fila.querySelector('.item-presentacion');

    if (filas.length > 1) {
        select.tomselect.destroy();
        fila.remove();
        reindexar();
    } else {
        select.tomselect.clear();
        fila.querySelector('.item-cantidad').value = 1;
        fila.querySelector('.item-precio').value = '';
    }
    calcularTotal();
});

calcularTotal();