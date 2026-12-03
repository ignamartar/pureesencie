const botones = document.querySelectorAll('.opcion');
const precio = document.getElementById('precio');
const tipo = document.getElementById('tipo');
const presentacionElegida = document.getElementById('presentacion-elegida');

function seleccionar(boton) {
    botones.forEach(b => b.classList.remove('activa'));
    boton.classList.add('activa');

    precio.textContent = '$ ' + boton.dataset.precio;
    tipo.textContent = boton.dataset.tipo;

    if (presentacionElegida) {
        presentacionElegida.value = boton.dataset.id;
    }
}

botones.forEach(boton => {
    boton.addEventListener('click', () => seleccionar(boton));
});

// Al volver de "Agregar al carrito", la URL trae ?p=ID: dejamos elegida esa presentación
const pedida = new URLSearchParams(window.location.search).get('p');
const inicial = Array.from(botones).find(b => b.dataset.id === pedida) || botones[botones.length - 1];

if (inicial) {
    seleccionar(inicial);
}

const imagenPrincipal = document.getElementById('imagen-principal');
const miniaturas = document.querySelectorAll('.miniatura');

miniaturas.forEach(mini => {
    mini.addEventListener('click', () => {
        imagenPrincipal.src = mini.src;
        miniaturas.forEach(m => m.classList.remove('activa'));
        mini.classList.add('activa');
    });
});