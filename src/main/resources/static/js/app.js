document.addEventListener('DOMContentLoaded', () => {
    const modal = document.getElementById('modalConfirmacion');
    if (!modal) return;
    modal.addEventListener('show.bs.modal', (event) => {
        const boton = event.relatedTarget;
        const formulario = document.getElementById('formConfirmacion');
        const texto = document.getElementById('modalConfirmacionTexto');
        formulario.action = boton.getAttribute('data-action');
        texto.textContent = boton.getAttribute('data-message') || '¿Desea continuar con esta acción?';
    });
});
