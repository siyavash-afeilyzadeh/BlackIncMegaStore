/* Order workflows and status transitions for the operations page. */
(function (global) {
    'use strict';
    const byId = id => document.getElementById(id);
    const state = { page: 0, totalPages: 0, items: [], requestId: 0, pending: false, products: null, couriers: null, edit: null };
    const t = (key, params) => global.StoreI18n.t(`modules.${key}`, params);
    const local = ['localhost', '127.0.0.1', '::1', '[::1]'].includes(location.hostname);
    const format = value => value == null ? '' : new Intl.NumberFormat(global.StoreI18n.locale, { maximumFractionDigits: 2 }).format(value);
    function safeLog(error) { if (local) console.error('Order page request failed.', error); }
    function setNotice(key, success = false) {
        const element = byId('orders-notice'); element.replaceChildren(); element.classList.remove('is-visible', 'app-alert--success', 'app-alert--error');
        delete element.dataset.i18n;
        if (!key) return;
        element.dataset.i18n = `modules.${key}`; element.textContent = t(key); element.classList.add('is-visible', success ? 'app-alert--success' : 'app-alert--error');
    }
    function addText(parent, tag, value, className) {
        const node = document.createElement(tag); if (className) node.className = className;
        const bdi = document.createElement('bdi'); bdi.dir = 'auto'; bdi.textContent = value == null ? '' : String(value); node.append(bdi); parent.append(node); return node;
    }
    function displayEnum(value) { return value && global.StoreI18n.has(`modules.enum.${value}`) ? t(`enum.${value}`) : value; }
    function button(key, callback, danger = false) {
        const element = document.createElement('button'); element.type = 'button'; element.className = `app-button ${danger ? 'app-button--danger' : 'app-button--secondary'}`;
        element.dataset.i18n = `modules.${key}`; element.textContent = t(key); element.addEventListener('click', () => callback(element)); return element;
    }
    async function load(page = state.page) {
        const requestId = ++state.requestId; byId('orders-wrap').setAttribute('aria-busy', 'true');
        try {
            const result = await global.StoreApi.request(`/orders/page?${global.StoreApi.pageQuery(page, 10)}`);
            if (requestId !== state.requestId) return false;
            if (!result || !Array.isArray(result.content) || !Number.isInteger(result.page) || !Number.isInteger(result.totalPages)) throw new Error('Invalid order page');
            state.page = result.page; state.totalPages = result.totalPages; state.items = result.content; render(); setNotice(null); return true;
        } catch (error) { if (requestId === state.requestId) { safeLog(error); setNotice('loadFailed'); render(); } return false; }
        finally { if (requestId === state.requestId) byId('orders-wrap').setAttribute('aria-busy', 'false'); }
    }
    function render() {
        const body = byId('order-rows'); body.replaceChildren();
        if (!state.items.length) { const row = document.createElement('tr'); const cell = document.createElement('td'); cell.colSpan = 8; cell.className = 'module-empty'; cell.dataset.i18n = 'modules.ordersEmpty'; cell.textContent = t('ordersEmpty'); row.append(cell); body.append(row); }
        state.items.forEach(order => {
            const row = document.createElement('tr');
            [order.id, order.customerUsername, displayEnum(order.orderType), displayEnum(order.orderStatus), displayEnum(order.shippingStatus), format(order.total), format(order.pendingAmount)].forEach(value => addText(row, 'td', value));
            const actions = document.createElement('td'); actions.className = 'module-actions';
            actions.append(button('view', () => details(order)));
            if (order.editable) actions.append(button('edit', () => openForm(order)));
            if (order.editable) actions.append(button('delete', control => remove(order, control), true));
            if (order.orderStatus === 'NEW') actions.append(button('confirmOrder', control => transition(order, 'confirm', control)));
            if (order.cancellable) actions.append(button('cancelOrder', control => transition(order, 'cancel', control), true));
            if (order.orderStatus === 'CONFIRMED' && order.shippingStatus === 'PENDING' && order.deliveryId != null) actions.append(button('shipOrder', control => transition(order, 'ship', control)));
            if (order.shippingStatus === 'SHIPPED' && order.deliveryId != null) actions.append(button('deliverOrder', control => transition(order, 'deliver', control)));
            row.append(actions); body.append(row);
        });
        const summary = byId('orders-summary'); const key = state.totalPages ? 'pageOf' : 'noPages'; summary.dataset.i18n = `modules.${key}`;
        const params = state.totalPages ? { current: format(state.page + 1), total: format(state.totalPages) } : {};
        summary.dataset.i18nParams = JSON.stringify(params); summary.textContent = t(key, params);
        byId('orders-prev').disabled = state.page <= 0; byId('orders-next').disabled = state.page + 1 >= state.totalPages;
    }
    async function detail(id) {
        try {
            const order = await global.StoreApi.request(`/orders/${id}`); const dialog = byId('order-details-dialog'); const target = byId('order-details-content'); target.replaceChildren();
            const title = document.createElement('h2'); title.id = 'order-details-title'; title.dataset.i18n = 'modules.orderDetails'; title.textContent = t('orderDetails'); target.append(title);
            const fields = ['id','customerUsername','customerId','orderStatus','shippingStatus','orderType','shippingMethod','subtotal','discount','total','paidAmount','pendingAmount','balance','inventoryName','deliveryId','trackingNumber','deliveryAddress','courierId'];
            const dl = document.createElement('dl'); dl.className = 'module-details';
            fields.forEach(key => { const dt = document.createElement('dt'); dt.dataset.i18n = `modules.field.${key}`; dt.textContent = t(`field.${key}`); const dd = document.createElement('dd'); const value=key.toLowerCase().includes('amount') || ['total','subtotal','discount','balance'].includes(key) ? format(order[key]) : ['orderStatus','shippingStatus','orderType','shippingMethod'].includes(key) ? displayEnum(order[key]) : order[key]; addText(dd,'span',value); dl.append(dt,dd); });
            target.append(dl);
            const table = document.createElement('table'); table.className = 'app-table'; const head = document.createElement('thead'); const tr = document.createElement('tr');
            ['productName','quantity','unitPrice'].forEach(key => { const th = document.createElement('th'); th.scope='col'; th.dataset.i18n=`modules.field.${key}`; th.textContent=t(`field.${key}`); tr.append(th); }); head.append(tr); const tbody=document.createElement('tbody');
            (order.orderItems || []).forEach(item => { const line=document.createElement('tr'); [item.productName,item.quantity,format(item.unitPrice)].forEach(v=>addText(line,'td',v)); tbody.append(line); }); table.append(head,tbody); target.append(table); dialog.showModal();
        } catch (error) { safeLog(error); setNotice('detailsFailed'); }
    }
    function addOption(select, value, label, selected) { const option = new Option(label, value); option.dir='auto'; option.selected=selected; select.add(option); }
    async function loadOptions() {
        if (!state.products) state.products = await global.StoreApi.request('/products');
        if (!state.couriers) state.couriers = await global.StoreApi.request('/couriers');
    }
    function enumOptions(select, values, chosen) { select.replaceChildren(); values.forEach(value => addOption(select, value, t(`enum.${value}`), value === chosen)); }
    function addLine(value = {}) {
        const row = document.createElement('div'); row.className = 'module-order-line';
        const productLabel = document.createElement('label'); const pcap=document.createElement('span'); pcap.dataset.i18n='modules.field.productId'; pcap.textContent=t('field.productId');
        const product = document.createElement('select'); product.required=true; product.name='productId'; addOption(product,'',t('selectProduct'),!value.productId);
        (state.products || []).forEach(item => addOption(product,String(item.id),`${item.name}${item.isActive === false ? ` (${t('inactive')})` : ''}`,item.id===value.productId)); productLabel.append(pcap,product);
        const quantityLabel=document.createElement('label'); const qcap=document.createElement('span'); qcap.dataset.i18n='modules.field.quantity'; qcap.textContent=t('field.quantity'); const quantity=document.createElement('input'); quantity.type='number'; quantity.min='1'; quantity.step='1'; quantity.required=true; quantity.value=value.quantity||1; quantityLabel.append(qcap,quantity);
        const remove=document.createElement('button'); remove.type='button'; remove.className='app-button app-button--danger'; remove.dataset.i18n='modules.remove'; remove.textContent=t('remove'); remove.addEventListener('click',()=>row.remove());
        row.append(productLabel,quantityLabel,remove); byId('order-lines').append(row);
    }
    async function openForm(order) {
        try { await loadOptions(); } catch(error) { safeLog(error); setNotice('optionsFailed'); return; }
        state.edit=order||null; byId('order-form').reset(); byId('order-lines').replaceChildren();
        byId('order-form-notice').textContent=''; byId('order-form-notice').classList.remove('is-visible','app-alert--error');
        byId('order-dialog-title').dataset.i18n=`modules.${order?'editOrder':'createOrder'}`; byId('order-dialog-title').textContent=t(order?'editOrder':'createOrder');
        byId('order-customer-id').value=order?.customerId||''; byId('order-discount').value=order?.discount||''; byId('order-address').value=order?.deliveryAddress||'';
        enumOptions(byId('order-type'),['BUY','SELL'],order?.orderType||'SELL'); enumOptions(byId('order-shipping-method'),['POST','PICKUP','COURIER'],order?.shippingMethod||'POST');
        const courier=byId('order-courier'); courier.replaceChildren(new Option(t('optional'),'') );
        state.couriers.forEach(item=>addOption(courier,String(item.id),item.name,item.id===order?.courierId));
        (order?.orderItems?.length ? order.orderItems : [{}]).forEach(addLine);
        byId('order-courier-wrap').hidden=byId('order-shipping-method').value!=='COURIER';
        byId('order-dialog').showModal();
    }
    async function submit(event) {
        event.preventDefault(); if(state.pending)return;
        const orderItems=Array.from(byId('order-lines').children).map(row=>({productId:Number(row.querySelector('[name="productId"]').value),quantity:Number(row.querySelector('input').value)}));
        if(!orderItems.length || orderItems.some(line=>!line.productId || !Number.isInteger(line.quantity)||line.quantity<=0)){formError('invalidOrderItems');return;}
        const shippingMethod=byId('order-shipping-method').value;
        const request={customerId:Number(byId('order-customer-id').value),orderItems,shippingMethod,orderType:byId('order-type').value,discount:byId('order-discount').value===''?null:Number(byId('order-discount').value),deliveryAddress:byId('order-address').value.trim()||null,courierId:byId('order-courier').value?Number(byId('order-courier').value):null};
        if(shippingMethod!=='PICKUP'&&!request.deliveryAddress){formError('deliveryAddressRequired');return;}
        if(shippingMethod==='COURIER'&&!request.courierId){formError('courierRequired');return;}
        const button=byId('order-save');state.pending=true;button.disabled=true;button.setAttribute('aria-busy','true');
        try { await global.StoreApi.request(state.edit?`/orders/${state.edit.id}`:'/orders',{method:state.edit?'PUT':'POST',body:JSON.stringify(request)}); byId('order-dialog').close(); const refreshed=await load(state.edit?state.page:0); setNotice(refreshed?(state.edit?'updated':'created'):'mutationRefreshFailed',refreshed); }
        catch(error){safeLog(error);formError('mutationFailed');}
        finally{state.pending=false;button.disabled=false;button.removeAttribute('aria-busy');}
    }
    function formError(key){const p=byId('order-form-notice');p.dataset.i18n=`modules.${key}`;p.textContent=t(key);p.classList.add('is-visible','app-alert--error');}
    async function mutate(order, action, button, confirmKey) {
        if(state.pending)return;if(confirmKey&&!global.confirm(t(confirmKey,{id:order.id})))return;
        state.pending=true;button.disabled=true;
        const path=action==='delete'?`/orders/${order.id}`:`/orders/${order.id}/${action}`;
        try { await global.StoreApi.request(path,{method:action==='delete'?'DELETE':'PUT'}); const ok=await load(state.page); setNotice(ok?'updated':'mutationRefreshFailed',ok); }
        catch(error){safeLog(error);setNotice('mutationFailed');}
        finally{state.pending=false;button.disabled=false;}
    }
    function transition(order, action, button){const keys={confirm:'confirmOrderAction',cancel:'confirmCancelOrder',ship:'confirmShipOrder',deliver:'confirmDeliverOrder'};return mutate(order,action,button,keys[action]);}
    function remove(order,button){return mutate(order,'delete',button,'confirmDeleteOrder');}
    byId('orders-refresh').addEventListener('click',()=>load(state.page)); byId('orders-prev').addEventListener('click',()=>load(state.page-1)); byId('orders-next').addEventListener('click',()=>load(state.page+1));
    byId('order-create').addEventListener('click',()=>openForm(null)); byId('order-add-line').addEventListener('click',()=>addLine()); byId('order-form').addEventListener('submit',submit);
    byId('order-cancel').addEventListener('click',()=>byId('order-dialog').close()); byId('order-details-close').addEventListener('click',()=>byId('order-details-dialog').close());
    byId('order-shipping-method').addEventListener('change',()=>byId('order-courier-wrap').hidden=byId('order-shipping-method').value!=='COURIER');
    document.addEventListener('languagechange',render); document.addEventListener('DOMContentLoaded',()=>load(0));
}(window));
