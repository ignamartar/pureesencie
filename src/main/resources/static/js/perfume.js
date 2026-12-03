const botones = document.querySelectorAll('.opcion');
const precio = document.getElementById('precio');
const tipo = document.getElementById('tipo');

function seleccionar(boton) {
    botones.forEach(b => b.classList.remove('activa'));
    boton.classList.add('activa');

    precio.textContent = '$ ' + boton.dataset.precio;
    tipo.textContent = boton.dataset.tipo;
}

botones.forEach(boton => {
    boton.addEventListener('click', () => seleccionar(boton));
});

if (botones.length > 0) {
    seleccionar(botones[botones.length - 1]);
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