<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title data-i18n="modules.operationsTitle">Operations | Black Inc Mega Store</title>
    <%@ include file="/WEB-INF/fragments/app-head.jspf" %>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/module-pages.css">
</head>
<body class="app-shell">
<a class="skip-link" href="#main-content" data-i18n="common.skipToMain">Skip to main content</a>
<%@ include file="/WEB-INF/fragments/app-header.jspf" %>
<div class="app-layout">
    <%@ include file="/WEB-INF/fragments/app-sidebar.jspf" %>
    <main class="app-main" id="main-content">
        <section class="app-panel module-panel" id="orders" aria-labelledby="orders-heading">
            <div class="module-toolbar">
                <div><h2 id="orders-heading" data-i18n="modules.orders">Orders</h2><p class="module-help" data-i18n="modules.ordersHelp">Review orders, their shipping lifecycle, and editable drafts.</p></div>
                <div class="module-actions"><button class="app-button app-button--secondary" id="orders-refresh" type="button" data-i18n="modules.refresh">Refresh</button><button class="app-button" id="order-create" type="button" data-i18n="modules.createOrder">Create order</button></div>
            </div>
            <p class="module-help" data-i18n="modules.orderNotLinkedToInventory">Orders do not select or automatically change an inventory record. Record stock movements separately in Inventory.</p>
            <p class="app-alert module-notice" id="orders-notice" role="status" aria-live="polite"></p>
            <div class="app-table-wrap" id="orders-wrap" aria-busy="false"><table class="app-table module-table"><thead><tr>
                <th data-i18n="modules.field.id">ID</th><th data-i18n="modules.field.customerUsername">Customer</th><th data-i18n="modules.field.orderType">Type</th><th data-i18n="modules.field.orderStatus">Order status</th><th data-i18n="modules.field.shippingStatus">Shipping status</th><th data-i18n="modules.field.total">Total</th><th data-i18n="modules.field.pendingAmount">Outstanding</th><th data-i18n="common.actions">Actions</th>
            </tr></thead><tbody id="order-rows"></tbody></table></div>
            <div class="module-pager"><span id="orders-summary" data-page-summary></span><button class="app-button app-button--secondary" id="orders-prev" data-i18n="common.previous">Previous</button><button class="app-button app-button--secondary" id="orders-next" data-i18n="common.next">Next</button></div>
        </section>
        <div id="inventory-page" data-module-page="inventory" data-page-label="inventory"></div>
    </main>
</div>

<dialog class="module-dialog" id="order-dialog" aria-labelledby="order-dialog-title"><form id="order-form">
    <h2 id="order-dialog-title" data-i18n="modules.createOrder">Create order</h2>
    <p class="app-alert module-inline-notice" id="order-form-notice" role="status" aria-live="polite"></p>
    <fieldset class="module-fields">
        <label><span data-i18n="modules.field.customerId">Customer user ID</span><input id="order-customer-id" type="number" min="1" step="1" required></label>
        <label><span data-i18n="modules.field.orderType">Order type</span><select id="order-type" required></select></label>
        <label><span data-i18n="modules.field.shippingMethod">Shipping method</span><select id="order-shipping-method" required></select></label>
        <label><span data-i18n="modules.field.discount">Discount</span><input id="order-discount" type="number" min="0" step="0.01"></label>
        <label class="module-field-wide"><span data-i18n="modules.field.deliveryAddress">Delivery address</span><input id="order-address" maxlength="300"></label>
        <label id="order-courier-wrap"><span data-i18n="modules.field.courierId">Courier</span><select id="order-courier"></select></label>
    </fieldset>
    <div class="module-order-lines"><h3 data-i18n="modules.orderItems">Order items</h3><div id="order-lines"></div><button class="app-button app-button--secondary" id="order-add-line" type="button" data-i18n="modules.addOrderItem">Add product</button></div>
    <div class="module-dialog-actions"><button class="app-button app-button--secondary" id="order-cancel" type="button" data-i18n="common.cancel">Cancel</button><button class="app-button" id="order-save" type="submit" data-i18n="common.save">Save</button></div>
</form></dialog>
<dialog class="module-dialog" id="order-details-dialog" aria-labelledby="order-details-title"><div id="order-details-content"></div><div class="module-dialog-actions"><button class="app-button app-button--secondary" id="order-details-close" type="button" data-i18n="common.close">Close</button></div></dialog>
<script src="${pageContext.request.contextPath}/assets/js/module-pages.js" defer></script>
<script src="${pageContext.request.contextPath}/assets/js/operations.js" defer></script>
</body>
</html>
