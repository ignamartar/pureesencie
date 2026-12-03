// ===== Menú en celular =====
const toggleMenu = document.querySelector('.admin-menu-toggle');
const navAdmin = document.getElementById('admin-nav');

if (toggleMenu && navAdmin) {
    toggleMenu.addEventListener('click', () => {
        const abierto = navAdmin.classList.toggle('abierto');
        toggleMenu.setAttribute('aria-expanded', abierto);
        toggleMenu.textContent = abierto ? '✕' : '☰';
    });
}

// ===== Mensajes flotantes =====
document.querySelectorAll('.toast').forEach(toast => {
    const cerrar = () => {
        toast.classList.add('saliendo');
        setTimeout(() => toast.remove(), 300);
    };

    toast.querySelector('.toast-cerrar').addEventListener('click', cerrar);

    if (toast.classList.contains('toast-exito')) {
        setTimeout(cerrar, 4000);
    }
});