<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title data-i18n="modules.catalogTitle">Catalog | Black Inc Mega Store</title>
    <%@ include file="/WEB-INF/fragments/app-head.jspf" %>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/module-pages.css">
</head>
<body class="app-shell">
<a class="skip-link" href="#main-content" data-i18n="common.skipToMain">Skip to main content</a>
<%@ include file="/WEB-INF/fragments/app-header.jspf" %>
<div class="app-layout">
    <%@ include file="/WEB-INF/fragments/app-sidebar.jspf" %>
    <main class="app-main" id="main-content">
        <div id="catalog-page" data-module-page="catalog" data-page-label="catalog"></div>
    </main>
</div>
<script src="${pageContext.request.contextPath}/assets/js/module-pages.js" defer></script>
</body>
</html>
