<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title data-i18n="modules.ticketsTitle">Support Tickets | Black Inc Mega Store</title>
    <%@ include file="/WEB-INF/fragments/app-head.jspf" %>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/module-pages.css">
</head>
<body class="app-shell">
<a class="skip-link" href="#main-content" data-i18n="common.skipToMain">Skip to main content</a>
<%@ include file="/WEB-INF/fragments/app-header.jspf" %>
<div class="app-layout">
    <%@ include file="/WEB-INF/fragments/app-sidebar.jspf" %>
    <main class="app-main" id="main-content">
        <div class="page-heading"><div><p class="breadcrumbs" data-i18n="nav.support">Support</p><h2 data-i18n="modules.ticketsTitle">Support Tickets</h2></div><button class="app-button" id="ticket-create" type="button" data-i18n="modules.createTicket">Create ticket</button></div>
        <p class="app-alert module-notice" id="ticket-notice" role="status" aria-live="polite"></p>
        <div class="module-filter"><label for="ticket-user-filter" data-i18n="modules.field.userId">User ID filter</label><div class="module-filter-row"><input class="app-control" id="ticket-user-filter" type="number" min="1" step="1"><button class="app-button app-button--secondary" id="ticket-filter-apply" type="button" data-i18n="modules.applyFilter">Apply</button><button class="app-button app-button--secondary" id="ticket-filter-clear" type="button" data-i18n="modules.clearFilter">Clear</button></div></div>
        <div class="app-table-wrap" id="tickets-wrap" aria-busy="false"><table class="app-table module-table"><thead><tr><th data-i18n="modules.field.id">ID</th><th data-i18n="modules.field.subject">Subject</th><th data-i18n="modules.field.username">Owner</th><th data-i18n="modules.field.ticketStatus">Status</th><th data-i18n="modules.field.createdAt">Created</th><th data-i18n="common.actions">Actions</th></tr></thead><tbody id="ticket-rows"></tbody></table></div>
        <div class="module-pager"><span id="ticket-summary" data-page-summary></span><button class="app-button app-button--secondary" id="ticket-prev" type="button" data-i18n="common.previous">Previous</button><button class="app-button app-button--secondary" id="ticket-next" type="button" data-i18n="common.next">Next</button></div>
    </main>
</div>
<dialog class="module-dialog" id="ticket-form-dialog" aria-labelledby="ticket-form-title"><form id="ticket-form"><h2 id="ticket-form-title" data-i18n="modules.createTicket">Create ticket</h2><p class="app-alert module-inline-notice" id="ticket-form-notice" role="status" aria-live="polite"></p><fieldset class="module-fields"><label class="module-field-wide"><span data-i18n="modules.field.subject">Subject</span><input id="ticket-subject" maxlength="150" required></label><label><span data-i18n="modules.field.userId">User ID</span><input id="ticket-user-id" type="number" min="1" step="1" required></label></fieldset><div class="module-dialog-actions"><button class="app-button app-button--secondary" id="ticket-form-cancel" type="button" data-i18n="common.cancel">Cancel</button><button class="app-button" id="ticket-form-save" type="submit" data-i18n="common.save">Save</button></div></form></dialog>
<dialog class="module-dialog" id="ticket-details-dialog" aria-labelledby="ticket-details-title"><div id="ticket-details-content"></div><div class="module-dialog-actions"><button class="app-button app-button--secondary" id="ticket-details-close" type="button" data-i18n="common.close">Close</button></div></dialog>
<script src="${pageContext.request.contextPath}/assets/js/tickets.js" defer></script>
</body>
</html>
