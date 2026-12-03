const toggle = document.querySelector('.menu-toggle');
const menu = document.getElementById('menu');

if (toggle && menu) {
    toggle.addEventListener('click', () => {
        const abierto = menu.classList.toggle('abierto');
        toggle.setAttribute('aria-expanded', abierto);
        toggle.textContent = abierto ? '✕' : '☰';
    });
}

document.querySelectorAll('.nav-titulo').forEach(titulo => {
    titulo.addEventListener('click', () => {
        titulo.parentElement.classList.toggle('abierto');
    });
});