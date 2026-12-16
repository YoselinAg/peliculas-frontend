document.addEventListener("click", (evento) => {
    const apertura = evento.target.closest("button[data-dialogo]");
    if (apertura) {
        document.getElementById(apertura.dataset.dialogo)?.showModal();
        return;
    }

    const cancelar = evento.target.closest("button[data-cerrar-dialogo]");
    cancelar?.closest("dialog")?.close();
});
