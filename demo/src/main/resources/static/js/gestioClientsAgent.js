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

document.addEventListener('DOMContentLoaded', function() {
    // 1. Delegació d'esdeveniments (més segur si la llista canvia)
    const listContainer = document.querySelector('.agent-list-container');
    
    if (listContainer) {
        listContainer.addEventListener('click', function(e) {
            const btn = e.target.closest('button');
            if (!btn) return;

            // LÒGICA EDITAR
            if (btn.classList.contains('btn-edit')) {
                // Jo omplo els camps bàsics
                document.getElementById('editDniInput').value = btn.getAttribute('data-dni') || '';
                document.getElementById('editNomInput').value = btn.getAttribute('data-nom') || '';
                document.getElementById('editEmailInput').value = btn.getAttribute('data-email') || '';
                
                // Jo omplo els camps específics de client (si existeixen al teu modal de Clients)
                const tel = document.getElementById('editTelefonInput');
                if(tel) tel.value = btn.getAttribute('data-telefon') || '';
                
                const adr = document.getElementById('editAdrecaInput');
                if(adr) adr.value = btn.getAttribute('data-adreca') || '';

                document.getElementById('editAgentModal').style.display = 'block';
            }
        });
    }

    // 2. Tancar modals (per a tots els modals de la pàgina)
    document.querySelectorAll('.modal .close, .modal .btn-cancel').forEach(btn => {
        btn.addEventListener('click', () => {
            const modal = btn.closest('.modal');
            if (modal) modal.style.display = 'none';
        });
    });
});