/* Shared API helpers for pages that opt into this script. */
(function (global) {
    'use strict';

    const baseMeta = document.querySelector('meta[name="api-base-path"]');

    // Derives the WAR context path when a page omits the shared head fragment.
    function contextPathFromScript() {
        const scripts = Array.from(document.scripts);
        const apiScript = document.currentScript
            || scripts.find(script => new URL(script.src, document.baseURI).pathname.endsWith('/assets/js/api.js'));
        if (!apiScript?.src) return '';

        const scriptPath = new URL(apiScript.src, document.baseURI).pathname;
        return scriptPath.replace(/\/assets\/js\/api\.js$/, '').replace(/\/$/, '');
    }

    const configuredBase = baseMeta?.content || `${contextPathFromScript()}/api/v1`;
    const apiBase = configuredBase.replace(/\/$/, '');

    // Reads the ApiResponse message and string-list errors, plus plain-text failures.
    function errorDetails(body) {
        if (typeof body === 'string') return body.trim();
        if (!body || typeof body !== 'object') return '';

        const details = [];
        if (typeof body.message === 'string' && body.message.trim()) details.push(body.message.trim());

        const errors = body.errors;
        if (typeof errors === 'string' && errors.trim()) {
            details.push(errors.trim());
        } else if (Array.isArray(errors)) {
            errors.forEach(error => {
                if (typeof error === 'string' && error.trim()) details.push(error.trim());
                else if (error && typeof error === 'object') {
                    const field = typeof error.field === 'string' ? error.field : '';
                    const message = typeof error.message === 'string' ? error.message : '';
                    if (field || message) details.push([field, message].filter(Boolean).join(': '));
                }
            });
        }

        return details.join(' ');
    }

    /**
     * Sends a request to the configured API base and unwraps successful ApiResponse data.
     * FormData bodies retain browser-generated multipart headers; 204 responses return null.
     *
     * @param {string} path API resource path, with or without a leading slash
     * @param {RequestInit} options fetch options
     * @returns {Promise<unknown>} unwrapped response data or null for HTTP 204
     * @throws {Error} when the HTTP response fails or ApiResponse.success is false
     */
    async function request(path, options = {}) {
        const headers = new Headers(options.headers || {});
        const isFormData = typeof FormData !== 'undefined' && options.body instanceof FormData;
        if (options.body != null && !isFormData && !headers.has('Content-Type')) {
            headers.set('Content-Type', 'application/json');
        }

        const resourcePath = path.startsWith('/') ? path : `/${path}`;
        const response = await fetch(`${apiBase}${resourcePath}`, { ...options, headers });
        if (response.status === 204) return null;

        const text = await response.text();
        let body = null;
        if (text) {
            try {
                body = JSON.parse(text);
            } catch {
                body = text;
            }
        }

        const envelopeFailure = body && typeof body === 'object' && body.success === false;
        if (!response.ok || envelopeFailure) {
            const error = new Error(errorDetails(body) || `Request failed (${response.status})`);
            error.status = response.status;
            throw error;
        }

        if (body && typeof body === 'object' && body.success === true && Object.hasOwn(body, 'data')) {
            return body.data;
        }
        return body;
    }

    /** Downloads a binary response while applying the same API failure handling as request(). */
    async function requestBlob(path, options = {}) {
        const resourcePath = path.startsWith('/') ? path : `/${path}`;
        const response = await fetch(`${apiBase}${resourcePath}`, options);
        if (!response.ok) {
            const text = await response.text();
            let body = text;
            try { body = text ? JSON.parse(text) : null; } catch (_) { /* Keep plain-text API errors. */ }
            const error = new Error(errorDetails(body) || `Request failed (${response.status})`);
            error.status = response.status;
            throw error;
        }
        return response.blob();
    }

    /**
     * Builds query parameters for PageResult endpoints using zero-based pages.
     *
     * @param {number} page zero-based page index
     * @param {number} size maximum results per page
     * @param {Record<string, string|number|boolean|null|undefined>} filters optional endpoint filters
     * @returns {URLSearchParams} encoded page, size, and non-empty filters
     */
    function pageQuery(page = 0, size = 10, filters = {}) {
        const query = new URLSearchParams({ page: String(page), size: String(size) });
        Object.entries(filters).forEach(([key, value]) => {
            if (value !== null && value !== undefined && value !== '') query.set(key, String(value));
        });
        return query;
    }

    /**
     * Disables a submit control while a request is running and restores its original label afterward.
     *
     * @param {HTMLButtonElement|HTMLInputElement} control submit control
     * @param {boolean} loading whether the request is in progress
     * @param {string} loadingLabel temporary label shown during loading
     */
    function setLoading(control, loading, loadingLabel = 'Saving...') {
        if (!control.dataset.idleLabel) control.dataset.idleLabel = control.textContent;
        control.disabled = loading;
        control.textContent = loading ? loadingLabel : control.dataset.idleLabel;
    }

    global.StoreApi = Object.freeze({ basePath: apiBase, request, requestBlob, pageQuery, setLoading });
}(window));
