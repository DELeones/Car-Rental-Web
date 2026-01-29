document.addEventListener('DOMContentLoaded', function() {

    //--------------------------------- FORMULARI AFEGIR AGENT ---------------------------------
    const toggleAddBtn = document.getElementById('toggleAddAgent');
    const newAgentCard = document.getElementById('newAgentCard');
    const openFlag = document.getElementById('formulariObertFlag');

    //----------- MOSTRAR FORMULARI SI VE DEL SERVIDOR AMB FLAG O BOTO -----------
    if (openFlag && openFlag.dataset.open === 'true') {
        newAgentCard.style.display = 'block';
        toggleAddBtn.textContent = 'Ocultar Formulari';
    }

    //----------- TOGGLE FORMULARI AMB BOTO -----------
    if(toggleAddBtn) {
        toggleAddBtn.addEventListener('click', function() {
            if (newAgentCard.style.display !== 'block') {
                newAgentCard.style.display = 'block';
                this.textContent = 'Ocultar Formulari';
            } else {
                newAgentCard.style.display = 'none';
                this.textContent = 'Afegir Agent';
            }
        });
    }

    //--------------------------------- MODALS EDITAR I ELIMINAR AGENT ---------------------------------
    document.querySelector('.agent-list-container').addEventListener('click', function(e) {
        const btn = e.target.closest('button');
        if(!btn) return;

        //----------- MODAL ELIMINAR -----------
        if (btn.classList.contains('btn-delete')) {
            const dni = btn.getAttribute('data-dni');
            const nom = btn.getAttribute('data-nom');
            const email = btn.getAttribute('data-email');
            document.getElementById('modalAgentInfo').textContent = `Estàs segur de voler eliminar l'agent ${nom} amb DNI ${dni} i email ${email}?`;
            document.getElementById('modalDniInput').value = dni;
            document.getElementById('deleteAgentModal').style.display = 'block';
        }

        //----------- MODAL EDITAR -----------
        if (btn.classList.contains('btn-edit')) {
            const rol = btn.getAttribute('data-rol');

            //----------- OMPLIR CAMPS DEL MODAL AMB DADES DE L'AGENT -----------
            document.getElementById('editDniInput').value = btn.getAttribute('data-dni');
            document.getElementById('editNomInput').value = btn.getAttribute('data-nom');
            document.getElementById('editEmailInput').value = btn.getAttribute('data-email');
            document.getElementById('editPasswordInput').value = ""; 

            //----------- OMPLIR SELECT O INPUT READONLY SEGONS ROL -----------
            const selectRol = document.getElementById('editRolInputModal');
            if (selectRol) selectRol.value = rol;

            //----------- PER A USUARIS NO ADMIN, FER EL CAMP DE ROL READONLY -----------
            const inputRol = document.getElementById('editRolInputReadOnly');
            if (inputRol) inputRol.value = rol;
            
            document.getElementById('editAgentModal').style.display = 'block';
        }

        //----------- MODAL VEURE DETALLS -----------
        if (btn.classList.contains('btn-view-details')) {
            const content = document.getElementById('agentDetailsContent');

            //----------- OMPLIR CONTINGUT DEL MODAL AMB DADES DE L'AGENT -----------
            content.innerHTML = `
                <p><strong>DNI:</strong> ${btn.getAttribute('data-dni')}</p>
                <p><strong>Nom:</strong> ${btn.getAttribute('data-nom')}</p>
                <p><strong>Email:</strong> ${btn.getAttribute('data-email')}</p>
                <p><strong>Rol:</strong> ${btn.getAttribute('data-rol')}</p>
                <p><strong>Localització:</strong> ${btn.getAttribute('data-loc')}</p>
            `;
            document.getElementById('viewAgentModal').style.display = 'block';A
        }
    });

    //--------------------------------- CERRAR MODALES ---------------------------------
    document.querySelectorAll('.modal .close, .modal .btn-cancel').forEach(btn => {
        btn.addEventListener('click', () => {
            btn.closest('.modal').style.display = 'none';
        });
    });

    //--------------------------------- CERRAR MODALES AL HACER CLICK FUERA ---------------------------------
    window.addEventListener('click', (e) => {
        if (e.target.classList.contains('modal')) e.target.style.display = 'none';
    });

});