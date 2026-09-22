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

    function currentClientKey() {
        var params = new URLSearchParams(window.location.search);
        var urlKey = params.get(PARAM);
        if (urlKey) {
            return urlKey;
        }
        try {
            return window.sessionStorage.getItem(PARAM);
        } catch (e) {
            return null;
        }
    }

    function withClientKey(path) {
        var url = new URL(path, window.location.origin);
        var key = currentClientKey();
        if (key) {
            url.searchParams.set(PARAM, key);
        }
        return url.pathname + url.search + url.hash;
    }

    function setupChatNotificationBell() {
        var adminUser = document.querySelector('.admin-user');
        if (!adminUser || adminUser.querySelector('[data-chat-notification-bell]')) {
            return;
        }

        var bell = document.createElement('div');
        bell.className = 'chat-notification';
        bell.setAttribute('data-chat-notification-bell', 'true');
        bell.innerHTML = ''
            + '<button type="button" class="chat-notification-button" title="Thông báo tin nhắn">'
            + '  <i class="bi bi-bell"></i>'
            + '  <strong class="chat-notification-count" hidden>0</strong>'
            + '</button>'
            + '<div class="chat-notification-menu" hidden>'
            + '  <div class="chat-notification-head"><strong>Thông báo</strong><span>0 tin mới</span></div>'
            + '  <div class="chat-notification-list"><div class="chat-notification-empty">Chưa có tin nhắn mới.</div></div>'
            + '</div>';
        adminUser.insertBefore(bell, adminUser.firstChild);

        var button = bell.querySelector('.chat-notification-button');
        var countBadge = bell.querySelector('.chat-notification-count');
        var menu = bell.querySelector('.chat-notification-menu');
        var headCount = bell.querySelector('.chat-notification-head span');
        var list = bell.querySelector('.chat-notification-list');

        function formatCount(count) {
            return count > 9 ? '9+' : String(count);
        }

        function render(data) {
            var notifications = data && Array.isArray(data.notifications) ? data.notifications : [];
            var totalUnread = Number(data && data.unreadCount || 0);
            countBadge.hidden = totalUnread <= 0;
            countBadge.textContent = formatCount(totalUnread);
            headCount.textContent = totalUnread + ' tin mới';
            list.innerHTML = '';

            if (notifications.length === 0) {
                var empty = document.createElement('div');
                empty.className = 'chat-notification-empty';
                empty.textContent = 'Chưa có thông báo mới.';
                list.appendChild(empty);
                return;
            }

            notifications.slice(0, 8).forEach(function (notification) {
                var link = document.createElement('a');
                link.className = 'chat-notification-item';
                link.href = withClientKey(notification.url || '/admin/chat');
                if (notification.id) {
                    link.setAttribute('data-notification-id', notification.id);
                }

                var title = document.createElement('strong');
                title.textContent = notification.title || 'Thông báo';
                var meta = document.createElement('span');
                meta.textContent = notification.content || '';

                link.appendChild(title);
                link.appendChild(meta);
                list.appendChild(link);
            });
        }

        function refresh() {
            fetch(withClientKey('/admin/thong-bao'), {
                cache: 'no-store',
                credentials: 'same-origin',
                headers: { 'Accept': 'application/json' }
            })
                    .then(function (response) { return response.ok ? response.json() : null; })
                    .then(function (data) {
                        render(data);
                    })
                    .catch(function () {});
        }

        button.addEventListener('click', function (event) {
            event.stopPropagation();
            menu.hidden = !menu.hidden;
            refresh();
        });
        document.addEventListener('click', function (event) {
            if (!bell.contains(event.target)) {
                menu.hidden = true;
            }
        });
        list.addEventListener('click', function (event) {
            var item = event.target.closest('[data-notification-id]');
            if (!item) {
                return;
            }
            event.preventDefault();
            fetch(withClientKey('/admin/thong-bao/' + encodeURIComponent(item.getAttribute('data-notification-id')) + '/doc'), {
                cache: 'no-store',
                credentials: 'same-origin',
                headers: { 'Accept': 'application/json' }
            }).finally(function () {
                window.location.href = item.href;
            });
        });

        refresh();
        window.setInterval(refresh, 2000);
    }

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
        if (document.readyState === 'loading') {
            document.addEventListener('DOMContentLoaded', setupChatNotificationBell);
        } else {
            setupChatNotificationBell();
        }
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
            var existingInput = form.querySelector('input[name="' + PARAM + '"]');
            if (existingInput) {
                existingInput.value = key;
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
        document.addEventListener('DOMContentLoaded', function () {
            decorate();
            setupChatNotificationBell();
        });
    } else {
        decorate();
        setupChatNotificationBell();
    }

    // Khi gg-spa.js thay nội dung tại chỗ (không reload), các link/form mới
    // sinh ra phải được gắn lại clientKey — nếu không request sẽ thiếu key
    // và server rơi về phiên đăng nhập gần nhất (nhảy tab). Đăng ký lắng nghe
    // sự kiện swap + expose key cho gg-spa dùng khi build URL fetch.
    // Keep a guest cart during navigation inside the shop, then clear it only
    // when the guest actually closes or leaves the shop. Capture handlers run
    // before pagehide, including regular form submits such as adding to cart.
    var isInternalNavigation = false;

    function isCurrentSiteNavigation(rawUrl) {
        if (!rawUrl || rawUrl.charAt(0) === '#') {
            return false;
        }
        try {
            return new URL(rawUrl, window.location.origin).origin === window.location.origin;
        } catch (e) {
            return false;
        }
    }

    document.addEventListener('click', function (event) {
        var link = event.target.closest ? event.target.closest('a[href]') : null;
        if (!link || link.target === '_blank' || link.hasAttribute('download')) {
            return;
        }
        if (isCurrentSiteNavigation(link.getAttribute('href'))) {
            isInternalNavigation = true;
        }
    }, true);

    document.addEventListener('submit', function (event) {
        var form = event.target;
        if (!form || form.target === '_blank') {
            return;
        }
        if (isCurrentSiteNavigation(form.getAttribute('action') || window.location.pathname)) {
            isInternalNavigation = true;
        }
    }, true);

    window.addEventListener('pagehide', function (event) {
        if (event.persisted || isInternalNavigation) {
            return;
        }
        var csrfInput = document.querySelector('input[name="_csrf"]');
        if (!csrfInput || !csrfInput.value) {
            return;
        }
        fetch(withClientKey('/khach-hang/gio-hang/ket-thuc-phien'), {
            method: 'POST',
            credentials: 'same-origin',
            keepalive: true,
            headers: {
                'X-CSRF-TOKEN': csrfInput.value,
                'X-Shopping-Client-Key': key
            }
        }).catch(function () {
            // The page is being closed, so there is nothing to display here.
        });
    });

    window.ggPortalTab = { key: key, decorate: decorate };
    document.addEventListener('gg:spa:load', function () {
        isInternalNavigation = false;
        decorate();
    });
})();
