<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title data-i18n="dashboard.pageTitle">Dashboard | Black Inc Mega Store</title>
    <%@ include file="/WEB-INF/fragments/app-head.jspf" %>
</head>
<body class="app-shell">
<a class="skip-link" href="#main-content" data-i18n="common.skipToMain">Skip to main content</a>
<%@ include file="/WEB-INF/fragments/app-header.jspf" %>
<div class="app-layout">
    <%@ include file="/WEB-INF/fragments/app-sidebar.jspf" %>
    <main class="app-main" id="main-content">
        <div class="page-heading">
            <div>
                <p class="breadcrumbs" data-i18n="dashboard.general">General</p>
                <h2 data-i18n="dashboard.title">Dashboard</h2>
            </div>
            <button class="app-button app-button--secondary" id="refresh-dashboard" type="button" data-i18n="dashboard.refresh">Refresh totals</button>
        </div>

        <div class="app-alert app-alert--error" id="dashboard-alert" role="status" aria-live="polite"></div>

        <section class="dashboard-section" aria-labelledby="overview-heading">
            <h2 id="overview-heading" data-i18n="dashboard.overview">Business overview</h2>
            <div class="dashboard-metrics" id="dashboard-metrics" aria-busy="true" aria-live="polite">
                <article class="app-card dashboard-metric" data-metric="orders" data-state="loading">
                    <p class="dashboard-metric__label" data-i18n="dashboard.orders">Orders</p>
                    <strong class="dashboard-metric__value" data-metric-value data-i18n="dashboard.loading">Loading...</strong>
                    <p class="dashboard-metric__note" data-i18n="dashboard.ordersNote">Non-deleted order records</p>
                    <p class="dashboard-metric__status" data-metric-status role="status"></p>
                </article>
                <article class="app-card dashboard-metric" data-metric="products" data-state="loading">
                    <p class="dashboard-metric__label" data-i18n="dashboard.products">Products</p>
                    <strong class="dashboard-metric__value" data-metric-value data-i18n="dashboard.loading">Loading...</strong>
                    <p class="dashboard-metric__note" data-i18n="dashboard.productsNote">Non-deleted catalog records</p>
                    <p class="dashboard-metric__status" data-metric-status role="status"></p>
                </article>
                <article class="app-card dashboard-metric" data-metric="deliveries" data-state="loading">
                    <p class="dashboard-metric__label" data-i18n="dashboard.deliveries">Deliveries</p>
                    <strong class="dashboard-metric__value" data-metric-value data-i18n="dashboard.loading">Loading...</strong>
                    <p class="dashboard-metric__note" data-i18n="dashboard.deliveriesNote">Non-deleted delivery records</p>
                    <p class="dashboard-metric__status" data-metric-status role="status"></p>
                </article>
                <article class="app-card dashboard-metric" data-metric="inventories" data-state="loading">
                    <p class="dashboard-metric__label" data-i18n="dashboard.inventoryRecords">Inventory records</p>
                    <strong class="dashboard-metric__value" data-metric-value data-i18n="dashboard.loading">Loading...</strong>
                    <p class="dashboard-metric__note" data-i18n="dashboard.inventoryNote">Physical or logical storage records; not stock quantity</p>
                    <p class="dashboard-metric__status" data-metric-status role="status"></p>
                </article>
                <article class="app-card dashboard-metric" data-metric="tickets" data-state="loading">
                    <p class="dashboard-metric__label" data-i18n="dashboard.tickets">Support tickets</p>
                    <strong class="dashboard-metric__value" data-metric-value data-i18n="dashboard.loading">Loading...</strong>
                    <p class="dashboard-metric__note" data-i18n="dashboard.ticketsNote">Non-deleted ticket records</p>
                    <p class="dashboard-metric__status" data-metric-status role="status"></p>
                </article>
            </div>
        </section>

        <section class="app-panel" aria-labelledby="workspace-heading">
            <div class="dashboard-actions">
                <div>
                    <h2 id="workspace-heading" data-i18n="dashboard.workspace">Operational workspace</h2>
                    <p data-i18n="dashboard.workspaceDescription">Manage courier assignments and delivery progress from the available operations page.</p>
                </div>
                <a class="app-button" href="${pageContext.request.contextPath}/courier-delivery.jsp" data-i18n="dashboard.openCourierDelivery">Open Couriers &amp; Deliveries</a>
            </div>
        </section>
    </main>
</div>
<script>
    const dashboardMetrics = [
        { key: 'orders', path: '/orders/page' },
        { key: 'products', path: '/products/page' },
        { key: 'deliveries', path: '/deliveries/page' },
        { key: 'inventories', path: '/inventories/page' },
        { key: 'tickets', path: '/tickets/page' }
    ];
    let dashboardNumber = new Intl.NumberFormat(document.documentElement.lang === 'fa' ? 'fa-IR' : 'en');
    const isLocalDevelopment = ['localhost', '127.0.0.1', '::1', '[::1]'].includes(window.location.hostname);

    async function loadDashboardTotals() {
        const grid = document.getElementById('dashboard-metrics');
        const alert = document.getElementById('dashboard-alert');
        const refresh = document.getElementById('refresh-dashboard');
        let failedMetricCount = 0;

        alert.textContent = '';
        delete alert.dataset.i18n;
        alert.classList.remove('is-visible');
        grid.setAttribute('aria-busy', 'true');
        StoreApi.setLoading(refresh, true, StoreI18n.t('dashboard.refreshing'));

        await Promise.all(dashboardMetrics.map(async metric => {
            const card = grid.querySelector(`[data-metric="${metric.key}"]`);
            const value = card.querySelector('[data-metric-value]');
            const status = card.querySelector('[data-metric-status]');
            card.dataset.state = 'loading';
            value.textContent = 'Loading...';
            value.dataset.i18n = 'dashboard.loading';
            status.textContent = '';
            delete status.dataset.i18n;

            try {
                const query = StoreApi.pageQuery(0, 1);
                const page = await StoreApi.request(`${metric.path}?${query}`);
                if (!page || typeof page.totalElements !== 'number' || !Number.isFinite(page.totalElements) || page.totalElements < 0) {
                    throw new Error('The API did not return a valid total count.');
                }
                value.textContent = dashboardNumber.format(page.totalElements);
                delete value.dataset.i18n;
                card.dataset.totalElements = String(page.totalElements);
                card.dataset.state = 'loaded';
            } catch (error) {
                value.textContent = 'Unavailable';
                value.dataset.i18n = 'dashboard.unavailable';
                status.textContent = StoreI18n.t('dashboard.metricUnavailable');
                status.dataset.i18n = 'dashboard.metricUnavailable';
                card.dataset.state = 'error';
                failedMetricCount += 1;
                if (isLocalDevelopment) console.error(`Dashboard metric request failed: ${metric.key}`, error);
            }
        }));

        grid.setAttribute('aria-busy', 'false');
        StoreApi.setLoading(refresh, false);
        if (failedMetricCount) {
            alert.textContent = StoreI18n.t('dashboard.partialError');
            alert.dataset.i18n = 'dashboard.partialError';
            alert.classList.add('is-visible');
        }
    }

    function reformatDashboardTotals() {
        dashboardNumber = new Intl.NumberFormat(StoreI18n.locale);
        const refresh = document.getElementById('refresh-dashboard');
        if (refresh.disabled) {
            refresh.dataset.idleLabel = StoreI18n.t('dashboard.refresh');
            refresh.textContent = StoreI18n.t('dashboard.refreshing');
        }
        document.querySelectorAll('.dashboard-metric[data-state="loaded"][data-total-elements]').forEach(card => {
            card.querySelector('[data-metric-value]').textContent = dashboardNumber.format(Number(card.dataset.totalElements));
        });
    }

    document.addEventListener('languagechange', reformatDashboardTotals);
    document.addEventListener('DOMContentLoaded', () => {
        document.getElementById('refresh-dashboard').addEventListener('click', loadDashboardTotals);
        loadDashboardTotals();
    });
</script>
</body>
</html>
