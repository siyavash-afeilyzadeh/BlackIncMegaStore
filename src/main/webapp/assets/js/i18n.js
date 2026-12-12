(function (global, document) {
    'use strict';

    const supportedLanguages = new Set(['en', 'fa']);
    const dictionaries = { en: {}, fa: {} };
    const warnedKeys = new Set();
    const storageKey = 'blackinc-language';
    let currentLanguage = 'en';
    let initialized = false;

    function isLocalDevelopment() {
        return ['localhost', '127.0.0.1', '::1', '[::1]'].includes(global.location.hostname);
    }

    function warnMissing(language, key) {
        const warningKey = `${language}:${key}`;
        if (isLocalDevelopment() && !warnedKeys.has(warningKey)) {
            warnedKeys.add(warningKey);
            console.warn(`Missing ${language} translation: ${key}`);
        }
    }

    function lookup(key, language = currentLanguage) {
        const selected = dictionaries[language]?.[key];
        if (typeof selected === 'string') return selected;
        warnMissing(language, key);
        const english = dictionaries.en[key];
        return typeof english === 'string' ? english : null;
    }

    function parametersFor(element) {
        if (!element.dataset.i18nParams) return {};
        try {
            return JSON.parse(element.dataset.i18nParams);
        } catch (error) {
            if (isLocalDevelopment()) console.warn('Invalid data-i18n-params JSON', error);
            return {};
        }
    }

    function interpolate(template, parameters) {
        return template.replace(/\{([\w]+)\}/g, (match, name) => {
            if (!Object.prototype.hasOwnProperty.call(parameters, name)) return match;
            const value = String(parameters[name]);
            return currentLanguage === 'fa' ? `\u2068${value}\u2069` : value;
        });
    }

    function translateElement(element) {
        const parameters = parametersFor(element);
        const textKey = element.dataset.i18n;
        if (textKey) {
            const message = lookup(textKey);
            if (message !== null) element.textContent = interpolate(message, parameters);
        }

        [
            ['data-i18n-placeholder', 'placeholder'],
            ['data-i18n-aria-label', 'aria-label'],
            ['data-i18n-title', 'title']
        ].forEach(([keyAttribute, targetAttribute]) => {
            const key = element.getAttribute(keyAttribute);
            if (!key) return;
            const message = lookup(key);
            if (message !== null) element.setAttribute(targetAttribute, interpolate(message, parameters));
        });
    }

    function apply(root = document) {
        const selector = '[data-i18n], [data-i18n-placeholder], [data-i18n-aria-label], [data-i18n-title]';
        const elements = [];
        if (root instanceof Element && root.matches(selector)) elements.push(root);
        if (root.querySelectorAll) elements.push(...root.querySelectorAll(selector));
        elements.forEach(translateElement);

        const languageSelect = document.getElementById('app-language-select');
        if (languageSelect) languageSelect.value = currentLanguage;
    }

    function setLanguage(language, persist = true) {
        currentLanguage = supportedLanguages.has(language) ? language : 'en';
        const root = document.documentElement;
        root.lang = currentLanguage;
        root.dir = currentLanguage === 'fa' ? 'rtl' : 'ltr';

        if (persist) {
            try {
                global.localStorage.setItem(storageKey, currentLanguage);
            } catch (_) {
                // Keep the current page usable when browser storage is unavailable.
            }
        }

        apply(document);
        root.removeAttribute('data-i18n-pending');
        if (initialized) {
            document.dispatchEvent(new CustomEvent('languagechange', {
                detail: { language: currentLanguage }
            }));
        }
        return currentLanguage;
    }

    function register(language, dictionary) {
        if (!supportedLanguages.has(language)) {
            throw new TypeError(`Unsupported translation language: ${language}`);
        }
        Object.assign(dictionaries[language], dictionary);
        if (initialized && language === currentLanguage) apply(document);
    }

    function initialize() {
        const rootLanguage = document.documentElement.lang;
        currentLanguage = supportedLanguages.has(rootLanguage) ? rootLanguage : 'en';
        initialized = true;
        apply(document);

        const languageSelect = document.getElementById('app-language-select');
        if (languageSelect) {
            languageSelect.value = currentLanguage;
            languageSelect.addEventListener('change', () => setLanguage(languageSelect.value));
        }

        global.addEventListener('storage', event => {
            if (event.key !== storageKey) return;
            setLanguage(event.newValue, false);
        });

        document.documentElement.removeAttribute('data-i18n-pending');
        document.dispatchEvent(new CustomEvent('languagechange', {
            detail: { language: currentLanguage }
        }));
    }

    global.StoreI18n = Object.freeze({
        get language() { return currentLanguage; },
        get locale() { return currentLanguage === 'fa' ? 'fa-IR' : 'en'; },
        get direction() { return currentLanguage === 'fa' ? 'rtl' : 'ltr'; },
        has: key => lookup(key) !== null,
        t(key, parameters = {}, fallback) {
            const message = lookup(key);
            return message === null ? (fallback ?? key) : interpolate(message, parameters);
        },
        apply,
        register,
        setLanguage
    });

    document.addEventListener('DOMContentLoaded', initialize, { once: true });
}(window, document));
