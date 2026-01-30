document.addEventListener('DOMContentLoaded', function() {

    // ========= MOSTRAR / OCULTAR FORMULARI NOU AGENT =========
    const toggleAddBtn = document.getElementById('toggleAddAgent');
    const newAgentCard = document.getElementById('newAgentCard');

    // ========= OBRIR FORMULARI SI HI HA ERROR DEL SERVIDOR =========
    const openFlag = document.getElementById('formulariObertFlag');

    if (openFlag && openFlag.dataset.open === 'true') {
        newAgentCard.style.display = 'block';
        toggleAddBtn.textContent = 'Ocultar Formulari';
    }


    toggleAddBtn.addEventListener('click', function() {
        if (newAgentCard.style.display !== 'block') {
            newAgentCard.style.display = 'block';
            this.textContent = 'Ocultar Formulari';
        } else {
            newAgentCard.style.display = 'none';
            this.textContent = 'Afegir Agent';
        }
    });

    // ========= MODAL ELIMINAR AGENT =========
    const deleteModal = document.getElementById('deleteAgentModal');
    const deleteClose = deleteModal.querySelector('.close');
    const deleteCancel = deleteModal.querySelector('.btn-cancel');
    const deleteInfo = document.getElementById('modalAgentInfo');
    const deleteDniInput = document.getElementById('modalDniInput');

    document.querySelector('.agent-list-container').addEventListener('click', function(e) {
        if (e.target.classList.contains('btn-delete')) {
            const card = e.target.closest('.agent-card');
            const dni = card.querySelector('li:nth-child(1)').textContent.split(': ')[1];
            const nom = card.querySelector('h2.agent-name').textContent;
            const email = card.querySelector('li:nth-child(2)').textContent.split(': ')[1];

            deleteInfo.textContent = `Estàs segur de voler eliminar l'agent ${nom} amb DNI ${dni} i email ${email}?`;
            deleteDniInput.value = dni;
            deleteModal.style.display = 'block';
        }
    });

    deleteClose.addEventListener('click', () => deleteModal.style.display = 'none');
    deleteCancel.addEventListener('click', () => deleteModal.style.display = 'none');
    window.addEventListener('click', (e) => { if (e.target === deleteModal) deleteModal.style.display = 'none'; });

    // ========= MODAL EDITAR AGENT =========
    const editModal = document.getElementById('editAgentModal');
    const editClose = editModal.querySelector('.close');

    document.querySelector('.agent-list-container').addEventListener('click', function(e) {
        if (e.target.classList.contains('btn-edit')) {
            const card = e.target.closest('.agent-card');
            const dni = card.querySelector('li:nth-child(1)').textContent.split(': ')[1];
            const nom = card.querySelector('h2.agent-name').textContent;
            const email = card.querySelector('li:nth-child(2)').textContent.split(': ')[1];
            const rol = card.querySelector('li:nth-child(3)').textContent.split(': ')[1];

            document.getElementById('editDniInput').value = dni;
            document.getElementById('editNomInput').value = nom;
            document.getElementById('editEmailInput').value = email;
            document.getElementById('editRolInputModal').value = rol;

            editModal.style.display = 'block';
        }
    });

    editClose.addEventListener('click', () => editModal.style.display = 'none');
    window.addEventListener('click', (e) => { if (e.target === editModal) editModal.style.display = 'none'; });

    // ========= MODAL VEURE DETALLS AGENT =========
    const viewModal = document.getElementById('viewAgentModal');
    const viewClose = viewModal.querySelector('.close');
    const viewCancel = viewModal.querySelector('.btn-cancel');
    const detailsContent = document.getElementById('agentDetailsContent');

    document.querySelector('.agent-list-container').addEventListener('click', function(e) {
        if (e.target.classList.contains('btn-view-details')) {
            const card = e.target.closest('.agent-card');
            const dni = card.querySelector('li:nth-child(1)').textContent.split(': ')[1];
            const nom = card.querySelector('h2.agent-name').textContent;
            const email = card.querySelector('li:nth-child(2)').textContent.split(': ')[1];
            const rol = card.querySelector('li:nth-child(3)').textContent.split(': ')[1];
            const localitzacio = card.querySelector('li:nth-child(4)').textContent.split(': ')[1];

            detailsContent.innerHTML = `
                <p><strong>DNI:</strong> ${dni}</p>
                <p><strong>Nom:</strong> ${nom}</p>
                <p><strong>Email:</strong> ${email}</p>
                <p><strong>Rol:</strong> ${rol}</p>
                <p><strong>Localització:</strong> ${localitzacio}</p>
            `;

            viewModal.style.display = 'block';
        }
    });

    viewClose.addEventListener('click', () => viewModal.style.display = 'none');
    viewCancel.addEventListener('click', () => viewModal.style.display = 'none');
    window.addEventListener('click', (e) => { if (e.target === viewModal) viewModal.style.display = 'none'; });

});