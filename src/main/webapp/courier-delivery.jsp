<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title data-i18n="courier.pageTitle">Courier &amp; Delivery Management</title>
    <%@ include file="/WEB-INF/fragments/app-head.jspf" %>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/courier.css">
</head>
<body class="app-shell courier-page">
<a class="skip-link" href="#main-content" data-i18n="common.skipToMain">Skip to main content</a>
<%@ include file="/WEB-INF/fragments/app-header.jspf" %>
<div class="app-layout">
    <%@ include file="/WEB-INF/fragments/app-sidebar.jspf" %>
    <main class="app-main" id="main-content">
        <div class="page-heading">
            <div><p class="breadcrumbs" data-i18n="nav.operations">Operations</p><h2 data-i18n="courier.pageTitle">Courier &amp; Delivery Management</h2></div>
        </div>
    <div id="message" class="app-alert message" role="status" aria-live="polite"></div>

    <section class="app-panel" aria-labelledby="couriers-heading">
        <h2 id="couriers-heading" data-i18n="courier.couriers">Couriers</h2>
        <form id="courier-form" class="app-form courier-form">
            <input id="courier-id" type="hidden">
            <label><span data-i18n="courier.name">Name</span> <input id="courier-name" maxlength="50" required></label>
            <label><span data-i18n="courier.phone">Phone</span> <input id="courier-phone" dir="ltr" maxlength="15" required></label>
            <label><span data-i18n="courier.email">Email</span> <input id="courier-email" dir="ltr" type="email" maxlength="254"></label>
            <label><span data-i18n="courier.vehicleType">Vehicle type</span> <input id="courier-vehicle" maxlength="200" required></label>
            <button id="courier-submit" class="app-button" type="submit" data-i18n="courier.create">Create courier</button>
            <button id="courier-cancel" class="secondary app-button app-button--secondary" type="button" hidden data-i18n="courier.cancelEdit">Cancel edit</button>
        </form>
        <div class="table-wrap app-table-wrap">
            <table class="app-table">
                <thead><tr><th data-i18n="courier.name">Name</th><th data-i18n="courier.phone">Phone</th><th data-i18n="courier.email">Email</th><th data-i18n="courier.vehicleType">Vehicle</th><th data-i18n="courier.actions">Actions</th></tr></thead>
                <tbody id="courier-rows"></tbody>
            </table>
        </div>
        <div class="pagination app-pagination">
            <span id="courier-page-label"></span>
            <button id="courier-prev" class="secondary app-button app-button--secondary" type="button" data-i18n="courier.previous">Previous</button>
            <button id="courier-next" class="secondary app-button app-button--secondary" type="button" data-i18n="courier.next">Next</button>
        </div>
    </section>

    <section class="app-panel" aria-labelledby="deliveries-heading">
        <h2 id="deliveries-heading" data-i18n="courier.deliveries">Deliveries</h2>
        <form id="delivery-form" class="app-form courier-form">
            <input id="delivery-id" type="hidden">
            <label><span data-i18n="courier.address">Address</span> <input id="delivery-address" maxlength="300" required></label>
            <label><span data-i18n="courier.trackingNumber">Tracking number</span> <input id="delivery-tracking" dir="ltr" maxlength="60" required></label>
            <label><span data-i18n="courier.deliveryNote">Delivery note</span> <input id="delivery-note" maxlength="500"></label>
            <label><span data-i18n="courier.courier">Courier</span>
                <select id="delivery-courier"><option value="" data-i18n="courier.unassigned">Unassigned</option></select>
            </label>
            <button id="delivery-submit" class="app-button" type="submit" data-i18n="courier.deliveryCreate">Create delivery</button>
            <button id="delivery-cancel" class="secondary app-button app-button--secondary" type="button" hidden data-i18n="courier.cancelEdit">Cancel edit</button>
        </form>
        <div class="toolbar app-toolbar">
            <label><span data-i18n="courier.filterByCourier">Filter by courier</span>
                <select id="courier-filter"><option value="" data-i18n="courier.allCouriers">All couriers</option></select>
            </label>
        </div>
        <div class="table-wrap app-table-wrap">
            <table class="app-table">
                <thead><tr><th data-i18n="courier.tracking">Tracking</th><th data-i18n="courier.address">Address</th><th data-i18n="courier.courier">Courier</th><th data-i18n="courier.status">Status</th><th data-i18n="courier.sentAt">Sent</th><th data-i18n="courier.deliveredAt">Delivered</th><th data-i18n="courier.actions">Actions</th></tr></thead>
                <tbody id="delivery-rows"></tbody>
            </table>
        </div>
        <div class="pagination app-pagination">
            <span id="delivery-page-label"></span>
            <button id="delivery-prev" class="secondary app-button app-button--secondary" type="button" data-i18n="courier.previous">Previous</button>
            <button id="delivery-next" class="secondary app-button app-button--secondary" type="button" data-i18n="courier.next">Next</button>
        </div>
    </section>
    </main>
</div>
<script>
    const apiBase = '<%= request.getContextPath() %>/api/v1';
    const pageSize = 10;
    const state = { courierPage: 0, courierPages: 0, deliveryPage: 0, deliveryPages: 0, couriers: [] };
    const byId = id => document.getElementById(id);
    const localDevelopment = ['localhost', '127.0.0.1', '::1', '[::1]'].includes(location.hostname);
    const numberFormat = () => new Intl.NumberFormat(StoreI18n.locale);
    const dateFormat = () => new Intl.DateTimeFormat(StoreI18n.locale, { dateStyle: 'short', timeStyle: 'short' });

    function activeNavigation() {
        document.querySelectorAll('.app-sidebar [aria-current="page"]').forEach(link => link.removeAttribute('aria-current'));
        const link = Array.from(document.querySelectorAll('.app-sidebar a')).find(item => new URL(item.href, document.baseURI).pathname === location.pathname);
        link?.setAttribute('aria-current', 'page');
    }

    function setTranslation(element, key, params) {
        element.dataset.i18n = key;
        if (params) element.dataset.i18nParams = JSON.stringify(params);
        else delete element.dataset.i18nParams;
        element.textContent = StoreI18n.t(key, params);
    }

    function showMessage(key, type = 'success', params) {
        const element = byId('message');
        setTranslation(element, key, params);
        element.className = `message ${type}`;
    }

    async function api(path, options = {}) {
        try {
            const response = await fetch(`${apiBase}${path}`, {
                ...options,
                headers: { ...(options.body ? { 'Content-Type': 'application/json' } : {}), ...options.headers }
            });
            if (response.status === 204) return null;
            const body = await response.json().catch(() => null);
            if (!response.ok || body?.success === false) throw new Error('Request failed.');
            return body && Object.hasOwn(body, 'success') ? body.data : body;
        } catch (error) {
            if (localDevelopment) console.error('Courier and delivery request failed.', error);
            throw new Error('common.requestFailed');
        }
    }

    function cell(row, value, className) {
        const element = document.createElement('td');
        const content = document.createElement('bdi');
        content.dir = 'auto';
        content.textContent = value ?? '';
        element.append(content);
        if (className) element.className = `app-button ${className}`;
        row.append(element);
        return element;
    }

    function translatedCell(row, key, className) {
        const element = cell(row, '', className);
        setTranslation(element.firstElementChild, key);
        return element;
    }

    function button(key, action, className = 'secondary') {
        const element = document.createElement('button');
        element.type = 'button';
        element.className = `app-button ${className}`;
        setTranslation(element, key);
        element.addEventListener('click', action);
        return element;
    }

    function pageControls(prefix, page, pages, load) {
        const label = byId(`${prefix}-page-label`);
        setTranslation(label, pages ? 'courier.pageOf' : 'courier.noResults', pages ? {
            current: numberFormat().format(page + 1), total: numberFormat().format(pages)
        } : undefined);
        byId(`${prefix}-prev`).disabled = page <= 0;
        byId(`${prefix}-next`).disabled = page + 1 >= pages;
        byId(`${prefix}-prev`).onclick = () => { if (page > 0) load(page - 1); };
        byId(`${prefix}-next`).onclick = () => { if (page + 1 < pages) load(page + 1); };
    }

    async function loadCouriers(page = state.courierPage) {
        const result = await api(`/couriers/page?page=${page}&size=${pageSize}`);
        state.courierPage = result.page;
        state.courierPages = result.totalPages;
        state.couriers = await api('/couriers');
        const rows = byId('courier-rows');
        rows.replaceChildren();
        if (!result.content.length) {
            const row = document.createElement('tr');
            translatedCell(row, 'courier.emptyCouriers').colSpan = 5;
            rows.append(row);
        }
        result.content.forEach(courier => {
            const row = document.createElement('tr');
            cell(row, courier.name);
            cell(row, courier.phone);
            cell(row, courier.email);
            cell(row, courier.vehicleType);
            const actions = document.createElement('td');
            actions.className = 'actions';
            actions.append(button('courier.edit', () => editCourier(courier)));
            actions.append(button('courier.delete', () => deleteCourier(courier), 'danger'));
            row.append(actions);
            rows.append(row);
        });
        fillCourierOptions();
        pageControls('courier', result.page, result.totalPages, loadCouriers);
    }

    function fillCourierOptions() {
        const filter = byId('courier-filter');
        const selected = filter.value;
        const all = new Option(StoreI18n.t('courier.allCouriers'), '');
        all.dataset.i18n = 'courier.allCouriers';
        filter.replaceChildren(all);
        const assignment = byId('delivery-courier');
        const assigned = assignment.value;
        const unassigned = new Option(StoreI18n.t('courier.unassigned'), '');
        unassigned.dataset.i18n = 'courier.unassigned';
        assignment.replaceChildren(unassigned);
        state.couriers.forEach(courier => {
            const label = `${courier.name} (#${numberFormat().format(courier.id)})`;
            filter.add(new Option(label, courier.id));
            assignment.add(new Option(label, courier.id));
        });
        filter.value = selected;
        assignment.value = assigned;
    }

    function deliveryDates() {
        document.querySelectorAll('[data-date-value]').forEach(element => {
            const date = new Date(element.dataset.dateValue);
            element.textContent = Number.isNaN(date.valueOf()) ? element.dataset.dateValue : dateFormat().format(date);
        });
    }

    async function loadDeliveries(page = state.deliveryPage) {
        const courierId = byId('courier-filter').value;
        const query = new URLSearchParams({ page, size: pageSize });
        if (courierId) query.set('courierId', courierId);
        const result = await api(`/deliveries/page?${query}`);
        state.deliveryPage = result.page;
        state.deliveryPages = result.totalPages;
        const rows = byId('delivery-rows');
        rows.replaceChildren();
        if (!result.content.length) {
            const row = document.createElement('tr');
            translatedCell(row, 'courier.emptyDeliveries').colSpan = 7;
            rows.append(row);
        }
        result.content.forEach(delivery => {
            const row = document.createElement('tr');
            cell(row, delivery.trackingNumber);
            cell(row, delivery.address);
            if (delivery.courierName) cell(row, delivery.courierName);
            else translatedCell(row, 'courier.unassigned');
            if (StoreI18n.has(`delivery.status.${delivery.status}`)) translatedCell(row, `delivery.status.${delivery.status}`, 'status');
            else cell(row, delivery.status, 'status');
            [delivery.sendDate, delivery.receiveDate].forEach(value => {
                const dateCell = cell(row, '');
                if (value) {
                    dateCell.firstElementChild.dataset.dateValue = value;
                    dateCell.firstElementChild.dir = 'auto';
                }
            });
            const actions = document.createElement('td');
            actions.className = 'actions';
            if (delivery.status === 'PREPARING') {
                actions.append(button('courier.edit', () => editDelivery(delivery)));
                actions.append(button('courier.send', () => changeDeliveryStatus(delivery.id, 'send')));
                if (!delivery.orderId) actions.append(button('courier.delete', () => deleteDelivery(delivery), 'danger'));
            }
            if (delivery.status === 'SENT') actions.append(button('courier.confirmDelivery', () => changeDeliveryStatus(delivery.id, 'confirm')));
            row.append(actions);
            rows.append(row);
        });
        deliveryDates();
        pageControls('delivery', result.page, result.totalPages, loadDeliveries);
    }

    function editCourier(courier) {
        byId('courier-id').value = courier.id;
        byId('courier-name').value = courier.name;
        byId('courier-phone').value = courier.phone;
        byId('courier-email').value = courier.email || '';
        byId('courier-vehicle').value = courier.vehicleType;
        setTranslation(byId('courier-submit'), 'courier.save');
        byId('courier-cancel').hidden = false;
        byId('courier-name').focus();
    }

    function resetCourierForm() {
        byId('courier-form').reset();
        byId('courier-id').value = '';
        setTranslation(byId('courier-submit'), 'courier.create');
        byId('courier-cancel').hidden = true;
    }

    function editDelivery(delivery) {
        byId('delivery-id').value = delivery.id;
        byId('delivery-address').value = delivery.address;
        byId('delivery-tracking').value = delivery.trackingNumber;
        byId('delivery-note').value = delivery.deliveryNote || '';
        byId('delivery-courier').value = delivery.courierId || '';
        setTranslation(byId('delivery-submit'), 'courier.deliverySave');
        byId('delivery-cancel').hidden = false;
        byId('delivery-address').focus();
    }

    function resetDeliveryForm() {
        byId('delivery-form').reset();
        byId('delivery-id').value = '';
        setTranslation(byId('delivery-submit'), 'courier.deliveryCreate');
        byId('delivery-cancel').hidden = true;
    }

    async function saveForm(event, kind) {
        event.preventDefault();
        const courierForm = kind === 'courier';
        const id = byId(`${kind}-id`).value;
        const request = courierForm ? {
            name: byId('courier-name').value.trim(), phone: byId('courier-phone').value.trim(),
            email: byId('courier-email').value.trim() || null, vehicleType: byId('courier-vehicle').value.trim()
        } : {
            address: byId('delivery-address').value.trim(), trackingNumber: byId('delivery-tracking').value.trim(),
            deliveryNote: byId('delivery-note').value.trim() || null,
            courierId: byId('delivery-courier').value ? Number(byId('delivery-courier').value) : null
        };
        try {
            await api(courierForm ? (id ? `/couriers/${id}` : '/couriers') : (id ? `/deliveries/${id}` : '/deliveries'), {
                method: id ? 'PUT' : 'POST', body: JSON.stringify(request)
            });
            if (courierForm) {
                resetCourierForm();
                await loadCouriers(id ? state.courierPage : 0);
            } else {
                resetDeliveryForm();
                await loadDeliveries(id ? state.deliveryPage : 0);
            }
            showMessage(courierForm ? (id ? 'courier.updated' : 'courier.created') : (id ? 'courier.deliveryUpdated' : 'courier.deliveryCreated'));
        } catch (_) { showMessage('common.requestFailed', 'error'); }
    }

    async function deleteCourier(courier) {
        if (!confirm(StoreI18n.t('courier.confirmDeleteCourier', { name: courier.name }))) return;
        try {
            await api(`/couriers/${courier.id}`, { method: 'DELETE' });
            await loadCouriers(state.courierPage);
            showMessage('courier.deleted');
        } catch (_) { showMessage('common.requestFailed', 'error'); }
    }

    async function deleteDelivery(delivery) {
        if (!confirm(StoreI18n.t('courier.confirmDeleteDelivery', { trackingNumber: delivery.trackingNumber }))) return;
        try {
            await api(`/deliveries/${delivery.id}`, { method: 'DELETE' });
            await loadDeliveries(state.deliveryPage);
            showMessage('courier.deliveryDeleted');
        } catch (_) { showMessage('common.requestFailed', 'error'); }
    }

    async function changeDeliveryStatus(id, action) {
        try {
            await api(`/deliveries/${id}/${action}`, { method: 'POST' });
            await loadDeliveries(state.deliveryPage);
            showMessage(action === 'send' ? 'courier.sent' : 'courier.confirmed');
        } catch (_) { showMessage('common.requestFailed', 'error'); }
    }

    byId('courier-form').addEventListener('submit', event => saveForm(event, 'courier'));
    byId('delivery-form').addEventListener('submit', event => saveForm(event, 'delivery'));
    byId('courier-cancel').addEventListener('click', resetCourierForm);
    byId('delivery-cancel').addEventListener('click', resetDeliveryForm);
    byId('courier-filter').addEventListener('change', () => loadDeliveries(0).catch(() => showMessage('common.requestFailed', 'error')));
    document.addEventListener('languagechange', () => {
        deliveryDates();
        fillCourierOptions();
        pageControls('courier', state.courierPage, state.courierPages, loadCouriers);
        pageControls('delivery', state.deliveryPage, state.deliveryPages, loadDeliveries);
    });
    document.addEventListener('DOMContentLoaded', () => {
        activeNavigation();
        Promise.all([loadCouriers(0), loadDeliveries(0)]).catch(() => showMessage('common.requestFailed', 'error'));
    });
</script>
</body>
</html>
