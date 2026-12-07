<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Courier &amp; Delivery Management</title>
    <style>
        :root { color-scheme: light; font-family: system-ui, sans-serif; color: #172033; background: #f4f6fa; }
        body { margin: 0; }
        header { padding: 1.5rem max(1rem, calc((100vw - 1200px) / 2)); background: #172033; color: white; }
        header h1 { margin: 0; font-size: 1.5rem; }
        main { max-width: 1200px; margin: 1.5rem auto; padding: 0 1rem 2rem; }
        section { background: white; border: 1px solid #dfe4ee; border-radius: .75rem; padding: 1.25rem; margin-bottom: 1.25rem; }
        h2 { margin: 0 0 1rem; font-size: 1.2rem; }
        form, .toolbar, .pagination, .actions { display: flex; flex-wrap: wrap; gap: .65rem; align-items: end; }
        form { margin-bottom: 1rem; }
        label { display: grid; gap: .25rem; font-size: .85rem; }
        input, select { min-width: 9rem; padding: .55rem; border: 1px solid #c8d0df; border-radius: .35rem; font: inherit; }
        button { padding: .55rem .8rem; border: 0; border-radius: .35rem; background: #2457c5; color: white; font: inherit; cursor: pointer; }
        button.secondary { background: #596579; }
        button.danger { background: #a52e38; }
        button:disabled { opacity: .45; cursor: not-allowed; }
        .message { display: none; padding: .75rem 1rem; border-radius: .4rem; margin-bottom: 1rem; }
        .message.success { display: block; background: #e6f5eb; color: #176637; }
        .message.error { display: block; background: #fde9e9; color: #8d2028; }
        .table-wrap { overflow-x: auto; }
        table { width: 100%; border-collapse: collapse; }
        th, td { padding: .65rem; text-align: left; border-bottom: 1px solid #e8ebf1; vertical-align: top; }
        th { white-space: nowrap; color: #596579; font-size: .85rem; }
        .pagination { justify-content: flex-end; margin-top: .8rem; }
        .pagination span { margin-right: auto; color: #596579; }
        .status { font-weight: 650; }
        @media (max-width: 700px) { section { padding: .9rem; } input, select { min-width: 100%; } form label { width: 100%; } }
    </style>
</head>
<body>
<header><h1>Courier &amp; Delivery Management</h1></header>
<main>
    <div id="message" class="message" role="status" aria-live="polite"></div>

    <section aria-labelledby="couriers-heading">
        <h2 id="couriers-heading">Couriers</h2>
        <form id="courier-form">
            <input id="courier-id" type="hidden">
            <label>Name <input id="courier-name" maxlength="50" required></label>
            <label>Phone <input id="courier-phone" maxlength="15" required></label>
            <label>Email <input id="courier-email" type="email" maxlength="254"></label>
            <label>Vehicle type <input id="courier-vehicle" maxlength="200" required></label>
            <button id="courier-submit" type="submit">Create courier</button>
            <button id="courier-cancel" class="secondary" type="button" hidden>Cancel edit</button>
        </form>
        <div class="table-wrap">
            <table>
                <thead><tr><th>Name</th><th>Phone</th><th>Email</th><th>Vehicle</th><th>Actions</th></tr></thead>
                <tbody id="courier-rows"></tbody>
            </table>
        </div>
        <div class="pagination">
            <span id="courier-page-label"></span>
            <button id="courier-prev" class="secondary" type="button">Previous</button>
            <button id="courier-next" class="secondary" type="button">Next</button>
        </div>
    </section>

    <section aria-labelledby="deliveries-heading">
        <h2 id="deliveries-heading">Deliveries</h2>
        <form id="delivery-form">
            <input id="delivery-id" type="hidden">
            <label>Address <input id="delivery-address" maxlength="300" required></label>
            <label>Tracking number <input id="delivery-tracking" maxlength="60" required></label>
            <label>Delivery note <input id="delivery-note" maxlength="500"></label>
            <label>Courier
                <select id="delivery-courier"><option value="">Unassigned</option></select>
            </label>
            <button id="delivery-submit" type="submit">Create delivery</button>
            <button id="delivery-cancel" class="secondary" type="button" hidden>Cancel edit</button>
        </form>
        <div class="toolbar">
            <label>Filter by courier
                <select id="courier-filter"><option value="">All couriers</option></select>
            </label>
        </div>
        <div class="table-wrap">
            <table>
                <thead><tr><th>Tracking</th><th>Address</th><th>Courier</th><th>Status</th><th>Sent</th><th>Delivered</th><th>Actions</th></tr></thead>
                <tbody id="delivery-rows"></tbody>
            </table>
        </div>
        <div class="pagination">
            <span id="delivery-page-label"></span>
            <button id="delivery-prev" class="secondary" type="button">Previous</button>
            <button id="delivery-next" class="secondary" type="button">Next</button>
        </div>
    </section>
</main>
<script>
    const apiBase = '<%= request.getContextPath() %>/api/v1';
    const pageSize = 10;
    const state = { courierPage: 0, courierPages: 0, deliveryPage: 0, deliveryPages: 0, couriers: [] };
    const byId = id => document.getElementById(id);

    function showMessage(message, type = 'success') {
        const element = byId('message');
        element.textContent = message;
        element.className = `message ${type}`;
    }

    async function api(path, options = {}) {
        const response = await fetch(`${apiBase}${path}`, {
            ...options,
            headers: { ...(options.body ? { 'Content-Type': 'application/json' } : {}), ...options.headers }
        });
        if (response.status === 204) return null;
        const body = await response.json().catch(() => null);
        if (!response.ok) throw new Error(body?.message || `Request failed (${response.status})`);
        return body && Object.hasOwn(body, 'success') ? body.data : body;
    }

    function cell(row, value, className) {
        const element = document.createElement('td');
        element.textContent = value ?? '';
        if (className) element.className = className;
        row.append(element);
        return element;
    }

    function button(label, action, className = 'secondary') {
        const element = document.createElement('button');
        element.type = 'button';
        element.className = className;
        element.textContent = label;
        element.addEventListener('click', action);
        return element;
    }

    function pageControls(prefix, page, pages, load) {
        byId(`${prefix}-page-label`).textContent = pages ? `Page ${page + 1} of ${pages}` : 'No results';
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
        result.content.forEach(courier => {
            const row = document.createElement('tr');
            cell(row, courier.name);
            cell(row, courier.phone);
            cell(row, courier.email);
            cell(row, courier.vehicleType);
            const actions = document.createElement('td');
            actions.className = 'actions';
            actions.append(button('Edit', () => editCourier(courier)));
            actions.append(button('Delete', () => deleteCourier(courier), 'danger'));
            row.append(actions);
            rows.append(row);
        });
        fillCourierOptions();
        pageControls('courier', result.page, result.totalPages, loadCouriers);
    }

    function fillCourierOptions() {
        const filter = byId('courier-filter');
        const selected = filter.value;
        filter.replaceChildren(new Option('All couriers', ''));
        const assignment = byId('delivery-courier');
        const assigned = assignment.value;
        assignment.replaceChildren(new Option('Unassigned', ''));
        state.couriers.forEach(courier => {
            filter.add(new Option(`${courier.name} (#${courier.id})`, courier.id));
            assignment.add(new Option(`${courier.name} (#${courier.id})`, courier.id));
        });
        filter.value = selected;
        assignment.value = assigned;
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
        result.content.forEach(delivery => {
            const row = document.createElement('tr');
            cell(row, delivery.trackingNumber);
            cell(row, delivery.address);
            cell(row, delivery.courierName || 'Unassigned');
            cell(row, delivery.status, 'status');
            cell(row, delivery.sendDate ? new Date(delivery.sendDate).toLocaleString() : '');
            cell(row, delivery.receiveDate ? new Date(delivery.receiveDate).toLocaleString() : '');
            const actions = document.createElement('td');
            actions.className = 'actions';
            if (delivery.status === 'PREPARING') {
                actions.append(button('Edit', () => editDelivery(delivery)));
                actions.append(button('Send', () => changeDeliveryStatus(delivery.id, 'send')));
                if (!delivery.orderId) actions.append(button('Delete', () => deleteDelivery(delivery), 'danger'));
            }
            if (delivery.status === 'SENT') {
                actions.append(button('Confirm delivery', () => changeDeliveryStatus(delivery.id, 'confirm')));
            }
            row.append(actions);
            rows.append(row);
        });
        pageControls('delivery', result.page, result.totalPages, loadDeliveries);
    }

    function editCourier(courier) {
        byId('courier-id').value = courier.id;
        byId('courier-name').value = courier.name;
        byId('courier-phone').value = courier.phone;
        byId('courier-email').value = courier.email || '';
        byId('courier-vehicle').value = courier.vehicleType;
        byId('courier-submit').textContent = 'Save courier';
        byId('courier-cancel').hidden = false;
        byId('courier-name').focus();
    }

    function resetCourierForm() {
        byId('courier-form').reset();
        byId('courier-id').value = '';
        byId('courier-submit').textContent = 'Create courier';
        byId('courier-cancel').hidden = true;
    }

    function editDelivery(delivery) {
        byId('delivery-id').value = delivery.id;
        byId('delivery-address').value = delivery.address;
        byId('delivery-tracking').value = delivery.trackingNumber;
        byId('delivery-note').value = delivery.deliveryNote || '';
        byId('delivery-courier').value = delivery.courierId || '';
        byId('delivery-submit').textContent = 'Save delivery';
        byId('delivery-cancel').hidden = false;
        byId('delivery-address').focus();
    }

    function resetDeliveryForm() {
        byId('delivery-form').reset();
        byId('delivery-id').value = '';
        byId('delivery-submit').textContent = 'Create delivery';
        byId('delivery-cancel').hidden = true;
    }

    byId('courier-form').addEventListener('submit', async event => {
        event.preventDefault();
        const id = byId('courier-id').value;
        const request = {
            name: byId('courier-name').value.trim(),
            phone: byId('courier-phone').value.trim(),
            email: byId('courier-email').value.trim() || null,
            vehicleType: byId('courier-vehicle').value.trim()
        };
        try {
            await api(id ? `/couriers/${id}` : '/couriers', {
                method: id ? 'PUT' : 'POST', body: JSON.stringify(request)
            });
            resetCourierForm();
            await loadCouriers(id ? state.courierPage : 0);
            showMessage(id ? 'Courier updated.' : 'Courier created.');
        } catch (error) { showMessage(error.message, 'error'); }
    });

    byId('delivery-form').addEventListener('submit', async event => {
        event.preventDefault();
        const id = byId('delivery-id').value;
        const courierId = byId('delivery-courier').value;
        const request = {
            address: byId('delivery-address').value.trim(),
            trackingNumber: byId('delivery-tracking').value.trim(),
            deliveryNote: byId('delivery-note').value.trim() || null,
            courierId: courierId ? Number(courierId) : null
        };
        try {
            await api(id ? `/deliveries/${id}` : '/deliveries', {
                method: id ? 'PUT' : 'POST', body: JSON.stringify(request)
            });
            resetDeliveryForm();
            await loadDeliveries(id ? state.deliveryPage : 0);
            showMessage(id ? 'Delivery updated.' : 'Delivery created.');
        } catch (error) { showMessage(error.message, 'error'); }
    });

    async function deleteCourier(courier) {
        if (!confirm(`Delete courier ${courier.name}?`)) return;
        try {
            await api(`/couriers/${courier.id}`, { method: 'DELETE' });
            await loadCouriers(state.courierPage);
            showMessage('Courier deleted.');
        } catch (error) { showMessage(error.message, 'error'); }
    }

    async function deleteDelivery(delivery) {
        if (!confirm(`Delete delivery ${delivery.trackingNumber}?`)) return;
        try {
            await api(`/deliveries/${delivery.id}`, { method: 'DELETE' });
            await loadDeliveries(state.deliveryPage);
            showMessage('Delivery deleted.');
        } catch (error) { showMessage(error.message, 'error'); }
    }

    async function changeDeliveryStatus(id, action) {
        try {
            await api(`/deliveries/${id}/${action}`, { method: 'POST' });
            await loadDeliveries(state.deliveryPage);
            showMessage(action === 'send' ? 'Delivery sent.' : 'Delivery confirmed.');
        } catch (error) { showMessage(error.message, 'error'); }
    }

    byId('courier-cancel').addEventListener('click', resetCourierForm);
    byId('delivery-cancel').addEventListener('click', resetDeliveryForm);
    byId('courier-filter').addEventListener('change', () => loadDeliveries(0).catch(error => showMessage(error.message, 'error')));
    Promise.all([loadCouriers(0), loadDeliveries(0)])
        .catch(error => showMessage(error.message, 'error'));
</script>
</body>
</html>
