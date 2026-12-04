const bancoElegido = document.getElementById('banco-elegido');
const botonIrAlBanco = document.getElementById('ir-al-banco');

if (bancoElegido && botonIrAlBanco) {
    bancoElegido.addEventListener('change', () => {
        botonIrAlBanco.disabled = bancoElegido.value === '';
    });

    botonIrAlBanco.addEventListener('click', () => {
        if (bancoElegido.value) {
            window.open(bancoElegido.value, '_blank', 'noopener');
        }
    });
}