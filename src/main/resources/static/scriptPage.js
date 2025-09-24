let isAppInitialized = false;
let isFormProcessing = false;

function initializeApplication() {
    if (isAppInitialized) return;
    isAppInitialized = true;

    initAdminTabs();
    initModals();
    initFormHandlers();
    loadUsers();
    const closeButtons = document.querySelectorAll('.btn-secondary');
    closeButtons.forEach(button => {
        button.addEventListener('click', function () {
            const modal = this.closest('.modal');
            if (modal) {
                const bsModal = bootstrap.Modal.getInstance(modal);
                if (bsModal) {
                    bsModal.hide();
                }
            }
        });
    });
}

// модальные окна
function initModals() {
    //  окно редактирования
    const editModal = document.getElementById('editUserModal');
    if (editModal) {
        editModal.addEventListener('show.bs.modal', function(event) {
            const button = event.relatedTarget;
            if (!button) return;

            const userId = button.getAttribute('data-user-id');
            const userName = button.getAttribute('data-user-name');
            const userSurname = button.getAttribute('data-user-surname');
            const userAge = button.getAttribute('data-user-age');
            const userEmail = button.getAttribute('data-user-email');
            const userRoles = button.getAttribute('data-user-roles');

            document.getElementById('userId').value = userId;
            document.getElementById('firstName').value = userName;
            document.getElementById('lastName').value = userSurname;
            document.getElementById('ageInput').value = userAge;
            document.getElementById('emailInput').value = userEmail;

            document.querySelectorAll('.role-checkbox').forEach(checkbox => {
                checkbox.checked = false;
            });

            if (userRoles) {
                const roles = userRoles.split(',');
                roles.forEach(role => {
                    const trimmedRole = role.trim();
                    if (trimmedRole === 'ROLE_ADMIN') {
                        document.getElementById('roleAdminEdit').checked = true;
                    } else if (trimmedRole === 'ROLE_USER') {
                        document.getElementById('roleUserEdit').checked = true;
                    }
                });
            }
        });
    }

    // окно удаления
    const deleteModal = document.getElementById('deleteModal');
    if (deleteModal) {
        deleteModal.addEventListener('show.bs.modal', function(event) {
            const button = event.relatedTarget;
            if (!button) return;

            const userId = button.getAttribute('data-user-id');
            const userName = button.getAttribute('data-user-name');
            const userSurname = button.getAttribute('data-user-surname');
            const userAge = button.getAttribute('data-user-age');
            const userEmail = button.getAttribute('data-user-email');
            const userRoles = button.getAttribute('data-user-roles');

            document.getElementById('modalUserId').textContent = userId;
            document.getElementById('modalFirstName').textContent = userName;
            document.getElementById('modalLastName').textContent = userSurname;
            document.getElementById('modalAge').textContent = userAge;
            document.getElementById('modalEmail').textContent = userEmail;
            document.getElementById('modalRoles').textContent = userRoles;
        });
    }
}

// создание форм модальных окон
function initFormHandlers() {
    // форма редактирования
    const editForm = document.getElementById('editUserForm');
    if (editForm && !editForm.dataset.handlerSet) {

        editForm.dataset.handlerSet = 'true';
        editForm.addEventListener('submit', async function(e) {
            e.preventDefault();
            if (isFormProcessing) return;
            await updateUser(this);
        });
    }

    // форма удаления
    const deleteForm = document.getElementById('deleteForm');
    if (deleteForm && !deleteForm.dataset.handlerSet) {
        deleteForm.dataset.handlerSet = 'true';

        deleteForm.addEventListener('submit', async function(e) {
            e.preventDefault();
            const userId = document.getElementById('modalUserId').textContent;
            await deleteUser(userId);
        });
    }

    // форма создания
    const createForm = document.getElementById('createUserForm');
    if (createForm && !createForm.dataset.handlerSet) {
        createForm.dataset.handlerSet = 'true';

        createForm.addEventListener('submit', async function(e) {
            e.preventDefault();
            if (!this.checkValidity()) {
                e.stopPropagation();
                this.classList.add('was-validated');
                return;
            }
            await createUser(this);
        });
    }
}

// обновления пользователя
async function updateUser(form) {
    if (isFormProcessing) {
        console.log('Форма уже обрабатывается');
        return;
    }

    try {
        isFormProcessing = true;
        const userId = form.querySelector('#userId').value;
        const formData = new FormData(form);

        const userData = {
            id: userId,
            name: formData.get('name'),
            surname: formData.get('surname'),
            password: formData.get('password') || null,
            age: parseInt(formData.get('age')),
            email: formData.get('email'),
            roles: Array.from(formData.getAll('roles')).map(roleId => ({ name: roleId }))
        };

        const response = await fetch(`/api/users`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'X-CSRF-TOKEN': document.querySelector('[name="_csrf"]')?.value || ''
            },
            body: JSON.stringify(userData)
        });

        if (response.ok) {
            const modalElement = document.getElementById('editUserModal');
            if (modalElement) {
                const modal = bootstrap.Modal.getInstance(modalElement);
                if (modal) {
                    modal.hide();
                }
            }

            await loadUsers();

        } else {
            const errorText = await response.text();
            throw new Error(errorText || 'Ошибка обновления пользователя');
        }
    } catch (error) {
        console.error('Ошибка:', error);
        alert('Ошибка при обновлении пользователя: ' + error.message);
    } finally {
        isFormProcessing = false;
    }
}

// загрузка пользователей
async function loadUsers() {
    try {
        const response = await fetch('/api/users?t=' + Date.now());
        if (!response.ok) {
            throw new Error('Ошибка загрузки пользователей');
        }

        const users = await response.json();
        renderUsersTable(users);
    } catch (error) {
        console.error('Ошибка:', error);
    }
}

// загрузка вкладок
async function initAdminTabs() {
    const adminTabs = document.querySelectorAll('.tabs .tab');
    const adminTabContents = document.querySelectorAll('#admin-page .tab-content');

    adminTabs.forEach(tab => {
        tab.addEventListener('click', function() {
            adminTabs.forEach(t => t.classList.remove('active'));
            this.classList.add('active');

            adminTabContents.forEach(content => content.classList.remove('active'));

            const tabId = this.getAttribute('data-tab');
            const tabElement = document.getElementById(tabId);
            if (tabElement) {
                tabElement.classList.add('active');
            }

            if (tabId === 'users-table') {
                loadUsers();
            }
        });
    });
}
// загрузка таблицы пользователей
async function renderUsersTable(users) {
    const table = document.getElementById('tableUsers');
    if (!table) return;

    const tbody = table.querySelector('tbody');
    if (tbody) {
        tbody.remove();
    }

    const newTbody = document.createElement('tbody');

    users.forEach(user => {
        const row = document.createElement('tr');

        row.innerHTML = `
            <td>${user.id}</td>
            <td>${user.name}</td>
            <td>${user.surname}</td>
            <td>${user.age}</td>
            <td>${user.email}</td>
            <td>
                ${user.roles ? user.roles.map(role =>
            `<span class="badge ${role.name === 'ROLE_ADMIN' ? 'badge-admin' : 'badge-user'}">
                        ${role.name === 'ROLE_ADMIN' ? 'ADMIN' : 'USER'}
                    </span>`
        ).join(' ') : ''}
            </td>
            <td>
                <button type="button" class="btn btn-sm btn-primary" data-bs-toggle="modal"
                        data-bs-target="#editUserModal"
                        data-user-id="${user.id}"
                        data-user-name="${user.name}"
                        data-user-surname="${user.surname}"
                        data-user-age="${user.age}"
                        data-user-email="${user.email}"
                        data-user-roles="${user.roles ? user.roles.map(r => r.name).join(',') : ''}">
                    Редактировать
                </button>
            </td>
            <td>
                <button type="button" class="btn btn-sm btn-danger" data-bs-toggle="modal"
                        data-bs-target="#deleteModal"
                        data-user-id="${user.id}"
                        data-user-name="${user.name}"
                        data-user-surname="${user.surname}"
                        data-user-age="${user.age}"
                        data-user-email="${user.email}"
                        data-user-roles="${user.roles ? user.roles.map(r => r.name).join(',') : ''}">
                    Удалить
                </button>
            </td>
        `;
        newTbody.appendChild(row);
    });
    table.appendChild(newTbody);
    initModals();
}
// создание пользователя
async function createUser(form) {
    const formData = new FormData(form);
    const userData = {
        name: formData.get('name'),
        surname: formData.get('surname'),
        age: parseInt(formData.get('age')),
        email: formData.get('email'),
        login: formData.get('login'),
        password: formData.get('password'),
        roles: Array.from(formData.getAll('roles')).map(roleId => ({ name: roleId}))
    };

    const response = await fetch('/api/users', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'X-CSRF-TOKEN': document.querySelector('[name="_csrf"]').value
        },
        body: JSON.stringify(userData)
    });

    if (response.ok) {
        form.reset();
        form.classList.remove('was-validated');
        document.querySelectorAll('.tabs .tab').forEach(tab => tab.classList.remove('active'));
        document.querySelector('.tabs .tab[data-tab="users-table"]').classList.add('active');
        document.querySelectorAll('#admin-page .tab-content').forEach(content => content.classList.remove('active'));
        document.getElementById('users-table').classList.add('active');
        await loadUsers();
    }
}
// удаление пользователя
async function deleteUser(userId) {
    const response = await fetch(`/api/users/${userId}`, {
        method: 'DELETE',
        headers: {
            'X-CSRF-TOKEN': document.querySelector('[name="_csrf"]').value
        }
    });

    if (response.ok) {
        const modal = bootstrap.Modal.getInstance(document.getElementById('deleteModal')).hide();
        loadUsers();
    }
}

// загрузка DOM
document.addEventListener('DOMContentLoaded', function() {
    const leftPanel = document.querySelectorAll('.sidebar .list-group-item');
    const mainTabs = document.querySelectorAll('.col-md-10 > .tab-content');

    leftPanel.forEach(item => {
        item.addEventListener('click', function(e) {
            e.preventDefault();
            leftPanel.forEach(i => i.classList.remove('active'));
            this.classList.add('active');
            mainTabs.forEach(tab => tab.classList.remove('active'));
            const tabId = this.getAttribute('data-tab');
            const tabElement = document.getElementById(tabId);
            if (tabElement) {
                tabElement.classList.add('active');
            }
        });
    });

    initializeApplication();
});
