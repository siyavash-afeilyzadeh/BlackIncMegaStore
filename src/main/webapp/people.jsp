<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title data-i18n="people.pageTitle">People Management | Black Inc Mega Store</title>
    <%@ include file="/WEB-INF/fragments/app-head.jspf" %>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/people.css">
</head>
<body class="app-shell">
<a class="skip-link" href="#main-content" data-i18n="common.skipToMain">Skip to main content</a>
<%@ include file="/WEB-INF/fragments/app-header.jspf" %>
<div class="app-layout">
    <%@ include file="/WEB-INF/fragments/app-sidebar.jspf" %>
    <main class="app-main" id="main-content">
        <div class="page-heading">
            <div>
                <p class="breadcrumbs" data-i18n="nav.people">People</p>
                <h2 data-i18n="people.title">People Management</h2>
            </div>
        </div>

        <section class="app-panel" id="users" aria-labelledby="users-heading">
            <div class="page-heading">
                <div>
                    <h2 id="users-heading" data-i18n="people.users">Users</h2>
                    <p class="people-help" data-i18n="people.userContractNote">Updates require a new password and replace the selected role assignments.</p>
                </div>
                <div class="people-actions">
                    <button class="app-button app-button--secondary" id="refresh-users" type="button" data-i18n="common.refresh">Refresh</button>
                    <button class="app-button" id="create-user" type="button" data-i18n="people.createUser">Create user</button>
                </div>
            </div>
            <p class="app-alert people-notice" id="user-notice" role="status" aria-live="polite"></p>
            <div class="app-table-wrap" id="users-table-wrap" aria-busy="false">
                <table class="app-table people-table" aria-labelledby="users-heading">
                    <thead><tr>
                        <th scope="col" data-i18n="people.id">ID</th>
                        <th scope="col" data-i18n="people.username">Username</th>
                        <th scope="col" data-i18n="people.accountStatus">Account status</th>
                        <th scope="col" data-i18n="people.roles">Roles</th>
                        <th scope="col" data-i18n="common.actions">Actions</th>
                    </tr></thead>
                    <tbody id="user-rows"><tr><td class="people-empty" colspan="5" data-i18n="common.loading">Loading...</td></tr></tbody>
                </table>
            </div>
            <div class="people-pager" aria-label="User pages" data-i18n-aria-label="people.pagination">
                <span id="user-page-summary" data-page-summary></span>
                <button class="app-button app-button--secondary" id="user-prev" type="button" data-i18n="common.previous">Previous</button>
                <button class="app-button app-button--secondary" id="user-next" type="button" data-i18n="common.next">Next</button>
            </div>
        </section>

        <section class="app-panel" id="profiles" aria-labelledby="profiles-heading">
            <h2 id="profiles-heading" data-i18n="people.profiles">Profiles</h2>
            <p class="people-help" data-i18n="people.profileNote">Profiles belong to one user and are created or updated through that user's profile resource.</p>
            <p class="app-alert people-notice" id="profile-notice" role="status" aria-live="polite"></p>
            <p id="profile-owner" data-i18n="people.selectProfileUser">Choose Profile from a user row to load their profile.</p>
            <form id="profile-form">
                <fieldset class="people-fieldset" id="profile-fields" disabled>
                    <label><span data-i18n="people.firstName">First name</span><input id="profile-first-name" maxlength="30" required></label>
                    <label><span data-i18n="people.lastName">Last name</span><input id="profile-last-name" maxlength="30" required></label>
                    <label><span data-i18n="people.phoneNumber">Phone number</span><input id="profile-phone" dir="ltr" maxlength="12"></label>
                    <label><span data-i18n="people.birthDate">Birth date</span><input id="profile-birth-date" type="date"></label>
                    <label class="people-field--wide"><span data-i18n="people.address">Address</span><textarea id="profile-address" rows="3" maxlength="100"></textarea></label>
                </fieldset>
                <div class="people-dialog__actions">
                    <button class="app-button" id="save-profile" type="submit" disabled data-i18n="common.save">Save</button>
                </div>
            </form>
        </section>

        <section class="app-panel" id="roles" aria-labelledby="roles-heading">
            <div class="page-heading">
                <div>
                    <h2 id="roles-heading" data-i18n="people.roles">Roles</h2>
                    <p class="people-help" data-i18n="people.roleNote">Roles can be assigned to users. Permission management is not available through this API.</p>
                </div>
                <div class="people-actions">
                    <button class="app-button app-button--secondary" id="refresh-roles" type="button" data-i18n="common.refresh">Refresh</button>
                    <button class="app-button" id="create-role" type="button" data-i18n="people.createRole">Create role</button>
                </div>
            </div>
            <p class="app-alert people-notice" id="role-notice" role="status" aria-live="polite"></p>
            <div class="app-table-wrap" id="roles-table-wrap" aria-busy="false">
                <table class="app-table people-table" aria-labelledby="roles-heading">
                    <thead><tr>
                        <th scope="col" data-i18n="people.id">ID</th>
                        <th scope="col" data-i18n="people.roleName">Role name</th>
                        <th scope="col" data-i18n="common.actions">Actions</th>
                    </tr></thead>
                    <tbody id="role-rows"><tr><td class="people-empty" colspan="3" data-i18n="common.loading">Loading...</td></tr></tbody>
                </table>
            </div>
        </section>
    </main>
</div>

<dialog class="people-dialog" id="user-dialog" aria-labelledby="user-dialog-title">
    <form id="user-form">
        <h2 id="user-dialog-title" data-i18n="people.createUser">Create user</h2>
        <p class="people-help" data-i18n="people.passwordNote">Passwords are never displayed. The API requires a new password for every user update.</p>
        <p class="app-alert people-notice" id="user-dialog-notice" role="status" aria-live="polite"></p>
        <fieldset class="people-fieldset" id="user-fields">
            <label><span data-i18n="people.username">Username</span><input id="user-username" maxlength="60" autocomplete="username" required></label>
            <label><span data-i18n="people.password">Password</span><input id="user-password" type="password" minlength="8" maxlength="72" autocomplete="new-password" required><small class="people-help" data-i18n="people.passwordLength">Use 8 to 72 characters.</small></label>
            <label class="people-inline-check" id="enabled-field" hidden><input id="user-enabled" type="checkbox"><span data-i18n="people.enabled">Account enabled</span></label>
            <div class="people-field people-field--wide">
                <span data-i18n="people.assignRoles">Assigned roles</span>
                <div class="people-role-options" id="user-role-options" role="group" aria-label="Assigned roles" data-i18n-aria-label="people.assignRoles"></div>
            </div>
        </fieldset>
        <div class="people-dialog__actions">
            <button class="app-button app-button--secondary" type="button" data-dialog-close data-i18n="common.cancel">Cancel</button>
            <button class="app-button" id="save-user" type="submit" data-i18n="common.save">Save</button>
        </div>
    </form>
</dialog>

<dialog class="people-dialog" id="details-dialog" aria-labelledby="details-title">
    <h2 id="details-title" data-i18n="people.userDetails">User details</h2>
    <dl class="people-details">
        <dt data-i18n="people.id">ID</dt><dd id="detail-id"></dd>
        <dt data-i18n="people.username">Username</dt><dd id="detail-username"></dd>
        <dt data-i18n="people.accountStatus">Account status</dt><dd id="detail-enabled"></dd>
        <dt data-i18n="people.roles">Roles</dt><dd id="detail-roles"></dd>
    </dl>
    <div class="people-dialog__actions"><button class="app-button app-button--secondary" type="button" data-dialog-close data-i18n="common.close">Close</button></div>
</dialog>

<dialog class="people-dialog" id="role-dialog" aria-labelledby="role-dialog-title">
    <form id="role-form">
        <h2 id="role-dialog-title" data-i18n="people.createRole">Create role</h2>
        <p class="app-alert people-notice" id="role-dialog-notice" role="status" aria-live="polite"></p>
        <fieldset class="people-fieldset">
            <label class="people-field--wide"><span data-i18n="people.roleName">Role name</span><input id="role-name" maxlength="50" required></label>
        </fieldset>
        <div class="people-dialog__actions">
            <button class="app-button app-button--secondary" type="button" data-dialog-close data-i18n="common.cancel">Cancel</button>
            <button class="app-button" id="save-role" type="submit" data-i18n="common.save">Save</button>
        </div>
    </form>
</dialog>

<script>
    const peoplePageSize = 10;
    const peopleState = { page: 0, totalPages: 0, users: [], roles: [], rolesLoaded: false, roleLoadFailed: false, userRequestId: 0, roleRequestId: 0, editUserRequestId: 0, editUserRolesValidated: false, profileRequestId: 0, detailRequestId: 0, selectedUser: null, detailUser: null, userMode: 'create', roleMode: 'create' };
    const pendingMutations = new Set();
    const peopleById = id => document.getElementById(id);
    const peopleNumber = () => new Intl.NumberFormat(StoreI18n.locale);
    const localHost = ['localhost', '127.0.0.1', '::1', '[::1]'].includes(location.hostname);

    function peopleText(element, key, params) {
        element.dataset.i18n = key;
        if (params) element.dataset.i18nParams = JSON.stringify(params);
        else delete element.dataset.i18nParams;
        element.textContent = StoreI18n.t(key, params);
    }

    function peopleNotice(id, key, type = 'error') {
        const element = peopleById(id);
        if (!key) {
            element.textContent = '';
            delete element.dataset.i18n;
            element.classList.remove('is-visible');
            return;
        }
        peopleText(element, key);
        element.classList.add('is-visible', type === 'success' ? 'app-alert--success' : 'app-alert--error');
        element.classList.toggle('app-alert--success', type === 'success');
        element.classList.toggle('app-alert--error', type !== 'success');
    }

    function logPeopleError(operation, error) {
        if (localHost) console.error(`People management ${operation} failed.`, error);
    }

    function setBusy(wrapId, busy) {
        peopleById(wrapId).setAttribute('aria-busy', String(busy));
    }

    function addCell(row, value, className) {
        const cell = document.createElement('td');
        const bdi = document.createElement('bdi');
        bdi.dir = 'auto';
        bdi.textContent = value == null ? '' : String(value);
        cell.append(bdi);
        if (className) cell.className = className;
        row.append(cell);
        return cell;
    }

    function setBdiText(id, value) {
        const container = peopleById(id);
        const bdi = document.createElement('bdi');
        bdi.dir = 'auto';
        bdi.textContent = value == null ? '' : String(value);
        container.replaceChildren(bdi);
    }

    function addEmptyRow(body, columns, key) {
        const row = document.createElement('tr');
        const cell = document.createElement('td');
        cell.colSpan = columns;
        cell.className = 'people-empty';
        peopleText(cell, key);
        row.append(cell);
        body.replaceChildren(row);
    }

    function translatedButton(key, action, style = 'app-button--secondary') {
        const button = document.createElement('button');
        button.type = 'button';
        button.className = `app-button ${style}`;
        peopleText(button, key);
        button.addEventListener('click', action);
        return button;
    }

    function validRoleId(id) {
        return Number.isSafeInteger(id) && id > 0;
    }

    function validRoleCatalog(roles) {
        if (!Array.isArray(roles)) return false;
        const ids = new Set();
        const names = new Set();
        for (const role of roles) {
            if (!role || typeof role.name !== 'string' || !role.name.trim() || !validRoleId(role.id)
                || ids.has(role.id) || names.has(role.name)) return false;
            ids.add(role.id);
            names.add(role.name);
        }
        return true;
    }

    function roleIdsForUser(user) {
        if (!peopleState.rolesLoaded || !validRoleCatalog(peopleState.roles)
            || !user || !Array.isArray(user.roles)) return null;
        const ids = [];
        const roleNames = new Set();
        const roleIds = new Set();
        for (const roleName of user.roles) {
            if (typeof roleName !== 'string' || !roleName.trim() || roleNames.has(roleName)) return null;
            roleNames.add(roleName);
            const matches = peopleState.roles.filter(item => item.name === roleName);
            if (matches.length !== 1) return null;
            const role = matches[0];
            if (!validRoleId(role.id) || roleIds.has(role.id)) return null;
            roleIds.add(role.id);
            ids.push(role.id);
        }
        return ids;
    }

    async function loadUsers(page = peopleState.page) {
        const requestId = ++peopleState.userRequestId;
        setBusy('users-table-wrap', true);
        try {
            const query = StoreApi.pageQuery(page, peoplePageSize);
            const result = await StoreApi.request(`/users/page?${query}`);
            if (requestId !== peopleState.userRequestId) return false;
            if (!result || !Array.isArray(result.content) || typeof result.totalPages !== 'number') throw new Error('Invalid page response');
            peopleState.page = result.page;
            peopleState.totalPages = result.totalPages;
            peopleState.users = result.content;
            renderUsers();
            renderUserPage();
            peopleNotice('user-notice', null);
            return true;
        } catch (error) {
            if (requestId !== peopleState.userRequestId) return false;
            logPeopleError('user list', error);
            addEmptyRow(peopleById('user-rows'), 5, 'people.usersUnavailable');
            peopleNotice('user-notice', 'people.loadUsersFailed');
            return false;
        } finally {
            if (requestId === peopleState.userRequestId) setBusy('users-table-wrap', false);
        }
    }

    function renderUsers() {
        const body = peopleById('user-rows');
        if (!peopleState.users.length) return addEmptyRow(body, 5, 'people.noUsers');
        const fragment = document.createDocumentFragment();
        peopleState.users.forEach(user => {
            const row = document.createElement('tr');
            addCell(row, peopleNumber().format(user.id));
            addCell(row, user.username);
            const statusCell = document.createElement('td');
            const status = document.createElement('span');
            status.className = 'people-status';
            status.dataset.enabled = String(Boolean(user.enabled));
            peopleText(status, user.enabled ? 'people.enabled' : 'people.disabled');
            statusCell.append(status);
            row.append(statusCell);
            addCell(row, (user.roles || []).join(', '));
            const actions = document.createElement('td');
            actions.className = 'people-actions';
            actions.append(translatedButton('people.view', () => viewUser(user.id)));
            actions.append(translatedButton('people.edit', () => editUser(user)));
            actions.append(translatedButton('people.profile', () => openProfile(user), 'app-button--secondary'));
            actions.append(translatedButton('people.delete', () => deleteUser(user), 'app-button--danger'));
            row.append(actions);
            fragment.append(row);
        });
        body.replaceChildren(fragment);
    }

    function renderUserPage() {
        const summary = peopleById('user-page-summary');
        peopleText(summary, peopleState.totalPages ? 'people.pageOf' : 'people.noPages', peopleState.totalPages ? {
            current: peopleNumber().format(peopleState.page + 1), total: peopleNumber().format(peopleState.totalPages)
        } : undefined);
        peopleById('user-prev').disabled = peopleState.page <= 0;
        peopleById('user-next').disabled = peopleState.page + 1 >= peopleState.totalPages;
    }

    async function loadRoles() {
        const requestId = ++peopleState.roleRequestId;
        setBusy('roles-table-wrap', true);
        try {
            const result = await StoreApi.request('/roles');
            if (requestId !== peopleState.roleRequestId) return false;
            if (!validRoleCatalog(result)) throw new Error('Invalid role list response');
            peopleState.roles = result;
            peopleState.rolesLoaded = true;
            peopleState.roleLoadFailed = false;
            renderRoles();
            peopleNotice('role-notice', null);
            return true;
        } catch (error) {
            if (requestId !== peopleState.roleRequestId) return false;
            peopleState.rolesLoaded = false;
            peopleState.roleLoadFailed = true;
            logPeopleError('role list', error);
            addEmptyRow(peopleById('role-rows'), 3, 'people.rolesUnavailable');
            peopleNotice('role-notice', 'people.loadRolesFailed');
            return false;
        } finally {
            if (requestId === peopleState.roleRequestId) setBusy('roles-table-wrap', false);
        }
    }

    function renderRoles() {
        const body = peopleById('role-rows');
        if (!peopleState.roles.length) return addEmptyRow(body, 3, 'people.noRoles');
        const fragment = document.createDocumentFragment();
        peopleState.roles.forEach(role => {
            const row = document.createElement('tr');
            addCell(row, peopleNumber().format(role.id));
            addCell(row, role.name);
            const actions = document.createElement('td');
            actions.className = 'people-actions';
            actions.append(translatedButton('people.edit', () => openRoleForm(role)));
            actions.append(translatedButton('people.delete', () => deleteRole(role), 'app-button--danger'));
            row.append(actions);
            fragment.append(row);
        });
        body.replaceChildren(fragment);
    }

    function renderRoleOptions(selectedIds = []) {
        const container = peopleById('user-role-options');
        if (!peopleState.roles.length) {
            const note = document.createElement('span');
            peopleText(note, 'people.noRolesToAssign');
            container.replaceChildren(note);
            return;
        }
        const fragment = document.createDocumentFragment();
        peopleState.roles.forEach(role => {
            const label = document.createElement('label');
            const input = document.createElement('input');
            input.type = 'checkbox';
            input.name = 'roleIds';
            input.value = String(role.id);
            input.checked = selectedIds.includes(role.id);
            const name = document.createElement('bdi');
            name.dir = 'auto';
            name.textContent = role.name;
            label.append(input, name);
            fragment.append(label);
        });
        container.replaceChildren(fragment);
    }

    function selectedRoleIds() {
        if (!peopleState.rolesLoaded || !validRoleCatalog(peopleState.roles)) return null;
        const inputs = [...peopleById('user-role-options').querySelectorAll('input[name="roleIds"]')];
        if (inputs.length !== peopleState.roles.length) return null;
        const availableIds = new Set(peopleState.roles.map(role => role.id));
        const renderedIds = inputs.map(input => Number(input.value));
        if (renderedIds.some(id => !validRoleId(id) || !availableIds.has(id))
            || new Set(renderedIds).size !== availableIds.size) return null;
        return inputs.filter(input => input.checked).map(input => Number(input.value));
    }

    function openUserForm(mode, user) {
        peopleState.userMode = mode;
        peopleState.editUserRolesValidated = false;
        const form = peopleById('user-form');
        form.reset();
        peopleNotice('user-dialog-notice', null);
        peopleState.editingUserId = user?.id ?? null;
        peopleById('user-username').value = user?.username || '';
        peopleById('user-password').value = '';
        peopleById('user-password').required = true;
        peopleById('enabled-field').hidden = mode === 'create';
        peopleById('user-enabled').checked = user ? Boolean(user.enabled) : true;
        const ids = user ? roleIdsForUser(user) : [];
        if (ids === null) {
            peopleNotice('user-notice', 'people.incompleteRoleData');
            return;
        }
        peopleState.editUserRolesValidated = true;
        renderRoleOptions(ids || []);
        peopleText(peopleById('user-dialog-title'), mode === 'create' ? 'people.createUser' : 'people.editUser');
        peopleText(peopleById('save-user'), 'common.save');
        peopleById('user-dialog').showModal();
        peopleById('user-username').focus();
    }

    async function editUser(user) {
        const requestId = ++peopleState.editUserRequestId;
        if (!peopleState.rolesLoaded) {
            peopleNotice('user-notice', peopleState.roleLoadFailed ? 'people.loadRolesFailed' : 'people.rolesStillLoading');
            return;
        }
        peopleState.editUserRolesValidated = false;
        try {
            const details = await StoreApi.request(`/users/${user.id}`);
            if (requestId !== peopleState.editUserRequestId) return;
            if (!details || details.id !== user.id) {
                peopleNotice('user-notice', 'people.loadUserFailed');
                return;
            }
            if (roleIdsForUser(details) === null) {
                peopleNotice('user-notice', 'people.incompleteRoleData');
                return;
            }
            openUserForm('edit', details);
        } catch (error) {
            if (requestId !== peopleState.editUserRequestId) return;
            logPeopleError('user detail', error);
            peopleNotice('user-notice', 'people.loadUserFailed');
        }
    }

    async function viewUser(id) {
        const requestId = ++peopleState.detailRequestId;
        try {
            const user = await StoreApi.request(`/users/${id}`);
            if (requestId !== peopleState.detailRequestId) return;
            peopleState.detailUser = user;
            renderUserDetails(user);
            peopleById('details-dialog').showModal();
        } catch (error) {
            if (requestId !== peopleState.detailRequestId) return;
            logPeopleError('user detail', error);
            peopleNotice('user-notice', 'people.loadUserFailed');
        }
    }

    function renderUserDetails(user) {
        setBdiText('detail-id', peopleNumber().format(user.id));
        setBdiText('detail-username', user.username);
        peopleText(peopleById('detail-enabled'), user.enabled ? 'people.enabled' : 'people.disabled');
        if ((user.roles || []).length) setBdiText('detail-roles', user.roles.join(', '));
        else peopleText(peopleById('detail-roles'), 'people.noAssignedRoles');
    }

    function openProfile(user) {
        peopleState.selectedUser = user;
        peopleText(peopleById('profile-owner'), 'people.profileForUser', { username: user.username });
        peopleById('profile-fields').disabled = true;
        peopleById('save-profile').disabled = true;
        peopleById('profile-form').reset();
        peopleNotice('profile-notice', 'people.loadingProfile', 'success');
        location.hash = 'profiles';
        peopleById('profiles').scrollIntoView({ behavior: 'smooth', block: 'start' });
        loadProfile(user);
    }

    async function loadProfile(user) {
        const requestId = ++peopleState.profileRequestId;
        try {
            const profile = await StoreApi.request(`/users/${user.id}/profile`);
            if (requestId !== peopleState.profileRequestId || peopleState.selectedUser?.id !== user.id) return;
            fillProfile(profile);
            peopleNotice('profile-notice', 'people.profileLoaded', 'success');
        } catch (error) {
            if (requestId !== peopleState.profileRequestId || peopleState.selectedUser?.id !== user.id) return;
            logPeopleError('profile lookup', error);
            if (error.status === 404) {
                peopleById('profile-form').reset();
                peopleNotice('profile-notice', 'people.profileNotCreated', 'success');
            } else {
                peopleNotice('profile-notice', 'people.loadProfileFailed');
                return;
            }
        }
        peopleById('profile-fields').disabled = false;
        peopleById('save-profile').disabled = false;
    }

    function fillProfile(profile) {
        peopleById('profile-first-name').value = profile.firstName || '';
        peopleById('profile-last-name').value = profile.lastName || '';
        peopleById('profile-phone').value = profile.phoneNumber || '';
        peopleById('profile-birth-date').value = profile.birthDate || '';
        peopleById('profile-address').value = profile.address || '';
    }

    async function deleteUser(user) {
        const operationKey = `user-delete:${user.id}`;
        if (pendingMutations.has(operationKey)) return;
        if (!confirm(StoreI18n.t('people.confirmDeleteUser', { username: user.username }))) return;
        pendingMutations.add(operationKey);
        try {
            await StoreApi.request(`/users/${user.id}`, { method: 'DELETE' });
        } catch (error) {
            logPeopleError('user deletion', error);
            peopleNotice('user-notice', 'people.deleteUserFailed');
            pendingMutations.delete(operationKey);
            return;
        }
        try {
            const nextPage = peopleState.users.length === 1 && peopleState.page > 0 ? peopleState.page - 1 : peopleState.page;
            const refreshed = await loadUsers(nextPage);
            peopleNotice('user-notice', refreshed ? 'people.userDeleted' : 'people.userDeletedRefreshFailed', refreshed ? 'success' : 'error');
        } finally {
            pendingMutations.delete(operationKey);
        }
    }

    function openRoleForm(role) {
        peopleState.roleMode = role ? 'edit' : 'create';
        peopleById('role-form').reset();
        peopleNotice('role-dialog-notice', null);
        peopleState.editingRole = role || null;
        peopleById('role-name').value = role?.name || '';
        peopleText(peopleById('role-dialog-title'), role ? 'people.editRole' : 'people.createRole');
        peopleById('role-dialog').showModal();
        peopleById('role-name').focus();
    }

    function showMutationFailure(noticeId, error) {
        const rejected = error && error.status >= 400 && error.status < 500;
        peopleNotice(noticeId, rejected ? 'people.requestRejected' : 'people.mutationUncertain');
    }

    async function deleteRole(role) {
        const operationKey = `role-delete:${role.id}`;
        if (pendingMutations.has(operationKey)) return;
        if (!confirm(StoreI18n.t('people.confirmDeleteRole', { name: role.name }))) return;
        pendingMutations.add(operationKey);
        try {
            await StoreApi.request(`/roles/${role.id}`, { method: 'DELETE' });
        } catch (error) {
            logPeopleError('role deletion', error);
            pendingMutations.delete(operationKey);
            peopleNotice('role-notice', error.status === 409 ? 'people.deleteRoleConflict' : 'people.deleteRoleFailed');
            return;
        }
        try {
            const [rolesRefreshed, usersRefreshed] = await Promise.all([loadRoles(), loadUsers(peopleState.page)]);
            const refreshed = rolesRefreshed && usersRefreshed;
            peopleNotice('role-notice', refreshed ? 'people.roleDeleted' : 'people.roleDeletedRefreshFailed', refreshed ? 'success' : 'error');
        } finally {
            pendingMutations.delete(operationKey);
        }
    }

    async function submitWithButton(button, action, onFailure) {
        if (button.disabled) return false;
        button.disabled = true;
        try {
            await action();
            return true;
        } catch (error) {
            onFailure(error);
            return false;
        } finally {
            button.disabled = false;
        }
    }

    peopleById('user-form').addEventListener('submit', async event => {
        event.preventDefault();
        const mode = peopleState.userMode;
        if (mode === 'edit' && !peopleState.editUserRolesValidated) {
            peopleNotice('user-dialog-notice', 'people.incompleteRoleData');
            return;
        }
        const roleIds = selectedRoleIds();
        if (roleIds === null) {
            peopleNotice('user-dialog-notice', 'people.incompleteRoleData');
            return;
        }
        const username = peopleById('user-username').value.trim();
        const request = {
            username,
            password: peopleById('user-password').value,
            enabled: mode === 'create' ? true : peopleById('user-enabled').checked,
            roleIds
        };
        const button = peopleById('save-user');
        const succeeded = await submitWithButton(button, async () => {
            await StoreApi.request(mode === 'create' ? '/users' : `/users/${peopleState.editingUserId}`, {
                method: mode === 'create' ? 'POST' : 'PUT', body: JSON.stringify(request)
            });
        }, error => {
            logPeopleError('user save', error);
            showMutationFailure('user-dialog-notice', error);
        });
        if (!succeeded) return;
        peopleById('user-dialog').close();
        const refreshed = await loadUsers(mode === 'create' ? 0 : peopleState.page);
        const successKey = mode === 'create' ? 'people.userCreated' : 'people.userUpdated';
        peopleNotice('user-notice', refreshed ? successKey : 'people.userSavedRefreshFailed', refreshed ? 'success' : 'error');
    });

    peopleById('profile-form').addEventListener('submit', async event => {
        event.preventDefault();
        const user = peopleState.selectedUser;
        if (!user) return;
        const request = {
            firstName: peopleById('profile-first-name').value.trim(),
            lastName: peopleById('profile-last-name').value.trim(),
            phoneNumber: peopleById('profile-phone').value.trim() || null,
            birthDate: peopleById('profile-birth-date').value || null,
            address: peopleById('profile-address').value.trim() || null
        };
        const button = peopleById('save-profile');
        await submitWithButton(button, async () => {
            await StoreApi.request(`/users/${user.id}/profile`, { method: 'PUT', body: JSON.stringify(request) });
            peopleNotice('profile-notice', 'people.profileSaved', 'success');
        }, error => {
            logPeopleError('profile save', error);
            showMutationFailure('profile-notice', error);
        });
    });

    peopleById('role-form').addEventListener('submit', async event => {
        event.preventDefault();
        const name = peopleById('role-name').value.trim();
        const isEdit = peopleState.roleMode === 'edit';
        const role = isEdit ? peopleState.editingRole : null;
        const button = peopleById('role-form').querySelector('[type="submit"]');
        const succeeded = await submitWithButton(button, async () => {
            await StoreApi.request(isEdit ? `/roles/${role.id}` : '/roles', {
                method: isEdit ? 'PUT' : 'POST', body: JSON.stringify({ name })
            });
        }, error => {
            logPeopleError('role save', error);
            showMutationFailure('role-dialog-notice', error);
        });
        if (!succeeded) return;
        peopleById('role-dialog').close();
        const [rolesRefreshed, usersRefreshed] = await Promise.all([loadRoles(), loadUsers(peopleState.page)]);
        const refreshed = rolesRefreshed && usersRefreshed;
        const successKey = isEdit ? 'people.roleUpdated' : 'people.roleCreated';
        peopleNotice('role-notice', refreshed ? successKey : 'people.roleSavedRefreshFailed', refreshed ? 'success' : 'error');
    });

    peopleById('create-user').addEventListener('click', () => {
        peopleState.editUserRequestId += 1;
        if (!peopleState.rolesLoaded) {
            peopleNotice('user-notice', peopleState.roleLoadFailed ? 'people.loadRolesFailed' : 'people.rolesStillLoading');
            return;
        }
        peopleState.editingUserId = null;
        openUserForm('create', null);
    });
    peopleById('create-role').addEventListener('click', () => {
        peopleState.editingRole = null;
        openRoleForm(null);
    });
    peopleById('refresh-users').addEventListener('click', () => loadUsers(peopleState.page));
    peopleById('refresh-roles').addEventListener('click', loadRoles);
    peopleById('user-prev').addEventListener('click', () => { if (peopleState.page > 0) loadUsers(peopleState.page - 1); });
    peopleById('user-next').addEventListener('click', () => { if (peopleState.page + 1 < peopleState.totalPages) loadUsers(peopleState.page + 1); });
    document.querySelectorAll('[data-dialog-close]').forEach(button => button.addEventListener('click', () => button.closest('dialog').close()));

    function updatePeopleNavigation() {
        const selectedHash = ['#profiles', '#roles'].includes(location.hash) ? location.hash : '';
        document.querySelectorAll('.app-sidebar a[href*="people.jsp"]').forEach(link => {
            const active = selectedHash ? link.hash === selectedHash : !link.hash;
            if (active) link.setAttribute('aria-current', 'page');
            else link.removeAttribute('aria-current');
        });
    }
    window.addEventListener('hashchange', updatePeopleNavigation);
    document.addEventListener('languagechange', () => {
        renderUserPage();
        if (peopleState.users.length) renderUsers();
        if (peopleState.roles.length) renderRoles();
        if (peopleState.detailUser) renderUserDetails(peopleState.detailUser);
    });
    document.addEventListener('DOMContentLoaded', () => {
        updatePeopleNavigation();
        loadUsers(0);
        loadRoles();
    });
</script>
</body>
</html>
