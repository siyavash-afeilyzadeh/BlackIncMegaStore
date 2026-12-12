<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title data-i18n="modules.attachmentsTitle">Attachments | Black Inc Mega Store</title>
    <%@ include file="/WEB-INF/fragments/app-head.jspf" %>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/module-pages.css">
</head>
<body class="app-shell">
<a class="skip-link" href="#main-content" data-i18n="common.skipToMain">Skip to main content</a>
<%@ include file="/WEB-INF/fragments/app-header.jspf" %>
<div class="app-layout">
    <%@ include file="/WEB-INF/fragments/app-sidebar.jspf" %>
    <main class="app-main" id="main-content">
        <div class="page-heading"><div><p class="breadcrumbs" data-i18n="nav.support">Support</p><h2 data-i18n="modules.attachmentsTitle">Attachments</h2></div><button class="app-button" id="attachment-create" type="button" data-i18n="modules.createAttachment">Add attachment</button></div>
        <p class="module-help" data-i18n="modules.attachmentSecurityNote">File upload and download endpoints require the server's attachment:file role; actual access depends on TomEE security configuration.</p>
        <p class="app-alert module-notice" id="attachment-notice" role="status" aria-live="polite"></p>
        <div class="module-filter module-attachment-filter"><label for="attachment-owner-type" data-i18n="modules.field.ownerType">Owner type</label><select class="app-control" id="attachment-owner-type"></select><label for="attachment-owner-id" data-i18n="modules.field.ownerId">Owner ID</label><input class="app-control" id="attachment-owner-id" type="number" min="1" step="1"><div class="module-filter-row"><button class="app-button app-button--secondary" id="attachment-filter-apply" type="button" data-i18n="modules.applyFilter">Apply</button><button class="app-button app-button--secondary" id="attachment-filter-clear" type="button" data-i18n="modules.clearFilter">Clear</button></div></div>
        <div class="app-table-wrap" id="attachments-wrap" aria-busy="false"><table class="app-table module-table"><thead><tr><th data-i18n="modules.field.id">ID</th><th data-i18n="modules.field.title">Title</th><th data-i18n="modules.field.fileName">File name</th><th data-i18n="modules.field.ownerType">Owner type</th><th data-i18n="modules.field.ownerId">Owner ID</th><th data-i18n="modules.field.contentType">Content type</th><th data-i18n="modules.field.fileSize">File size</th><th data-i18n="common.actions">Actions</th></tr></thead><tbody id="attachment-rows"></tbody></table></div>
        <div class="module-pager"><span id="attachment-summary" data-page-summary></span><button class="app-button app-button--secondary" id="attachment-prev" type="button" data-i18n="common.previous">Previous</button><button class="app-button app-button--secondary" id="attachment-next" type="button" data-i18n="common.next">Next</button></div>
    </main>
</div>
<dialog class="module-dialog" id="attachment-dialog" aria-labelledby="attachment-dialog-title"><form id="attachment-form"><h2 id="attachment-dialog-title" data-i18n="modules.createAttachment">Add attachment</h2><p class="app-alert module-inline-notice" id="attachment-form-notice" role="status" aria-live="polite"></p><fieldset class="module-fields"><label><span data-i18n="modules.field.ownerType">Owner type</span><select id="attachment-form-owner-type" required></select></label><label><span data-i18n="modules.field.ownerId">Owner ID</span><input id="attachment-form-owner-id" type="number" min="1" step="1" required></label><label><span data-i18n="modules.field.title">Title</span><input id="attachment-title" maxlength="100" required></label><label><span data-i18n="modules.field.fileName">File name</span><input id="attachment-file-name" maxlength="255" required></label><label class="module-field-wide"><span data-i18n="modules.field.description">Description</span><textarea id="attachment-description" maxlength="500"></textarea></label><label class="module-field-wide"><span data-i18n="modules.field.keywords">Keywords</span><input id="attachment-keywords" maxlength="500"></label><label class="module-field-wide"><span data-i18n="modules.field.file">File content</span><input id="attachment-file" type="file"></label></fieldset><div class="module-dialog-actions"><button class="app-button app-button--secondary" id="attachment-cancel" type="button" data-i18n="common.cancel">Cancel</button><button class="app-button" id="attachment-save" type="submit" data-i18n="common.save">Save</button></div></form></dialog>
<dialog class="module-dialog" id="attachment-details-dialog" aria-labelledby="attachment-details-title"><div id="attachment-details"></div><div class="module-dialog-actions"><button class="app-button app-button--secondary" id="attachment-details-close" type="button" data-i18n="common.close">Close</button></div></dialog>
<script src="${pageContext.request.contextPath}/assets/js/attachments.js" defer></script>
</body>
</html>
