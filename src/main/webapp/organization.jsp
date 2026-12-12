<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title data-i18n="organization.pageTitle">Organization Management | Black Inc Mega Store</title>
    <%@ include file="/WEB-INF/fragments/app-head.jspf" %>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/organization.css">
</head>
<body class="app-shell">
<a class="skip-link" href="#main-content" data-i18n="common.skipToMain">Skip to main content</a>
<%@ include file="/WEB-INF/fragments/app-header.jspf" %>
<div class="app-layout">
    <%@ include file="/WEB-INF/fragments/app-sidebar.jspf" %>
    <main class="app-main" id="main-content">
        <div class="page-heading">
            <div>
                <p class="breadcrumbs" data-i18n="nav.organization">Organization</p>
                <h2 data-i18n="organization.title">Organization Management</h2>
            </div>
        </div>

        <p class="app-alert organization-notice" id="organization-notice" role="status" aria-live="polite"></p>

        <section class="app-panel" id="organizations" aria-labelledby="organizations-heading">
            <div class="organization-toolbar">
                <div>
                    <h2 id="organizations-heading" data-i18n="organization.organizations">Organizations</h2>
                    <p class="organization-help" data-i18n="organization.organizationHelp">Manage organizations and their lifecycle status.</p>
                </div>
                <div class="organization-actions">
                    <button class="app-button app-button--secondary" id="refresh-organizations" type="button" data-i18n="common.refresh">Refresh</button>
                    <button class="app-button" id="create-organization" type="button" data-i18n="organization.createOrganization">Create organization</button>
                </div>
            </div>
            <p class="app-alert organization-notice" id="organizations-notice" role="status" aria-live="polite"></p>
            <div class="app-table-wrap" id="organizations-wrap" aria-busy="false">
                <table class="app-table organization-table" aria-labelledby="organizations-heading">
                    <thead><tr>
                        <th scope="col" data-i18n="organization.id">ID</th>
                        <th scope="col" data-i18n="organization.name">Name</th>
                        <th scope="col" data-i18n="organization.registrationNumber">Registration number</th>
                        <th scope="col" data-i18n="organization.email">Email</th>
                        <th scope="col" data-i18n="organization.status">Status</th>
                        <th scope="col" data-i18n="common.actions">Actions</th>
                    </tr></thead>
                    <tbody id="organization-rows"><tr><td class="organization-empty" colspan="6" data-i18n="common.loading">Loading...</td></tr></tbody>
                </table>
            </div>
            <div class="organization-pager" aria-label="Organization pages" data-i18n-aria-label="organization.organizationPagination">
                <span id="organization-page-summary" data-page-summary></span>
                <button class="app-button app-button--secondary" id="organization-prev" type="button" data-i18n="common.previous">Previous</button>
                <button class="app-button app-button--secondary" id="organization-next" type="button" data-i18n="common.next">Next</button>
            </div>
        </section>

        <section class="app-panel" id="branches" aria-labelledby="branches-heading">
            <div class="organization-toolbar">
                <div>
                    <h2 id="branches-heading" data-i18n="organization.branches">Branches</h2>
                    <p class="organization-help" data-i18n="organization.branchHelp">Create branches under an organization and manage their lifecycle status.</p>
                </div>
                <div class="organization-actions">
                    <button class="app-button app-button--secondary" id="refresh-branches" type="button" data-i18n="common.refresh">Refresh</button>
                    <button class="app-button" id="create-branch" type="button" data-i18n="organization.createBranch">Create branch</button>
                </div>
            </div>
            <div class="organization-filter">
                <label for="branch-organization-filter" data-i18n="organization.filterOrganization">Filter by organization</label>
                <select class="app-control" id="branch-organization-filter">
                    <option value="" data-i18n="organization.allOrganizations">All organizations</option>
                </select>
            </div>
            <p class="app-alert organization-notice" id="branches-notice" role="status" aria-live="polite"></p>
            <div class="app-table-wrap" id="branches-wrap" aria-busy="false">
                <table class="app-table organization-table" aria-labelledby="branches-heading">
                    <thead><tr>
                        <th scope="col" data-i18n="organization.id">ID</th>
                        <th scope="col" data-i18n="organization.name">Name</th>
                        <th scope="col" data-i18n="organization.branchCode">Branch code</th>
                        <th scope="col" data-i18n="organization.parentOrganization">Organization</th>
                        <th scope="col" data-i18n="organization.status">Status</th>
                        <th scope="col" data-i18n="common.actions">Actions</th>
                    </tr></thead>
                    <tbody id="branch-rows"><tr><td class="organization-empty" colspan="6" data-i18n="common.loading">Loading...</td></tr></tbody>
                </table>
            </div>
            <div class="organization-pager" aria-label="Branch pages" data-i18n-aria-label="organization.branchPagination">
                <span id="branch-page-summary" data-page-summary></span>
                <button class="app-button app-button--secondary" id="branch-prev" type="button" data-i18n="common.previous">Previous</button>
                <button class="app-button app-button--secondary" id="branch-next" type="button" data-i18n="common.next">Next</button>
            </div>
        </section>

        <section class="app-panel" id="departments" aria-labelledby="departments-heading">
            <div class="organization-toolbar">
                <div>
                    <h2 id="departments-heading" data-i18n="organization.departments">Departments</h2>
                    <p class="organization-help" data-i18n="organization.departmentHelp">Manage departments within branches and their employee memberships.</p>
                </div>
                <div class="organization-actions">
                    <button class="app-button app-button--secondary" id="refresh-departments" type="button" data-i18n="common.refresh">Refresh</button>
                    <button class="app-button" id="create-department" type="button" data-i18n="organization.createDepartment">Create department</button>
                </div>
            </div>
            <div class="organization-filter">
                <label for="department-branch-filter" data-i18n="organization.filterBranch">Filter by branch</label>
                <select class="app-control" id="department-branch-filter">
                    <option value="" data-i18n="organization.allBranches">All branches</option>
                </select>
            </div>
            <p class="app-alert organization-notice" id="departments-notice" role="status" aria-live="polite"></p>
            <div class="app-table-wrap" id="departments-wrap" aria-busy="false">
                <table class="app-table organization-table" aria-labelledby="departments-heading">
                    <thead><tr>
                        <th scope="col" data-i18n="organization.id">ID</th>
                        <th scope="col" data-i18n="organization.name">Name</th>
                        <th scope="col" data-i18n="organization.departmentCode">Department code</th>
                        <th scope="col" data-i18n="organization.parentBranch">Branch</th>
                        <th scope="col" data-i18n="organization.status">Status</th>
                        <th scope="col" data-i18n="common.actions">Actions</th>
                    </tr></thead>
                    <tbody id="department-rows"><tr><td class="organization-empty" colspan="6" data-i18n="common.loading">Loading...</td></tr></tbody>
                </table>
            </div>
            <div class="organization-pager" aria-label="Department pages" data-i18n-aria-label="organization.departmentPagination">
                <span id="department-page-summary" data-page-summary></span>
                <button class="app-button app-button--secondary" id="department-prev" type="button" data-i18n="common.previous">Previous</button>
                <button class="app-button app-button--secondary" id="department-next" type="button" data-i18n="common.next">Next</button>
            </div>
        </section>

        <section class="app-panel" id="department-membership" aria-labelledby="membership-heading">
            <h2 id="membership-heading" data-i18n="organization.membership">Department employee membership</h2>
            <p class="organization-help" data-i18n="organization.membershipHint">Choose Employees from a department row to view or change its membership.</p>
            <p class="app-alert organization-notice" id="membership-notice" role="status" aria-live="polite"></p>
            <p id="membership-owner" data-i18n="organization.noDepartmentSelected">No department selected.</p>
            <form id="membership-form" class="organization-membership-form">
                <label for="membership-user-id"><span data-i18n="organization.existingUserId">Existing user ID</span>
                    <input id="membership-user-id" type="number" min="1" step="1" inputmode="numeric" required disabled>
                </label>
                <button class="app-button" id="add-member" type="submit" disabled data-i18n="organization.addEmployee">Add employee</button>
            </form>
            <p class="organization-help" data-i18n="organization.employeePickerLimit">There is no employee directory endpoint to populate a reliable picker. Enter the ID of an existing user who should be a department employee.</p>
            <div class="app-table-wrap" id="employees-wrap" aria-busy="false">
                <table class="app-table organization-table" aria-labelledby="membership-heading">
                    <thead><tr><th scope="col" data-i18n="organization.id">ID</th><th scope="col" data-i18n="people.username">Username</th><th scope="col" data-i18n="common.actions">Actions</th></tr></thead>
                    <tbody id="employee-rows"><tr><td class="organization-empty" colspan="3" data-i18n="organization.selectDepartmentEmployees">Select a department to load employees.</td></tr></tbody>
                </table>
            </div>
        </section>
    </main>
</div>

<dialog class="organization-dialog" id="organization-dialog" aria-labelledby="organization-dialog-title">
    <form id="organization-form">
        <h2 id="organization-dialog-title" data-i18n="organization.createOrganization">Create organization</h2>
        <p class="app-alert organization-notice" id="organization-dialog-notice" role="status" aria-live="polite"></p>
        <fieldset class="organization-fields" id="organization-fields">
            <label><span data-i18n="organization.name">Name</span><input id="organization-name" maxlength="150" required></label>
            <label><span data-i18n="organization.registrationNumber">Registration number</span><input id="organization-registration" maxlength="50" required></label>
            <label><span data-i18n="organization.email">Email</span><input id="organization-email" type="email" maxlength="100" required></label>
            <label><span data-i18n="organization.website">Website</span><input id="organization-website" maxlength="100"></label>
            <label><span data-i18n="organization.establishmentDate">Establishment date</span><input id="organization-establishment-date" type="date"></label>
        </fieldset>
        <div class="organization-dialog__actions">
            <button class="app-button app-button--secondary" type="button" data-dialog-close data-i18n="common.cancel">Cancel</button>
            <button class="app-button" id="save-organization" type="submit" data-i18n="common.save">Save</button>
        </div>
    </form>
</dialog>

<dialog class="organization-dialog" id="branch-dialog" aria-labelledby="branch-dialog-title">
    <form id="branch-form">
        <h2 id="branch-dialog-title" data-i18n="organization.createBranch">Create branch</h2>
        <p class="app-alert organization-notice" id="branch-dialog-notice" role="status" aria-live="polite"></p>
        <fieldset class="organization-fields" id="branch-fields">
            <label class="organization-field--wide"><span data-i18n="organization.parentOrganization">Organization</span><select id="branch-organization" required></select></label>
            <label><span data-i18n="organization.name">Name</span><input id="branch-name" maxlength="150" required></label>
            <label><span data-i18n="organization.branchCode">Branch code</span><input id="branch-code" maxlength="50" required></label>
            <label><span data-i18n="organization.phoneNumber">Phone number</span><input id="branch-phone" maxlength="20"></label>
            <label><span data-i18n="organization.email">Email</span><input id="branch-email" type="email" maxlength="100" required></label>
            <label><span data-i18n="organization.website">Website</span><input id="branch-website" maxlength="100"></label>
            <label><span data-i18n="organization.openingDate">Opening date</span><input id="branch-opening-date" type="date"></label>
            <label class="organization-field--wide"><span data-i18n="organization.address">Address</span><input id="branch-address" maxlength="150" required></label>
        </fieldset>
        <div class="organization-dialog__actions">
            <button class="app-button app-button--secondary" type="button" data-dialog-close data-i18n="common.cancel">Cancel</button>
            <button class="app-button" id="save-branch" type="submit" data-i18n="common.save">Save</button>
        </div>
    </form>
</dialog>

<dialog class="organization-dialog" id="department-dialog" aria-labelledby="department-dialog-title">
    <form id="department-form">
        <h2 id="department-dialog-title" data-i18n="organization.createDepartment">Create department</h2>
        <p class="app-alert organization-notice" id="department-dialog-notice" role="status" aria-live="polite"></p>
        <fieldset class="organization-fields" id="department-fields">
            <label class="organization-field--wide"><span data-i18n="organization.parentBranch">Branch</span><select id="department-branch" required></select></label>
            <label><span data-i18n="organization.name">Name</span><input id="department-name" maxlength="150" required></label>
            <label><span data-i18n="organization.departmentCode">Department code</span><input id="department-code" maxlength="50" required></label>
            <label class="organization-field--wide"><span data-i18n="organization.description">Description</span><textarea id="department-description" rows="3" maxlength="500"></textarea></label>
        </fieldset>
        <div class="organization-dialog__actions">
            <button class="app-button app-button--secondary" type="button" data-dialog-close data-i18n="common.cancel">Cancel</button>
            <button class="app-button" id="save-department" type="submit" data-i18n="common.save">Save</button>
        </div>
    </form>
</dialog>

<dialog class="organization-dialog" id="details-dialog" aria-labelledby="details-title">
    <h2 id="details-title" data-i18n="organization.details">Details</h2>
    <dl class="organization-details" id="details-list"></dl>
    <div class="organization-dialog__actions"><button class="app-button app-button--secondary" type="button" data-dialog-close data-i18n="common.close">Close</button></div>
</dialog>

<script>
    const organizationPageSize = 10;
    const organizationState = {
        organizations: { page: 0, totalPages: 0, items: [] },
        branches: { page: 0, totalPages: 0, items: [], filteredItems: null, filterId: '' },
        departments: { page: 0, totalPages: 0, items: [], filteredItems: null, filterId: '' },
        parentOrganizations: null,
        parentBranches: null,
        editOrganization: null,
        editBranch: null,
        editDepartment: null,
        selectedDepartment: null,
        employees: [],
        requestIds: { organizations: 0, branches: 0, departments: 0, employees: 0 },
        pending: new Set()
    };
    const byId = id => document.getElementById(id);
    const isLocal = ['localhost', '127.0.0.1', '::1', '[::1]'].includes(location.hostname);
    const formatNumber = value => new Intl.NumberFormat(StoreI18n.locale).format(value);

    function setText(element, key, params) {
        element.dataset.i18n = key;
        if (params) element.dataset.i18nParams = JSON.stringify(params);
        else delete element.dataset.i18nParams;
        element.textContent = StoreI18n.t(key, params);
    }

    function notice(id, key, type = 'error') {
        const element = byId(id);
        if (!key) {
            element.textContent = '';
            delete element.dataset.i18n;
            element.classList.remove('is-visible', 'app-alert--success', 'app-alert--error');
            return;
        }
        setText(element, key);
        element.classList.add('is-visible');
        element.classList.toggle('app-alert--success', type === 'success');
        element.classList.toggle('app-alert--error', type !== 'success');
    }

    function logFailure(operation, error) {
        if (isLocal) console.error(`Organization management ${operation} failed.`, error);
    }

    function bdi(value) {
        const element = document.createElement('bdi');
        element.dir = 'auto';
        element.textContent = value == null ? '' : String(value);
        return element;
    }

    function cell(row, value) {
        const td = document.createElement('td');
        td.append(bdi(value));
        row.append(td);
        return td;
    }

    function emptyRow(body, columnCount, key) {
        const row = document.createElement('tr');
        const td = document.createElement('td');
        td.colSpan = columnCount;
        td.className = 'organization-empty';
        setText(td, key);
        row.replaceChildren(td);
        body.replaceChildren(row);
    }

    function actionButton(key, callback, style = 'app-button--secondary') {
        const button = document.createElement('button');
        button.type = 'button';
        button.className = `app-button ${style}`;
        setText(button, key);
        button.addEventListener('click', event => callback(event.currentTarget));
        return button;
    }

    function statusLabel(status, group) {
        const known = ['ACTIVE', 'INACTIVE', ...(group === 'organization' ? ['SUSPENDED'] : group === 'branch' ? ['CLOSED'] : [])];
        const key = known.includes(status) ? `organization.${group}Status.${status}` : null;
        if (key && StoreI18n.has(key)) return { key };
        return { value: status };
    }

    function statusCell(row, status, group) {
        const td = document.createElement('td');
        const badge = document.createElement('span');
        badge.className = 'organization-status';
        badge.dataset.status = String(status || '').toLowerCase();
        const label = statusLabel(status, group);
        if (label.key) setText(badge, label.key);
        else badge.append(bdi(label.value));
        td.append(badge);
        row.append(td);
    }

    function pageSummary(state, id, previousId, nextId, local = false) {
        const summary = byId(id);
        const totalPages = state.totalPages;
        setText(summary, totalPages ? 'organization.pageOf' : 'organization.noPages', totalPages ? {
            current: formatNumber(state.page + 1), total: formatNumber(totalPages)
        } : undefined);
        byId(previousId).disabled = state.page <= 0;
        byId(nextId).disabled = state.page + 1 >= totalPages;
        summary.dataset.localPagination = String(local);
    }

    function setBusy(id, busy) {
        byId(id).setAttribute('aria-busy', String(busy));
    }

    function validatePage(result) {
        return result && Array.isArray(result.content)
            && Number.isInteger(result.page) && result.page >= 0
            && Number.isInteger(result.totalPages) && result.totalPages >= 0
            && Number.isInteger(result.totalElements) && result.totalElements >= 0;
    }

    function validList(result, key) {
        if (!Array.isArray(result) || result.some(item => !item || !Number.isSafeInteger(item.id) || item.id <= 0)) {
            throw new Error(`Invalid ${key} list response`);
        }
        return result;
    }

    function validEmployees(result) {
        if (!Array.isArray(result) || result.some(employee => !employee
            || !Number.isSafeInteger(employee.id) || employee.id <= 0
            || typeof employee.username !== 'string')) {
            throw new Error('Invalid employee list response');
        }
        return result;
    }

    async function loadOrganizations(page = organizationState.organizations.page) {
        const state = organizationState.organizations;
        const requestId = ++organizationState.requestIds.organizations;
        setBusy('organizations-wrap', true);
        try {
            const query = StoreApi.pageQuery(page, organizationPageSize);
            const result = await StoreApi.request(`/organizations/page?${query}`);
            if (requestId !== organizationState.requestIds.organizations) return false;
            if (!validatePage(result)) throw new Error('Invalid organization page response');
            state.page = result.page;
            state.totalPages = result.totalPages;
            state.items = result.content;
            renderOrganizations();
            pageSummary(state, 'organization-page-summary', 'organization-prev', 'organization-next');
            notice('organizations-notice', null);
            notice('organization-notice', null);
            return true;
        } catch (error) {
            if (requestId !== organizationState.requestIds.organizations) return false;
            logFailure('organization list', error);
            if (!state.items.length) emptyRow(byId('organization-rows'), 6, 'organization.loadFailed');
            notice('organizations-notice', 'organization.loadFailed');
            return false;
        } finally {
            if (requestId === organizationState.requestIds.organizations) setBusy('organizations-wrap', false);
        }
    }

    async function loadBranches(page = organizationState.branches.page) {
        const state = organizationState.branches;
        const requestId = ++organizationState.requestIds.branches;
        setBusy('branches-wrap', true);
        try {
            let items;
            let local = false;
            if (state.filterId) {
                items = validList(await StoreApi.request(`/branches?organizationId=${encodeURIComponent(state.filterId)}`), 'branch');
                local = true;
            } else {
                const query = StoreApi.pageQuery(page, organizationPageSize);
                const result = await StoreApi.request(`/branches/page?${query}`);
                if (!validatePage(result)) throw new Error('Invalid branch page response');
                state.page = result.page;
                state.totalPages = result.totalPages;
                state.items = result.content;
            }
            if (requestId !== organizationState.requestIds.branches) return false;
            if (local) {
                state.filteredItems = items;
                state.page = Math.min(page, Math.max(0, Math.ceil(items.length / organizationPageSize) - 1));
                state.totalPages = Math.ceil(items.length / organizationPageSize);
            } else state.filteredItems = null;
            renderBranches();
            pageSummary(state, 'branch-page-summary', 'branch-prev', 'branch-next', local);
            notice('branches-notice', null);
            return true;
        } catch (error) {
            if (requestId !== organizationState.requestIds.branches) return false;
            logFailure('branch list', error);
            if (!state.items.length && !state.filteredItems?.length) emptyRow(byId('branch-rows'), 6, 'organization.loadFailed');
            notice('branches-notice', 'organization.loadFailed');
            return false;
        } finally {
            if (requestId === organizationState.requestIds.branches) setBusy('branches-wrap', false);
        }
    }

    async function loadDepartments(page = organizationState.departments.page) {
        const state = organizationState.departments;
        const requestId = ++organizationState.requestIds.departments;
        setBusy('departments-wrap', true);
        try {
            let items;
            let local = false;
            if (state.filterId) {
                items = validList(await StoreApi.request(`/departments?branchId=${encodeURIComponent(state.filterId)}`), 'department');
                local = true;
            } else {
                const query = StoreApi.pageQuery(page, organizationPageSize);
                const result = await StoreApi.request(`/departments/page?${query}`);
                if (!validatePage(result)) throw new Error('Invalid department page response');
                state.page = result.page;
                state.totalPages = result.totalPages;
                state.items = result.content;
            }
            if (requestId !== organizationState.requestIds.departments) return false;
            if (local) {
                state.filteredItems = items;
                state.page = Math.min(page, Math.max(0, Math.ceil(items.length / organizationPageSize) - 1));
                state.totalPages = Math.ceil(items.length / organizationPageSize);
            } else state.filteredItems = null;
            renderDepartments();
            pageSummary(state, 'department-page-summary', 'department-prev', 'department-next', local);
            notice('departments-notice', null);
            return true;
        } catch (error) {
            if (requestId !== organizationState.requestIds.departments) return false;
            logFailure('department list', error);
            if (!state.items.length && !state.filteredItems?.length) emptyRow(byId('department-rows'), 6, 'organization.loadFailed');
            notice('departments-notice', 'organization.loadFailed');
            return false;
        } finally {
            if (requestId === organizationState.requestIds.departments) setBusy('departments-wrap', false);
        }
    }

    function visibleItems(state) {
        if (!state.filteredItems) return state.items;
        const start = state.page * organizationPageSize;
        return state.filteredItems.slice(start, start + organizationPageSize);
    }

    function renderOrganizations() {
        const body = byId('organization-rows');
        const items = organizationState.organizations.items;
        if (!items.length) return emptyRow(body, 6, 'organization.noOrganizations');
        const fragment = document.createDocumentFragment();
        items.forEach(item => {
            const row = document.createElement('tr');
            cell(row, formatNumber(item.id));
            cell(row, item.name);
            cell(row, item.registrationNumber);
            cell(row, item.email);
            statusCell(row, item.status, 'organization');
            const actions = document.createElement('td');
            actions.className = 'organization-actions';
            actions.append(actionButton('common.view', () => showDetails('organization', item)));
            actions.append(actionButton('common.edit', () => openOrganizationForm(item)));
            actions.append(actionButton('organization.viewBranches', () => filterBranches(item.id)));
            actions.append(actionButton(item.status === 'ACTIVE' ? 'organization.deactivate' : 'organization.activate', button => changeStatus('organization', item, button)));
            actions.append(actionButton('common.delete', button => deleteRecord('organization', item, button), 'app-button--danger'));
            row.append(actions);
            fragment.append(row);
        });
        body.replaceChildren(fragment);
    }

    function renderBranches() {
        const body = byId('branch-rows');
        const items = visibleItems(organizationState.branches);
        if (!items.length) return emptyRow(body, 6, 'organization.noBranches');
        const fragment = document.createDocumentFragment();
        items.forEach(item => {
            const row = document.createElement('tr');
            cell(row, formatNumber(item.id));
            cell(row, item.name);
            cell(row, item.branchCode);
            cell(row, item.organizationName);
            statusCell(row, item.status, 'branch');
            const actions = document.createElement('td');
            actions.className = 'organization-actions';
            actions.append(actionButton('common.view', () => showDetails('branch', item)));
            actions.append(actionButton('common.edit', () => openBranchForm(item)));
            actions.append(actionButton('organization.viewDepartments', () => filterDepartments(item.id)));
            actions.append(actionButton(item.status === 'ACTIVE' ? 'organization.deactivate' : 'organization.activate', button => changeStatus('branch', item, button)));
            actions.append(actionButton('common.delete', button => deleteRecord('branch', item, button), 'app-button--danger'));
            row.append(actions);
            fragment.append(row);
        });
        body.replaceChildren(fragment);
    }

    function renderDepartments() {
        const body = byId('department-rows');
        const items = visibleItems(organizationState.departments);
        if (!items.length) return emptyRow(body, 6, 'organization.noDepartments');
        const fragment = document.createDocumentFragment();
        items.forEach(item => {
            const row = document.createElement('tr');
            cell(row, formatNumber(item.id));
            cell(row, item.name);
            cell(row, item.code);
            cell(row, item.branchName);
            statusCell(row, item.status, 'department');
            const actions = document.createElement('td');
            actions.className = 'organization-actions';
            actions.append(actionButton('common.view', () => showDetails('department', item)));
            actions.append(actionButton('common.edit', () => openDepartmentForm(item)));
            actions.append(actionButton('organization.viewEmployees', () => loadEmployees(item)));
            actions.append(actionButton(item.status === 'ACTIVE' ? 'organization.deactivate' : 'organization.activate', button => changeStatus('department', item, button)));
            actions.append(actionButton('common.delete', button => deleteRecord('department', item, button), 'app-button--danger'));
            row.append(actions);
            fragment.append(row);
        });
        body.replaceChildren(fragment);
    }

    function setSelectOptions(select, items, selectedId, labelKey) {
        const placeholder = document.createElement('option');
        placeholder.value = '';
        setText(placeholder, labelKey);
        const fragment = document.createDocumentFragment();
        fragment.append(placeholder);
        items.forEach(item => {
            const option = document.createElement('option');
            option.value = String(item.id);
            option.dir = 'auto';
            option.textContent = item.name == null ? '' : String(item.name);
            if (item.id === selectedId) option.selected = true;
            fragment.append(option);
        });
        select.replaceChildren(fragment);
    }

    async function loadOrganizationsForSelect() {
        if (!organizationState.parentOrganizations) {
            organizationState.parentOrganizations = validList(await StoreApi.request('/organizations'), 'organization');
        }
        return organizationState.parentOrganizations;
    }

    async function loadBranchesForSelect() {
        if (!organizationState.parentBranches) {
            organizationState.parentBranches = validList(await StoreApi.request('/branches'), 'branch');
        }
        return organizationState.parentBranches.map(item => ({ id: item.id, name: item.name }));
    }

    async function loadFilterOptions() {
        try {
            const organizations = await loadOrganizationsForSelect();
            setSelectOptions(byId('branch-organization-filter'), organizations, Number(organizationState.branches.filterId) || null, 'organization.allOrganizations');
        } catch (error) {
            logFailure('organization filter options', error);
            notice('branches-notice', 'organization.parentOptionsFailed');
        }
        try {
            const branches = await loadBranchesForSelect();
            setSelectOptions(byId('department-branch-filter'), branches, Number(organizationState.departments.filterId) || null, 'organization.allBranches');
        } catch (error) {
            logFailure('branch filter options', error);
            notice('departments-notice', 'organization.parentOptionsFailed');
        }
    }

    function filterBranches(id) {
        organizationState.branches.filterId = String(id || '');
        organizationState.branches.page = 0;
        byId('branch-organization-filter').value = organizationState.branches.filterId;
        location.hash = 'branches';
        loadBranches(0);
        byId('branches').scrollIntoView({ behavior: 'smooth', block: 'start' });
    }

    function filterDepartments(id) {
        organizationState.departments.filterId = String(id || '');
        organizationState.departments.page = 0;
        byId('department-branch-filter').value = organizationState.departments.filterId;
        location.hash = 'departments';
        loadDepartments(0);
        byId('departments').scrollIntoView({ behavior: 'smooth', block: 'start' });
    }

    async function showDetails(type, item) {
        const collection = type === 'organization' ? 'organizations' : type === 'branch' ? 'branches' : 'departments';
        try {
            const detail = await StoreApi.request(`/${collection}/${item.id}`);
            if (!detail || detail.id !== item.id) throw new Error(`Invalid ${type} detail response`);
            item = detail;
        } catch (error) {
            logFailure(`${type} details`, error);
            notice('organization-notice', 'organization.detailsFailed');
            return;
        }
        const fields = {
            organization: [['organization.id', item.id], ['organization.name', item.name], ['organization.registrationNumber', item.registrationNumber], ['organization.email', item.email], ['organization.website', item.website], ['organization.establishmentDate', item.establishmentDate], ['organization.status', item.status]],
            branch: [['organization.id', item.id], ['organization.name', item.name], ['organization.branchCode', item.branchCode], ['organization.parentOrganization', item.organizationName], ['organization.phoneNumber', item.phoneNumber], ['organization.email', item.email], ['organization.website', item.website], ['organization.openingDate', item.openingDate], ['organization.address', item.address], ['organization.status', item.status]],
            department: [['organization.id', item.id], ['organization.name', item.name], ['organization.departmentCode', item.code], ['organization.parentBranch', item.branchName], ['organization.description', item.description], ['organization.status', item.status]]
        }[type];
        const list = byId('details-list');
        const fragment = document.createDocumentFragment();
        fields.forEach(([key, value]) => {
            const dt = document.createElement('dt');
            setText(dt, key);
            const dd = document.createElement('dd');
            if (key === 'organization.status' && value) {
                const label = statusLabel(value, type);
                if (label.key) setText(dd, label.key);
                else dd.append(bdi(value));
            } else dd.append(bdi(value));
            fragment.append(dt, dd);
        });
        list.replaceChildren(fragment);
        byId('details-title').textContent = StoreI18n.t(`organization.${type}Details`);
        byId('details-title').dataset.i18n = `organization.${type}Details`;
        byId('details-dialog').showModal();
    }

    function fillForm(prefix, values) {
        Object.entries(values).forEach(([field, value]) => {
            byId(`${prefix}-${field}`).value = value == null ? '' : String(value);
        });
    }

    function clearNoticeForDialog(id) {
        notice(id, null);
    }

    function openOrganizationForm(item = null) {
        organizationState.editOrganization = item;
        byId('organization-form').reset();
        clearNoticeForDialog('organization-dialog-notice');
        fillForm('organization', {
            name: item?.name,
            registration: item?.registrationNumber,
            email: item?.email,
            website: item?.website,
            'establishment-date': item?.establishmentDate
        });
        setText(byId('organization-dialog-title'), item ? 'organization.editOrganization' : 'organization.createOrganization');
        byId('organization-dialog').showModal();
        byId('organization-name').focus();
    }

    async function openBranchForm(item = null) {
        try {
            const organizations = await loadOrganizationsForSelect();
            if (!organizations.length) return notice('branches-notice', 'organization.noParentOrganizations');
            organizationState.editBranch = item;
            byId('branch-form').reset();
            clearNoticeForDialog('branch-dialog-notice');
            setSelectOptions(byId('branch-organization'), organizations, item?.organizationId || Number(organizationState.branches.filterId) || null, 'organization.selectOrganization');
            fillForm('branch', {
                name: item?.name,
                code: item?.branchCode,
                phone: item?.phoneNumber,
                email: item?.email,
                website: item?.website,
                'opening-date': item?.openingDate,
                address: item?.address
            });
            setText(byId('branch-dialog-title'), item ? 'organization.editBranch' : 'organization.createBranch');
            byId('branch-dialog').showModal();
            byId('branch-name').focus();
        } catch (error) {
            logFailure('branch parent options', error);
            notice('branches-notice', 'organization.parentOptionsFailed');
        }
    }

    async function openDepartmentForm(item = null) {
        try {
            const branches = await loadBranchesForSelect();
            if (!branches.length) return notice('departments-notice', 'organization.noParentBranches');
            organizationState.editDepartment = item;
            byId('department-form').reset();
            clearNoticeForDialog('department-dialog-notice');
            setSelectOptions(byId('department-branch'), branches, item?.branchId || Number(organizationState.departments.filterId) || null, 'organization.selectBranch');
            fillForm('department', { name: item?.name, code: item?.code, description: item?.description });
            setText(byId('department-dialog-title'), item ? 'organization.editDepartment' : 'organization.createDepartment');
            byId('department-dialog').showModal();
            byId('department-name').focus();
        } catch (error) {
            logFailure('department parent options', error);
            notice('departments-notice', 'organization.parentOptionsFailed');
        }
    }

    async function loadEmployees(department) {
        organizationState.selectedDepartment = department;
        organizationState.requestIds.employees += 1;
        const requestId = organizationState.requestIds.employees;
        setText(byId('membership-owner'), 'organization.employeesForDepartment', { name: department.name });
        byId('membership-user-id').disabled = true;
        byId('add-member').disabled = true;
        setBusy('employees-wrap', true);
        notice('membership-notice', null);
        emptyRow(byId('employee-rows'), 3, 'common.loading');
        location.hash = 'department-membership';
        byId('department-membership').scrollIntoView({ behavior: 'smooth', block: 'start' });
        try {
            const result = validEmployees(await StoreApi.request(`/departments/${department.id}/employees`));
            if (requestId !== organizationState.requestIds.employees || organizationState.selectedDepartment?.id !== department.id) return false;
            organizationState.employees = result;
            renderEmployees();
            byId('membership-user-id').disabled = false;
            byId('add-member').disabled = false;
            return true;
        } catch (error) {
            if (requestId !== organizationState.requestIds.employees) return false;
            logFailure('department employees', error);
            notice('membership-notice', 'organization.loadEmployeesFailed');
            emptyRow(byId('employee-rows'), 3, 'organization.loadFailed');
            return false;
        } finally {
            if (requestId === organizationState.requestIds.employees) setBusy('employees-wrap', false);
        }
    }

    function renderEmployees() {
        const body = byId('employee-rows');
        if (!organizationState.employees.length) return emptyRow(body, 3, 'organization.noEmployees');
        const fragment = document.createDocumentFragment();
        organizationState.employees.forEach(employee => {
            const row = document.createElement('tr');
            cell(row, formatNumber(employee.id));
            cell(row, employee.username);
            const actions = document.createElement('td');
            actions.className = 'organization-actions';
            actions.append(actionButton('organization.removeEmployee', () => removeEmployee(employee), 'app-button--danger'));
            row.append(actions);
            fragment.append(row);
        });
        body.replaceChildren(fragment);
    }

    async function withMutation(key, button, action, successKey, refresh) {
        if (organizationState.pending.has(key)) return;
        organizationState.pending.add(key);
        const label = button.textContent;
        button.disabled = true;
        button.setAttribute('aria-busy', 'true');
        try {
            await action();
        } catch (error) {
            logFailure(key, error);
            notice('organization-notice', 'organization.mutationFailed');
            return;
        } finally {
            button.removeAttribute('aria-busy');
            button.disabled = false;
            if (!button.dataset.i18n) button.textContent = label;
            organizationState.pending.delete(key);
        }
        const type = key.startsWith('organization-') ? 'organization' : key.startsWith('branch-') ? 'branch' : null;
        if (type) {
            invalidateParentOptions(type);
            await loadFilterOptions();
        }
        const refreshed = await refresh();
        if (refreshed) notice('organization-notice', successKey, 'success');
        else notice('organization-notice', 'organization.mutationRefreshFailed');
    }

    async function changeStatus(type, item, button) {
        const singular = type;
        const isActive = item.status === 'ACTIVE';
        const path = `/${type === 'organization' ? 'organizations' : type === 'branch' ? 'branches' : 'departments'}/${item.id}/${isActive ? 'deactivate' : 'activate'}`;
        await withMutation(`${type}-status:${item.id}`, button, () => StoreApi.request(path, { method: 'POST' }), isActive ? `organization.${singular}Deactivated` : `organization.${singular}Activated`, () => refreshList(type));
    }

    function refreshList(type) {
        if (type === 'organization') return loadOrganizations(organizationState.organizations.page);
        if (type === 'branch') return loadBranches(organizationState.branches.page);
        return loadDepartments(organizationState.departments.page);
    }

    function invalidateParentOptions(type) {
        if (type === 'organization') organizationState.parentOrganizations = null;
        if (type === 'branch') organizationState.parentBranches = null;
    }

    async function deleteRecord(type, item, button) {
        const titleKey = `organization.confirmDelete${type[0].toUpperCase()}${type.slice(1)}`;
        const confirmMessage = StoreI18n.t(titleKey, { name: item.name });
        if (!window.confirm(confirmMessage)) return;
        const collection = type === 'organization' ? 'organizations' : type === 'branch' ? 'branches' : 'departments';
        await withMutation(`${type}-delete:${item.id}`, button, () => StoreApi.request(`/${collection}/${item.id}`, { method: 'DELETE' }), `organization.${type}Deleted`, () => refreshList(type));
    }

    function submitForm(buttonId, noticeId, key, action, closeId, successKey, refresh) {
        const button = byId(buttonId);
        const operationKey = `save:${key}`;
        if (organizationState.pending.has(operationKey)) return Promise.resolve(false);
        organizationState.pending.add(operationKey);
        const oldText = button.textContent;
        button.disabled = true;
        button.setAttribute('aria-busy', 'true');
        return action().then(async () => {
            byId(closeId).close();
            invalidateParentOptions(key);
            if (key === 'organization' || key === 'branch') await loadFilterOptions();
            const refreshed = await refresh();
            notice('organization-notice', refreshed ? successKey : 'organization.mutationRefreshFailed', refreshed ? 'success' : 'error');
            return true;
        }).catch(error => {
            logFailure(key, error);
            notice(noticeId, 'organization.mutationFailed');
            return false;
        }).finally(() => {
            organizationState.pending.delete(operationKey);
            button.removeAttribute('aria-busy');
            button.disabled = false;
            if (!button.dataset.i18n) button.textContent = oldText;
        });
    }

    byId('organization-form').addEventListener('submit', event => {
        event.preventDefault();
        const item = organizationState.editOrganization;
        const request = {
            name: byId('organization-name').value.trim(),
            registrationNumber: byId('organization-registration').value.trim(),
            email: byId('organization-email').value.trim(),
            website: byId('organization-website').value.trim() || null,
            establishmentDate: byId('organization-establishment-date').value || null
        };
        const path = item ? `/organizations/${item.id}` : '/organizations';
        const method = item ? 'PUT' : 'POST';
        submitForm('save-organization', 'organization-dialog-notice', 'organization', () => StoreApi.request(path, { method, body: JSON.stringify(request) }), 'organization-dialog', item ? 'organization.organizationUpdated' : 'organization.organizationCreated', () => loadOrganizations(item ? organizationState.organizations.page : 0));
    });

    byId('branch-form').addEventListener('submit', event => {
        event.preventDefault();
        const item = organizationState.editBranch;
        const request = {
            organizationId: Number(byId('branch-organization').value),
            name: byId('branch-name').value.trim(),
            branchCode: byId('branch-code').value.trim(),
            phoneNumber: byId('branch-phone').value.trim() || null,
            email: byId('branch-email').value.trim(),
            website: byId('branch-website').value.trim() || null,
            openingDate: byId('branch-opening-date').value || null,
            address: byId('branch-address').value.trim()
        };
        const path = item ? `/branches/${item.id}` : '/branches';
        const method = item ? 'PUT' : 'POST';
        submitForm('save-branch', 'branch-dialog-notice', 'branch', () => StoreApi.request(path, { method, body: JSON.stringify(request) }), 'branch-dialog', item ? 'organization.branchUpdated' : 'organization.branchCreated', () => loadBranches(item ? organizationState.branches.page : 0));
    });

    byId('department-form').addEventListener('submit', event => {
        event.preventDefault();
        const item = organizationState.editDepartment;
        const request = {
            branchId: Number(byId('department-branch').value),
            name: byId('department-name').value.trim(),
            code: byId('department-code').value.trim(),
            description: byId('department-description').value.trim() || null
        };
        const path = item ? `/departments/${item.id}` : '/departments';
        const method = item ? 'PUT' : 'POST';
        submitForm('save-department', 'department-dialog-notice', 'department', () => StoreApi.request(path, { method, body: JSON.stringify(request) }), 'department-dialog', item ? 'organization.departmentUpdated' : 'organization.departmentCreated', () => loadDepartments(item ? organizationState.departments.page : 0));
    });

    byId('membership-form').addEventListener('submit', event => {
        event.preventDefault();
        const department = organizationState.selectedDepartment;
        const userId = Number(byId('membership-user-id').value);
        if (!department || !Number.isSafeInteger(userId) || userId <= 0) return;
        const button = byId('add-member');
        const key = `membership-add:${department.id}:${userId}`;
        if (organizationState.pending.has(key)) return;
        organizationState.pending.add(key);
        button.disabled = true;
        button.setAttribute('aria-busy', 'true');
        StoreApi.request(`/departments/${department.id}/employees/${userId}`, { method: 'PUT' }).then(async () => {
            byId('membership-form').reset();
            if (organizationState.selectedDepartment?.id !== department.id) {
                notice('organization-notice', 'organization.employeeAdded', 'success');
                return;
            }
            const refreshed = await loadEmployees(department);
            notice('membership-notice', refreshed ? 'organization.employeeAdded' : 'organization.employeeAddedRefreshFailed', refreshed ? 'success' : 'error');
        }).catch(error => {
            logFailure('employee membership add', error);
            notice(organizationState.selectedDepartment?.id === department.id ? 'membership-notice' : 'organization-notice', 'organization.mutationFailed');
        }).finally(() => {
            organizationState.pending.delete(key);
            button.removeAttribute('aria-busy');
            button.disabled = !organizationState.selectedDepartment;
        });
    });

    async function removeEmployee(employee) {
        const department = organizationState.selectedDepartment;
        if (!department || !window.confirm(StoreI18n.t('organization.confirmRemoveEmployee', { username: employee.username }))) return;
        const key = `membership-remove:${department.id}:${employee.id}`;
        if (organizationState.pending.has(key)) return;
        organizationState.pending.add(key);
        try {
            await StoreApi.request(`/departments/${department.id}/employees/${employee.id}`, { method: 'DELETE' });
        } catch (error) {
            logFailure('employee membership removal', error);
            notice(organizationState.selectedDepartment?.id === department.id ? 'membership-notice' : 'organization-notice', 'organization.mutationFailed');
            organizationState.pending.delete(key);
            return;
        }
        organizationState.pending.delete(key);
        if (organizationState.selectedDepartment?.id !== department.id) {
            notice('organization-notice', 'organization.employeeRemoved', 'success');
            return;
        }
        const refreshed = await loadEmployees(department);
        notice('membership-notice', refreshed ? 'organization.employeeRemoved' : 'organization.employeeRemovedRefreshFailed', refreshed ? 'success' : 'error');
    }

    function updateNavigation() {
        const hash = location.hash && ['#organizations', '#branches', '#departments', '#department-membership'].includes(location.hash) ? location.hash : '#organizations';
        document.querySelectorAll('.app-sidebar [aria-current="page"]').forEach(link => link.removeAttribute('aria-current'));
        document.querySelectorAll('.app-sidebar a[href*="organization.jsp"]').forEach(link => {
            const targetHash = link.hash === '#department-membership' ? '#departments' : link.hash;
            link.toggleAttribute('aria-current', targetHash === hash || (hash === '#department-membership' && targetHash === '#departments'));
            if (link.hasAttribute('aria-current')) link.setAttribute('aria-current', 'page');
        });
    }

    document.querySelectorAll('[data-dialog-close]').forEach(button => button.addEventListener('click', () => button.closest('dialog').close()));
    byId('create-organization').addEventListener('click', () => openOrganizationForm());
    byId('create-branch').addEventListener('click', () => openBranchForm());
    byId('create-department').addEventListener('click', () => openDepartmentForm());
    byId('refresh-organizations').addEventListener('click', () => loadOrganizations());
    byId('refresh-branches').addEventListener('click', () => loadBranches(organizationState.branches.page));
    byId('refresh-departments').addEventListener('click', () => loadDepartments(organizationState.departments.page));
    byId('branch-organization-filter').addEventListener('change', event => {
        organizationState.branches.filterId = event.target.value;
        organizationState.branches.page = 0;
        loadBranches(0);
    });
    byId('department-branch-filter').addEventListener('change', event => {
        organizationState.departments.filterId = event.target.value;
        organizationState.departments.page = 0;
        loadDepartments(0);
    });
    byId('organization-prev').addEventListener('click', () => loadOrganizations(organizationState.organizations.page - 1));
    byId('organization-next').addEventListener('click', () => loadOrganizations(organizationState.organizations.page + 1));
    byId('branch-prev').addEventListener('click', () => loadBranches(organizationState.branches.page - 1));
    byId('branch-next').addEventListener('click', () => loadBranches(organizationState.branches.page + 1));
    byId('department-prev').addEventListener('click', () => loadDepartments(organizationState.departments.page - 1));
    byId('department-next').addEventListener('click', () => loadDepartments(organizationState.departments.page + 1));
    window.addEventListener('hashchange', updateNavigation);
    document.addEventListener('languagechange', () => {
        renderOrganizations();
        renderBranches();
        renderDepartments();
        renderEmployees();
        pageSummary(organizationState.organizations, 'organization-page-summary', 'organization-prev', 'organization-next');
        pageSummary(organizationState.branches, 'branch-page-summary', 'branch-prev', 'branch-next', Boolean(organizationState.branches.filteredItems));
        pageSummary(organizationState.departments, 'department-page-summary', 'department-prev', 'department-next', Boolean(organizationState.departments.filteredItems));
        updateNavigation();
    });
    document.addEventListener('DOMContentLoaded', () => {
        const today = new Date();
        byId('organization-establishment-date').max = [today.getFullYear(), String(today.getMonth() + 1).padStart(2, '0'), String(today.getDate()).padStart(2, '0')].join('-');
        updateNavigation();
        loadOrganizations(0);
        loadBranches(0);
        loadDepartments(0);
        loadFilterOptions();
    });
</script>
</body>
</html>
