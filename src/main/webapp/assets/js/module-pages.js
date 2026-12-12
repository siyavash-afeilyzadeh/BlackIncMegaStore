/* Shared CRUD presentation for catalog, inventory, and finance master data. */
(function (global) {
    'use strict';

    const pageConfigs = {
        catalog: [
            { key: 'categories', base: '/products/categories', page: '/products/categories/page', fields: [
                { key: 'title', type: 'text', required: true, max: 30 },
                { key: 'description', type: 'textarea', max: 200 },
                { key: 'isActive', response: 'active', property: 'isActive', type: 'checkbox' },
                { key: 'parentId', type: 'select', optional: true, endpoint: '/products/categories', label: 'title', excludeSelf: true }
            ], columns: ['id', 'title', 'description', 'active', 'parentId'] },
            { key: 'products', base: '/products', page: '/products/page', filter: { key: 'categoryId', endpoint: '/products/categories', label: 'title', path: id => `/products?categoryId=${encodeURIComponent(id)}` }, fields: [
                { key: 'name', type: 'text', required: true, max: 30 },
                { key: 'price', type: 'number', required: true, min: '0.01', step: '0.01' },
                { key: 'description', type: 'textarea', max: 200 },
                { key: 'active', response: 'isActive', type: 'checkbox' },
                { key: 'categoryId', type: 'select', endpoint: '/products/categories', label: 'title' }
            ], columns: ['id', 'name', 'price', 'description', 'isActive', 'categoryTitle'] }
        ],
        inventory: [
            { key: 'inventories', base: '/inventories', page: '/inventories/page', fields: [
                { key: 'name', type: 'text', required: true, max: 60 },
                { key: 'location', type: 'text', required: true, max: 60 }
            ], columns: ['id', 'name', 'location'] },
            { key: 'inventoryItems', base: '/inventory-items', page: '/inventory-items/page', quickList: '/inventory-items/low-stock', filter: { key: 'inventoryId', endpoint: '/inventories', label: 'name', path: id => `/inventories/${encodeURIComponent(id)}/items` }, fields: [
                { key: 'inventoryId', type: 'select', endpoint: '/inventories', label: 'name', immutableOnEdit: true },
                { key: 'productId', type: 'select', endpoint: '/products', label: 'name', immutableOnEdit: true },
                { key: 'minimumQuantity', type: 'number', required: true, step: '1' },
                { key: 'batchNumber', type: 'text', required: true, max: 60 },
                { key: 'expirationDate', type: 'date', optional: true }
            ], columns: ['id', 'inventoryId', 'productName', 'quantity', 'minimumQuantity', 'batchNumber', 'expirationDate'] }
        ],
        finance: [
            { key: 'banks', base: '/banks', fields: [
                { key: 'bankName', type: 'text', required: true, max: 100 },
                { key: 'bankCode', type: 'text', required: true, max: 20 }
            ], columns: ['id', 'bankName', 'bankCode'] },
            { key: 'bankAccounts', base: '/bankaccounts', filter: { key: 'bankId', endpoint: '/banks', label: 'bankName', path: id => `/bankaccounts?bankId=${encodeURIComponent(id)}` }, fields: [
                { key: 'bankId', type: 'select', endpoint: '/banks', label: 'bankName' },
                { key: 'accountNumber', type: 'text', required: true, max: 30 },
                { key: 'ownerName', type: 'text', required: true, max: 100 }
            ], columns: ['id', 'bankId', 'bankName', 'accountNumber', 'ownerName', 'balance'] },
            { key: 'cashiers', base: '/cashiers', fields: [
                { key: 'cashierName', type: 'text', required: true, max: 100 },
                { key: 'employeeCode', type: 'text', required: true, max: 20 },
                { key: 'openingBalance', type: 'number', min: '0', step: '0.01', optional: true, createOnly: true }
            ], columns: ['id', 'cashierName', 'employeeCode', 'balance'] }
        ]
    };

    const states = new WeakMap();
    const t = (key, params) => global.StoreI18n.t(`modules.${key}`, params);
    const node = (tag, className, key) => {
        const element = document.createElement(tag);
        if (className) element.className = className;
        if (key) {
            element.dataset.i18n = `modules.${key}`;
            element.textContent = t(key);
        }
        return element;
    };
    const bdi = value => {
        const element = document.createElement('bdi');
        element.dir = 'auto';
        element.textContent = value == null ? '' : String(value);
        return element;
    };
    const safeError = error => {
        if (location.hostname === 'localhost' || location.hostname === '127.0.0.1') console.error('Module operation failed.', error);
    };
    const pageResultValid = value => value && Array.isArray(value.content)
        && Number.isInteger(value.page) && value.page >= 0
        && Number.isInteger(value.totalPages) && value.totalPages >= 0
        && Number.isInteger(value.totalElements) && value.totalElements >= 0;

    function makeButton(key, className, click) {
        const button = node('button', `app-button ${className || 'app-button--secondary'}`, key);
        button.type = 'button';
        button.addEventListener('click', () => click(button));
        return button;
    }

    function createRootUi(root, configs) {
        const state = { resources: [], busy: new Set(), pending: new Set() };
        states.set(root, state);
        root.replaceChildren();
        const heading = node('div', 'page-heading');
        const headingInner = document.createElement('div');
        const crumb = document.createElement('p'); crumb.className = 'breadcrumbs'; crumb.dataset.i18n = `nav.${root.dataset.pageLabel}`; crumb.textContent = global.StoreI18n.t(`nav.${root.dataset.pageLabel}`);
        const title = node('h2', null, `${root.dataset.pageLabel}Title`);
        headingInner.append(crumb, title);
        heading.append(headingInner);
        root.append(heading);
        const alert = node('p', 'app-alert module-notice');
        alert.id = 'module-notice';
        alert.setAttribute('role', 'status');
        alert.setAttribute('aria-live', 'polite');
        root.append(alert);
        configs.forEach(config => state.resources.push(createResource(root, config)));

        const formDialog = document.createElement('dialog');
        formDialog.className = 'module-dialog';
        formDialog.id = 'module-form-dialog';
        const form = document.createElement('form');
        form.id = 'module-form';
        form.method = 'dialog';
        formDialog.append(form);
        root.append(formDialog);

        const detailsDialog = document.createElement('dialog');
        detailsDialog.className = 'module-dialog';
        detailsDialog.id = 'module-details-dialog';
        root.append(detailsDialog);
        state.formDialog = formDialog;
        state.form = form;
        state.detailsDialog = detailsDialog;
        document.addEventListener('languagechange', () => state.resources.forEach(resource => renderResource(resource)));
        state.resources.forEach(resource => loadResource(resource, 0));
        updateSidebar(root);
        global.addEventListener('hashchange', () => updateSidebar(root));
        return state;
    }

    function updateSidebar(root) {
        const links = Array.from(document.querySelectorAll('.app-sidebar a'));
        links.forEach(link => link.removeAttribute('aria-current'));
        const currentPath = global.location.pathname;
        const matching = links.filter(link => new URL(link.href, document.baseURI).pathname === currentPath);
        const selectedHash = global.location.hash || matching[0]?.hash || '';
        matching.find(link => link.hash === selectedHash)?.setAttribute('aria-current', 'page');
    }

    function createResource(root, config) {
        const section = node('section', 'app-panel module-panel');
        section.id = config.key;
        const toolbar = node('div', 'module-toolbar');
        const heading = node('div');
        const h2 = node('h2', null, config.key);
        const description = node('p', 'module-help', `${config.key}Help`);
        heading.append(h2, description);
        const actions = node('div', 'module-actions');
        actions.append(makeButton('refresh', 'app-button--secondary', () => loadResource(resource, resource.page)));
        if (config.quickList) actions.append(makeButton('lowStock', 'app-button--secondary', () => { resource.quickMode = !resource.quickMode; if (resource.quickMode) { resource.filterId = ''; if (resource.filterSelect) resource.filterSelect.value = ''; } loadResource(resource, 0); }));
        if (!config.readOnly) actions.append(makeButton(`create${cap(config.key)}`, '', () => openForm(resource, null)));
        toolbar.append(heading, actions);
        section.append(toolbar);
        const notice = node('p', 'app-alert module-inline-notice');
        notice.setAttribute('role', 'status');
        notice.setAttribute('aria-live', 'polite');
        section.append(notice);
        let filter = null;
        if (config.filter) {
            filter = document.createElement('label');
            filter.className = 'module-filter';
            const label = node('span', null, `${config.key}Filter`);
            const select = document.createElement('select');
            select.className = 'app-control';
            select.add(new Option(t('all'), ''));
            filter.append(label, select);
            section.append(filter);
        }
        const wrap = node('div', 'app-table-wrap module-table-wrap');
        wrap.setAttribute('aria-busy', 'false');
        const table = node('table', 'app-table module-table');
        const thead = document.createElement('thead');
        const header = document.createElement('tr');
        config.columns.forEach(column => {
            const th = document.createElement('th');
            th.scope = 'col';
            th.dataset.i18n = `modules.field.${column}`;
            th.textContent = t(`field.${column}`);
            header.append(th);
        });
        const actionHead = document.createElement('th');
        actionHead.scope = 'col'; actionHead.dataset.i18n = 'common.actions'; actionHead.textContent = global.StoreI18n.t('common.actions');
        header.append(actionHead); thead.append(header);
        const tbody = document.createElement('tbody');
        table.append(thead, tbody); wrap.append(table); section.append(wrap);
        const pager = node('div', 'module-pager');
        const summary = document.createElement('span'); summary.dataset.pageSummary = '';
        const previous = makeButton('previous', 'app-button--secondary', () => loadResource(resource, resource.page - 1));
        const next = makeButton('next', 'app-button--secondary', () => loadResource(resource, resource.page + 1));
        pager.append(summary, previous, next); section.append(pager); root.append(section);
        const resource = { root, config, section, notice, wrap, tbody, summary, previous, next, filterSelect: filter?.querySelector('select'), page: 0, totalPages: 0, items: [], filtered: null, requestId: 0, filterId: '', quickMode: false };
        if (resource.filterSelect) {
            resource.filterSelect.addEventListener('change', () => { resource.filterId = resource.filterSelect.value; loadResource(resource, 0); });
            fillOptions(resource.filterSelect, config.filter.endpoint, config.filter.label, null, 'all');
        }
        return resource;
    }

    function cap(value) { return value[0].toUpperCase() + value.slice(1); }

    function setNotice(resource, key, success = false) {
        resource.notice.replaceChildren();
        resource.notice.classList.remove('is-visible', 'app-alert--error', 'app-alert--success');
        delete resource.notice.dataset.i18n;
        if (!key) return;
        resource.notice.dataset.i18n = `modules.${key}`;
        resource.notice.textContent = t(key);
        resource.notice.classList.add('is-visible', success ? 'app-alert--success' : 'app-alert--error');
    }

    function fillOptions(select, endpoint, labelField, selected, emptyKey, excludeId) {
        const requestId = `${endpoint}|${select.id}|${Math.random()}`;
        select.dataset.optionsRequest = requestId;
        const empty = new Option(t(emptyKey || 'select'), '');
        empty.dataset.i18n = `modules.${emptyKey || 'select'}`;
        const fragment = document.createDocumentFragment(); fragment.append(empty);
        global.StoreApi.request(endpoint).then(items => {
            if (select.dataset.optionsRequest !== requestId || !Array.isArray(items)) return;
            items.forEach(item => {
                if (!Number.isSafeInteger(item.id) || item.id <= 0) return;
                if (excludeId != null && item.id === excludeId) return;
                const option = new Option(item[labelField] == null ? String(item.id) : String(item[labelField]), String(item.id));
                option.dir = 'auto';
                if (item.id === selected) option.selected = true;
                fragment.append(option);
            });
            select.replaceChildren(fragment);
        }).catch(error => { safeError(error); });
        select.replaceChildren(fragment);
    }

    async function loadResource(resource, page) {
        const id = ++resource.requestId;
        resource.wrap.setAttribute('aria-busy', 'true');
        try {
            let items;
            if (resource.filterId && resource.config.filter) {
                items = await global.StoreApi.request(resource.config.filter.path(resource.filterId));
                if (!Array.isArray(items)) throw new Error('Expected a list response');
                resource.filtered = items;
                resource.page = Math.max(0, Math.min(page, Math.ceil(items.length / 10) - 1));
                resource.totalPages = Math.ceil(items.length / 10);
            } else if (resource.quickMode && resource.config.quickList) {
                items = await global.StoreApi.request(resource.config.quickList);
                if (!Array.isArray(items)) throw new Error('Expected a list response');
                resource.filtered = items;
                resource.page = Math.max(0, Math.min(page, Math.ceil(items.length / 10) - 1));
                resource.totalPages = Math.ceil(items.length / 10);
            } else if (resource.config.page) {
                const query = global.StoreApi.pageQuery(page, 10);
                const result = await global.StoreApi.request(`${resource.config.page}?${query}`);
                if (!pageResultValid(result)) throw new Error('Expected a PageResult response');
                items = result.content; resource.items = items; resource.page = result.page; resource.totalPages = result.totalPages; resource.filtered = null;
            } else {
                items = await global.StoreApi.request(resource.config.base);
                if (!Array.isArray(items)) throw new Error('Expected a list response');
                resource.items = items; resource.page = Math.max(0, Math.min(page, Math.ceil(items.length / 10) - 1)); resource.totalPages = Math.ceil(items.length / 10); resource.filtered = items;
            }
            if (id !== resource.requestId) return false;
            if (resource.filterSelect && !resource.filterSelect.options.length) fillOptions(resource.filterSelect, resource.config.filter.endpoint, resource.config.filter.label, Number(resource.filterId) || null, 'all');
            setNotice(resource, null);
            renderResource(resource);
            return true;
        } catch (error) {
            if (id !== resource.requestId) return false;
            safeError(error); setNotice(resource, 'loadFailed');
            if (!resource.items.length && !resource.filtered?.length) renderRows(resource, []);
            return false;
        } finally {
            if (id === resource.requestId) resource.wrap.setAttribute('aria-busy', 'false');
        }
    }

    function visibleItems(resource) {
        const all = resource.filtered == null ? resource.items : resource.filtered;
        return resource.filtered == null ? all : all.slice(resource.page * 10, resource.page * 10 + 10);
    }

    function renderResource(resource) {
        renderRows(resource, visibleItems(resource));
        resource.summary.dataset.i18n = `modules.${resource.totalPages ? 'pageOf' : 'noPages'}`;
        resource.summary.dataset.i18nParams = JSON.stringify(resource.totalPages ? { current: new Intl.NumberFormat(global.StoreI18n.locale).format(resource.page + 1), total: new Intl.NumberFormat(global.StoreI18n.locale).format(resource.totalPages) } : {});
        resource.summary.textContent = t(resource.totalPages ? 'pageOf' : 'noPages', resource.totalPages ? { current: resource.page + 1, total: resource.totalPages } : undefined);
        resource.previous.disabled = resource.page <= 0;
        resource.next.disabled = resource.page + 1 >= resource.totalPages;
    }

    function renderRows(resource, items) {
        resource.tbody.replaceChildren();
        if (!items.length) {
            const row = document.createElement('tr'); const cell = document.createElement('td');
            cell.colSpan = resource.config.columns.length + 1; cell.className = 'module-empty';
            cell.dataset.i18n = `modules.${resource.config.key}Empty`; cell.textContent = t(`${resource.config.key}Empty`); row.append(cell); resource.tbody.append(row); return;
        }
        items.forEach(item => {
            const row = document.createElement('tr');
            resource.config.columns.forEach(field => {
                const cell = document.createElement('td');
                let value = item[field];
                if (typeof value === 'boolean') { cell.dataset.i18n = `modules.${value ? 'yes' : 'no'}`; cell.textContent = t(value ? 'yes' : 'no'); }
                else if (value != null && (field.toLowerCase().includes('amount') || field === 'price' || field === 'balance')) {
                    cell.append(bdi(new Intl.NumberFormat(global.StoreI18n.locale, { maximumFractionDigits: 2 }).format(value)));
                } else cell.append(bdi(value));
                row.append(cell);
            });
            const actions = document.createElement('td'); actions.className = 'module-actions';
            actions.append(button('view', () => viewDetails(resource, item)));
            if (!resource.config.readOnly) {
                actions.append(button('edit', () => openForm(resource, item)));
                actions.append(button('delete', control => deleteItem(resource, item, control), 'app-button--danger'));
            }
            if (resource.config.key === 'inventoryItems') actions.append(button('transactions', () => openStockLedger(resource, item)));
            row.append(actions); resource.tbody.append(row);
        });
    }

    function button(key, callback, style) {
        const element = document.createElement('button'); element.type = 'button'; element.className = `app-button ${style || 'app-button--secondary'}`;
        element.dataset.i18n = `common.${key}`; element.textContent = global.StoreI18n.t(`common.${key}`);
        element.addEventListener('click', () => callback(element)); return element;
    }

    async function viewDetails(resource, item) {
        try {
            const detail = await global.StoreApi.request(`${resource.config.base}/${item.id}`);
            if (!detail || detail.id !== item.id) throw new Error('Invalid detail response');
            const dialog = resource.root.querySelector('#module-details-dialog'); dialog.replaceChildren();
            const h = node('h2', null, 'details'); dialog.append(h);
            const list = document.createElement('dl'); list.className = 'module-details';
            Object.entries(detail).forEach(([key, value]) => {
                const dt = document.createElement('dt'); dt.dataset.i18n = `modules.field.${key}`; dt.textContent = t(`field.${key}`);
                const dd = document.createElement('dd'); dd.append(bdi(value)); list.append(dt, dd);
            });
            dialog.append(list, closeButton(dialog)); dialog.showModal();
        } catch (error) { safeError(error); setNotice(resource, 'detailsFailed'); }
    }

    function closeButton(dialog) {
        const actions = node('div', 'module-dialog-actions');
        const close = node('button', 'app-button app-button--secondary', 'close'); close.type = 'button';
        close.addEventListener('click', () => dialog.close()); actions.append(close); return actions;
    }

    async function openStockLedger(resource, item) {
        const state = states.get(resource.root); const dialog = state.detailsDialog; dialog.replaceChildren();
        const heading = node('h2', null, 'stockLedger'); dialog.append(heading);
        const subheading = document.createElement('p'); subheading.append(bdi(item.productName)); dialog.append(subheading);
        const alert = node('p', 'app-alert module-inline-notice'); alert.setAttribute('role', 'status'); dialog.append(alert);
        const list = document.createElement('div'); list.className = 'module-ledger-list'; dialog.append(list);
        try {
            const entries = await global.StoreApi.request(`/inventory-items/${item.id}/transactions`);
            if (!Array.isArray(entries)) throw new Error('Invalid stock ledger response');
            if (!entries.length) { const empty = node('p', 'module-empty', 'noTransactions'); list.append(empty); }
            entries.forEach(entry => {
                const record = document.createElement('article'); record.className = 'module-ledger-entry';
                const type = node('strong'); type.dataset.i18n = `modules.enum.${entry.type}`; type.textContent = t(`enum.${entry.type}`);
                const qty = bdi(entry.quantity); const reason = bdi(entry.reason);
                const meta = document.createElement('p'); meta.append(qty, document.createTextNode(' · '), reason);
                const date = document.createElement('small'); date.append(bdi(entry.createdAt));
                record.append(type, meta, date); list.append(record);
            });
        } catch (error) { safeError(error); alert.dataset.i18n = 'modules.loadFailed'; alert.textContent = t('loadFailed'); alert.classList.add('is-visible', 'app-alert--error'); }
        const form = document.createElement('form'); form.className = 'module-fields module-ledger-form';
        const specs = [
            { key: 'quantity', type: 'number', required: true },
            { key: 'type', type: 'select', options: ['IN', 'OUT', 'RETURN', 'ADJUSTMENT'] },
            { key: 'referenceType', type: 'select', options: ['ORDER', 'MANUAL'] },
            { key: 'referenceId', type: 'number', optional: true },
            { key: 'reason', type: 'text', required: true, max: 150, wide: true }
        ];
        specs.forEach(spec => {
            const label = document.createElement('label'); if (spec.wide) label.className = 'module-field-wide';
            const caption = node('span', null, `field.${spec.key}`); label.append(caption);
            const input = document.createElement(spec.type === 'select' ? 'select' : 'input');
            if (spec.type !== 'select') input.type = spec.type;
            if (spec.required) input.required = true;
            if (spec.max) input.maxLength = spec.max;
            if (spec.optional) input.required = false;
            if (spec.options) spec.options.forEach(value => { const option = new Option(t(`enum.${value}`), value); option.dataset.i18n = `modules.enum.${value}`; input.add(option); });
            input.name = spec.key; label.append(input); form.append(label);
        });
        const actions = node('div', 'module-dialog-actions'); const submit = node('button', 'app-button', 'recordMovement'); submit.type = 'submit';
        actions.append(submit, closeButton(dialog)); form.append(actions); dialog.append(form); dialog.showModal();
        form.addEventListener('submit', async event => {
            event.preventDefault(); if (state.pending.has(`stock:${item.id}`)) return;
            state.pending.add(`stock:${item.id}`); submit.disabled = true;
            const request = { quantity: Number(form.elements.quantity.value), type: form.elements.type.value, referenceType: form.elements.referenceType.value, referenceId: form.elements.referenceId.value ? Number(form.elements.referenceId.value) : null, reason: form.elements.reason.value.trim() };
            try {
                await global.StoreApi.request(`/inventory-items/${item.id}/transactions`, { method: 'POST', body: JSON.stringify(request) });
                const refreshed = await loadResource(resource, resource.page);
                if (!refreshed) {
                    alert.dataset.i18n = 'modules.mutationRefreshFailed'; alert.textContent = t('mutationRefreshFailed'); alert.classList.add('is-visible', 'app-alert--error');
                } else {
                    dialog.close(); setNotice(resource, 'movementRecorded', true);
                    const updatedItem = resource.items.find(candidate => candidate.id === item.id) || item;
                    openStockLedger(resource, updatedItem);
                }
            } catch (error) { safeError(error); alert.dataset.i18n = 'modules.mutationFailed'; alert.textContent = t('mutationFailed'); alert.classList.add('is-visible', 'app-alert--error'); submit.disabled = false; }
            finally { state.pending.delete(`stock:${item.id}`); }
        });
    }

    async function openForm(resource, item) {
        const state = states.get(resource.root); const form = state.form; form.replaceChildren(); form.onsubmit = event => submitForm(event, resource, item);
        const heading = node('h2', null, item ? 'editRecord' : 'createRecord'); form.append(heading);
        const notice = node('p', 'app-alert module-inline-notice'); notice.setAttribute('role', 'status'); notice.setAttribute('aria-live', 'polite'); form.append(notice);
        const fields = document.createElement('fieldset'); fields.className = 'module-fields';
        for (const field of resource.config.fields) {
            if (item && field.createOnly) continue;
            const label = document.createElement('label'); label.className = field.wide ? 'module-field-wide' : '';
            const caption = node('span', null, `field.${field.key}`); label.append(caption);
            let input;
            if (field.type === 'select') {
                input = document.createElement('select'); input.required = !field.optional;
                input.disabled = Boolean(item && field.immutableOnEdit);
                label.append(input); fillOptions(input, field.endpoint, field.label, item?.[field.response || field.key] ?? null, field.optional ? 'optional' : 'select', field.excludeSelf ? item?.id : null);
            } else if (field.type === 'checkbox') {
                input = document.createElement('input'); input.type = 'checkbox'; input.checked = item?.[field.response || field.key] === true;
                label.classList.add('module-check-label'); label.append(input);
            } else {
                input = document.createElement(field.type === 'textarea' ? 'textarea' : 'input');
                if (field.type !== 'textarea') input.type = field.type;
                if (field.required) input.required = true;
                if (field.max) input.maxLength = field.max;
                if (field.min != null) input.min = field.min;
                if (field.step) input.step = field.step;
                input.value = item?.[field.key] == null ? '' : String(item[field.key]);
                label.append(input);
            }
            input.name = field.key; input.id = `module-field-${field.key}`;
            fields.append(label);
        }
        form.append(fields);
        const actions = node('div', 'module-dialog-actions');
        const cancel = node('button', 'app-button app-button--secondary', 'cancel'); cancel.type = 'button'; cancel.addEventListener('click', () => state.formDialog.close());
        const save = node('button', 'app-button', 'save'); save.type = 'submit'; actions.append(cancel, save); form.append(actions);
        state.editItem = item; state.currentResource = resource;
        state.formDialog.showModal();
    }

    async function submitForm(event, resource, item) {
        event.preventDefault();
        const state = states.get(resource.root); const form = event.currentTarget;
        const button = form.querySelector('[type="submit"]'); const key = `save:${resource.config.key}`;
        if (state.pending.has(key)) return;
        const request = {};
        resource.config.fields.forEach(field => {
            if (item && field.createOnly) return;
            const input = form.elements.namedItem(field.key);
            if (field.type === 'checkbox') request[field.property || field.key] = input.checked;
            else if (field.type === 'number') request[field.property || field.key] = input.value === '' && field.optional ? null : Number(input.value);
            else request[field.property || field.key] = input.value === '' && field.optional ? null : input.value;
        });
        state.pending.add(key); button.disabled = true; button.setAttribute('aria-busy', 'true');
        try {
            await global.StoreApi.request(item ? `${resource.config.base}/${item.id}` : resource.config.base, { method: item ? 'PUT' : 'POST', body: JSON.stringify(request) });
        } catch (error) {
            safeError(error); const notice = form.querySelector('.app-alert'); notice.dataset.i18n = 'modules.mutationFailed'; notice.textContent = t('mutationFailed'); notice.classList.add('is-visible', 'app-alert--error');
            button.disabled = false; button.removeAttribute('aria-busy'); state.pending.delete(key); return;
        }
        state.formDialog.close();
        await loadResource(resource, item ? resource.page : 0);
        if (resource.notice.classList.contains('app-alert--error')) setNotice(resource, 'mutationRefreshFailed');
        else setNotice(resource, item ? 'updated' : 'created', true);
        button.removeAttribute('aria-busy'); button.disabled = false; state.pending.delete(key);
    }

    async function deleteItem(resource, item, button) {
        if (!global.confirm(t('confirmDelete', { name: item.name || item.title || item.id }))) return;
        const state = states.get(resource.root); const key = `delete:${resource.config.key}:${item.id}`;
        if (state.pending.has(key)) return;
        state.pending.add(key); button.disabled = true;
        try { await global.StoreApi.request(`${resource.config.base}/${item.id}`, { method: 'DELETE' }); }
        catch (error) { safeError(error); setNotice(resource, 'mutationFailed'); state.pending.delete(key); button.disabled = false; return; }
        await loadResource(resource, resource.page);
        if (resource.notice.classList.contains('app-alert--error')) setNotice(resource, 'mutationRefreshFailed');
        else setNotice(resource, 'deleted', true);
        state.pending.delete(key); button.disabled = false;
    }

    global.StoreModulePages = Object.freeze({ mount(root) { createRootUi(root, pageConfigs[root.dataset.modulePage] || []); } });
    document.addEventListener('DOMContentLoaded', () => document.querySelectorAll('[data-module-page]').forEach(root => global.StoreModulePages.mount(root)));
}(window));
