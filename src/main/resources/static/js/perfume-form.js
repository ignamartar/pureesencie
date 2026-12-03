// Al elegir la marca, completa el tipo de perfume con el tipo de la marca.
// Al editar un perfume, solo lo completa si el tipo está vacío, para no pisar una excepción.

const selectMarca = document.getElementById('marca');
const selectTipo = document.getElementById('tipo');

if (selectMarca && selectTipo) {
    const esNuevo = !window.location.pathname.endsWith('/editar');

    selectMarca.addEventListener('change', () => {
        const opcion = selectMarca.selectedOptions[0];
        const tipoDeLaMarca = opcion ? opcion.dataset.tipo : null;

        if (tipoDeLaMarca && (esNuevo || selectTipo.value === '')) {
            selectTipo.value = tipoDeLaMarca;
        }
    });
}