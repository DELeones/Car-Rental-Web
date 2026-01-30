// =========   MOSTRAR / OCULTAR FORMULARI NOU CLIENT   =========
// Controla la visualització del formulari per afegir un nou client
document.getElementById('toggleAddClient').addEventListener('click', function() {
    const card = document.getElementById('newClientCard');

    if (card.style.display !== 'block') {
        card.style.display = 'block';
        this.textContent = 'Ocultar Formulari';
    } else {
        card.style.display = 'none';
        this.textContent = 'Afegir Client';
    }
});


// =========   MODAL: ELIMINAR CLIENT   =========
// Gestió del modal de confirmació per eliminar un client

// Selecció dels elements necessaris
const deleteButtons = document.querySelectorAll('.btn-delete');
const modal = document.getElementById('deleteAgentModal');
const modalClose = modal.querySelector('.close');
const modalCancel = modal.querySelector('.btn-cancel');
const modalAgentInfo = document.getElementById('modalAgentInfo');
const modalDniInput = document.getElementById('modalDniInput');

// Obrir el modal amb la informació de l'agent seleccionat
deleteButtons.forEach(button => {
    button.addEventListener('click', function() {
        const dni = this.getAttribute('data-dni');
        const nom = this.getAttribute('data-nom');
        const email = this.getAttribute('data-email');

        // Omplir el modal amb la informació de l'agent
        modalAgentInfo.textContent = `Estàs segur de voler eliminar el client ${nom} amb DNI ${dni} i email ${email}?`;

        // Assignar el DNI al camp hidden del formulari
        modalDniInput.value = dni;

        // Mostrar el modal
        modal.style.display = 'block';
    });
});


// =========   TANCAR MODAL   =========
// Tancar el modal amb la X
modalClose.addEventListener('click', () => {
    modal.style.display = 'none';
});

// Tancar el modal amb el botó Cancel·lar
modalCancel.addEventListener('click', () => {
    modal.style.display = 'none';
});

// Tancar el modal si es fa clic fora del contingut
window.addEventListener('click', (event) => {
    if (event.target === modal) {
        modal.style.display = 'none';
    }
});


document.addEventListener("DOMContentLoaded", function() {
    // 1. Identificació de les dues modals independents
    const detailsModal = document.getElementById('viewAgentModal'); 
    const editModal = document.getElementById('editAgentModal');

    // 2. Lògica per a la Modal de VEURE DETALLS
    document.querySelectorAll('.btn-detalls').forEach(button => {
        button.addEventListener('click', function(e) {
            e.preventDefault();
            
            // CORRECCIÓ: IDs idèntics al HTML (detalls...) i ús de .value per a inputs
            document.getElementById('detallsDni').value = this.dataset.dni || '';
            document.getElementById('detallsNom').value = this.dataset.nom || '';
            document.getElementById('detallsEmail').value = this.dataset.email || '';
            document.getElementById('detallsTelefon').value = this.dataset.telefon || '';
            document.getElementById('detallsAdreca').value = this.dataset.adreca || '';
            document.getElementById('detallsTargetaCredit').value = this.dataset.targetaCredit || '';
            document.getElementById('detallsTipusLlicencia').value = this.dataset.tipusLlicencia || '';
            document.getElementById('detallsCaducitatDNI').value = this.dataset.caducitatDni || '';
            document.getElementById('detallsCaducitatLlicencia').value = this.dataset.caducitatLlicencia || '';

            // Mostrem la modal específica de detalls
            if (detailsModal) {
                detailsModal.style.display = 'block';
            }
        });
    });

    // 3. Lògica per a la Modal d'EDITAR
    document.querySelectorAll('.btn-edit').forEach(button => {
        button.addEventListener('click', function(e) {
            e.preventDefault();

            document.getElementById('editDniInput').value = this.dataset.dni || '';
            document.getElementById('editNomInput').value = this.dataset.nom || '';
            document.getElementById('editEmailInput').value = this.dataset.email || '';
            document.getElementById('editTelefonInput').value = this.dataset.telefon || '';
            document.getElementById('editAdrecaInput').value = this.dataset.adreca || '';
            document.getElementById('editTargetaCredit').value = this.dataset.targetaCredit || '';
            document.getElementById('editCaducitatDNI').value = this.dataset.caducitatDni || '';
            document.getElementById('editCaducitatLlicencia').value = this.dataset.caducitatLlicencia || '';
            document.getElementById('tipusLlicenciaSelect').value = this.dataset.tipusLlicencia || '';

            if (editModal) {
                editModal.style.display = 'block';
            }
        });
    });

    // 4. Gestió de tancaments
    
    // CORRECCIÓ: Afegim selector per a la "X" i el botó "Tancar" de la modal de detalls
    const closeButtonsDetalls = detailsModal ? detailsModal.querySelectorAll('.close, .btn-cancel') : [];
    closeButtonsDetalls.forEach(btn => {
        btn.addEventListener('click', function() {
            detailsModal.style.display = 'none';
        });
    });

    // Tancar la d'editar
    const closeButtonsEdit = editModal ? editModal.querySelectorAll('.close, .btn-cancel') : [];
    closeButtonsEdit.forEach(btn => {
        btn.addEventListener('click', function() {
            editModal.style.display = 'none';
        });
    });

    // Tancar en fer clic fora
    window.onclick = function(event) {
        if (event.target == detailsModal) {
            detailsModal.style.display = "none";
        }
        if (event.target == editModal) {
            editModal.style.display = "none";
        }
    };
});