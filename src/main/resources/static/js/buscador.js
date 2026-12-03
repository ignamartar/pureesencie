// Convierte en buscador cualquier <select class="buscador"> (elegir uno)
// o <select class="buscador-multiple" multiple> (elegir varios, como chips).

document.querySelectorAll('select.buscador').forEach(select => {
    new TomSelect(select, {
        maxOptions: null,
        placeholder: select.dataset.placeholder || 'Buscá…'
    });
});

document.querySelectorAll('select.buscador-multiple').forEach(select => {
    new TomSelect(select, {
        plugins: ['remove_button'],
        maxOptions: null,
        hidePlaceholder: true,
        placeholder: select.dataset.placeholder || 'Buscá…'
    });
});