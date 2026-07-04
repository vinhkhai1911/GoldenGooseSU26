/*
 * Per-tab session keeper.
 *
 * Every browser tab shares one JSESSIONID cookie, so the server tells tabs apart
 * by a unique "clientKey" carried in the URL. This script keeps that key stable
 * for the tab and threads it through every same-origin link and form, so that:
 *   - refreshing a page reloads THIS tab's own account (not the most recent login)
 *   - navigating around keeps each tab on its own account.
 *
 * The login page mints a brand-new key per login (see auth/login.html); this
 * script must NOT be included there.
 */
(function () {
    var PARAM = 'clientKey';

    // Resolve this tab's key: the URL wins (set by login + server redirects),
    // otherwise the per-tab sessionStorage value. We deliberately DO NOT mint a
    // new key here: a brand-new key is only created on the login page. For an
    // anonymous visitor with no key yet, the server falls back to its own
    // session-based key, so we leave the page untouched to keep that consistent
    // (e.g. so a guest cart survives a refresh).
    var params = new URLSearchParams(window.location.search);
    var urlKey = params.get(PARAM);
    var storedKey = null;
    try {
        storedKey = window.sessionStorage.getItem(PARAM);
    } catch (e) {
        storedKey = null;
    }
    var key = urlKey || storedKey;
    if (!key) {
        return;
    }

    try {
        window.sessionStorage.setItem(PARAM, key);
    } catch (e) {
        // sessionStorage unavailable (private mode) - URL threading still works.
    }

    // Make sure the address bar carries the key so a manual refresh keeps this
    // tab's account (the server reads clientKey from the query string).
    if (urlKey !== key) {
        params.set(PARAM, key);
        window.history.replaceState(
            null,
            '',
            window.location.pathname + '?' + params.toString() + window.location.hash);
    }

    function isSameOrigin(url) {
        return url.origin === window.location.origin;
    }

    function decorate() {
        // Thread the key through every same-origin link.
        document.querySelectorAll('a[href]').forEach(function (link) {
            var href = link.getAttribute('href');
            if (!href) {
                return;
            }
            var lower = href.toLowerCase();
            if (href.charAt(0) === '#'
                || lower.indexOf('mailto:') === 0
                || lower.indexOf('tel:') === 0
                || lower.indexOf('javascript:') === 0) {
                return;
            }
            var url;
            try {
                url = new URL(href, window.location.origin);
            } catch (e) {
                return;
            }
            if (!isSameOrigin(url) || url.searchParams.get(PARAM)) {
                return;
            }
            url.searchParams.set(PARAM, key);
            link.setAttribute('href', url.pathname + url.search + url.hash);
        });

        // Thread the key through every form (hidden field) unless one is present.
        document.querySelectorAll('form').forEach(function (form) {
            if (form.querySelector('input[name="' + PARAM + '"]')) {
                return;
            }
            var input = document.createElement('input');
            input.type = 'hidden';
            input.name = PARAM;
            input.value = key;
            form.appendChild(input);
        });
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', decorate);
    } else {
        decorate();
    }
})();
