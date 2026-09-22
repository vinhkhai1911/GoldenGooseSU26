(function () {
    if (document.querySelector('[data-shopping-chatbot]')) {
        return;
    }

    var PARAM = 'clientKey';
    var activeMode = 'bot';
    var canChatAdmin = false;
    var historyLoaded = {
        bot: false,
        admin: false
    };
    var historySignature = {
        bot: '',
        admin: ''
    };
    var messageVersion = {
        bot: 0,
        admin: 0
    };
    var root = document.createElement('div');
    root.className = 'shopping-chatbot';
    root.setAttribute('data-shopping-chatbot', 'true');

    var toggle = document.createElement('button');
    toggle.type = 'button';
    toggle.className = 'shopping-chatbot-toggle';
    toggle.innerHTML = '<i class="bi bi-stars"></i><span>Gợi ý & hỗ trợ</span><strong class="chatbot-unread-badge" hidden>0</strong>';

    var panel = document.createElement('section');
    panel.className = 'shopping-chatbot-panel';
    panel.setAttribute('aria-hidden', 'true');
    panel.innerHTML = ''
        + '<header class="chatbot-header">'
        + '  <div><strong>Gold Goose Chat</strong><span>Chatbot và Gold Goose được tách riêng</span></div>'
        + '  <button type="button" class="chatbot-close" aria-label="Đóng chat"><i class="bi bi-x-lg"></i></button>'
        + '</header>'
        + '<div class="chatbot-tabs">'
        + '  <button type="button" class="is-active" data-chatbot-mode="bot">Chatbot</button>'
        + '  <button type="button" data-chatbot-mode="admin">Nhắn Gold Goose</button>'
        + '</div>'
        + '<div class="chatbot-split">'
        + '  <section class="chatbot-pane is-active" data-chatbot-pane="bot">'
        + '    <div class="chatbot-pane-head"><strong><i class="bi bi-stars"></i> Chatbot</strong><span>Gợi ý sản phẩm, giỏ hàng, đơn hàng</span></div>'
        + '    <div class="chatbot-messages" data-chatbot-messages="bot" aria-live="polite"></div>'
        + '    <div class="chatbot-quick-actions">'
        + '      <button type="button" data-chatbot-sample="Gợi ý giá tốt">Giá tốt</button>'
        + '      <button type="button" data-chatbot-sample="Nike dưới 5 triệu">Nike dưới 5 triệu</button>'
        + '      <button type="button" data-chatbot-sample="Giỏ hàng của tôi có gì?">Giỏ hàng</button>'
        + '      <button type="button" data-chatbot-sample="Trạng thái đơn hàng của tôi">Đơn hàng</button>'
        + '    </div>'
        + '    <form class="chatbot-form" data-chatbot-form="bot">'
        + '      <input name="message" type="text" autocomplete="off" placeholder="Nhập hãng, màu, size, giỏ hàng, đơn hàng...">'
        + '      <button type="submit"><i class="bi bi-send"></i></button>'
        + '    </form>'
        + '  </section>'
        + '  <section class="chatbot-pane" data-chatbot-pane="admin">'
        + '    <div class="chatbot-pane-head"><strong><i class="bi bi-headset"></i> Nhắn Gold Goose</strong><span>Gold Goose sẽ xem và phản hồi tại đây</span></div>'
        + '    <div class="chatbot-messages" data-chatbot-messages="admin" aria-live="polite"></div>'
        + '    <form class="chatbot-form" data-chatbot-form="admin">'
        + '      <input name="message" type="text" autocomplete="off" placeholder="Nhập nội dung cần Gold Goose hỗ trợ...">'
        + '      <button type="submit"><i class="bi bi-send"></i></button>'
        + '    </form>'
        + '  </section>'
        + '</div>'
        + '<p class="chatbot-admin-lock" hidden>Đăng nhập tài khoản khách hàng để nhắn Gold Goose.</p>';

    root.appendChild(toggle);
    root.appendChild(panel);
    document.body.appendChild(root);

    var closeButton = panel.querySelector('.chatbot-close');
    var messagesByMode = {
        bot: panel.querySelector('[data-chatbot-messages="bot"]'),
        admin: panel.querySelector('[data-chatbot-messages="admin"]')
    };
    var formsByMode = {
        bot: panel.querySelector('[data-chatbot-form="bot"]'),
        admin: panel.querySelector('[data-chatbot-form="admin"]')
    };
    var inputsByMode = {
        bot: formsByMode.bot.querySelector('input[name="message"]'),
        admin: formsByMode.admin.querySelector('input[name="message"]')
    };
    var adminPane = panel.querySelector('[data-chatbot-pane="admin"]');
    var adminLock = panel.querySelector('.chatbot-admin-lock');
    var modeButtons = panel.querySelectorAll('[data-chatbot-mode]');
    var unreadBadge = toggle.querySelector('.chatbot-unread-badge');
    var customerBell = null;
    var customerBellBadge = null;
    var customerBellMenu = null;
    var latestUnreadCount = 0;
    var latestNotifications = [];

    function setupCustomerBell() {
        if (customerBell) {
            return;
        }
        var shopNav = document.querySelector('.shop-nav');
        if (!shopNav) {
            return;
        }
        customerBell = document.createElement('button');
        customerBell.type = 'button';
        customerBell.className = 'customer-chat-bell';
        customerBell.hidden = true;
        customerBell.title = 'Thông báo';
        customerBell.innerHTML = '<i class="bi bi-bell"></i><strong class="customer-chat-bell-count" hidden>0</strong>';
        customerBellBadge = customerBell.querySelector('.customer-chat-bell-count');
        customerBellMenu = document.createElement('div');
        customerBellMenu.className = 'customer-chat-notification-menu';
        customerBellMenu.hidden = true;
        customerBellMenu.innerHTML = ''
            + '<div class="customer-chat-notification-head"><strong>Thông báo</strong><span>0 tin mới</span></div>'
            + '<div class="customer-chat-notification-list">'
            + '  <div class="customer-chat-notification-empty">Chưa có thông báo mới.</div>'
            + '</div>';
        customerBell.addEventListener('click', function (event) {
            event.stopPropagation();
            customerBellMenu.hidden = !customerBellMenu.hidden;
        });
        customerBellMenu.addEventListener('click', function (event) {
            var item = event.target.closest('[data-open-admin-chat]');
            if (item) {
                setMode('admin');
                setOpen(true);
                focusInput('admin');
                customerBellMenu.hidden = true;
                return;
            }
            var notificationLink = event.target.closest('[data-notification-id]');
            if (!notificationLink) {
                return;
            }
            event.preventDefault();
            var id = notificationLink.getAttribute('data-notification-id');
            fetch(withClientKey('/mua-hang/thong-bao/' + encodeURIComponent(id) + '/doc'), {
                cache: 'no-store',
                headers: { 'Accept': 'application/json' }
            }).finally(function () {
                window.location.href = notificationLink.href;
            });
        });
        document.addEventListener('click', function (event) {
            if (!customerBell.contains(event.target) && !customerBellMenu.contains(event.target)) {
                customerBellMenu.hidden = true;
            }
        });
        shopNav.appendChild(customerBell);
        shopNav.appendChild(customerBellMenu);
    }

    function getClientKey() {
        var params = new URLSearchParams(window.location.search);
        var key = params.get(PARAM);
        if (key) {
            return key;
        }
        try {
            return window.sessionStorage.getItem(PARAM);
        } catch (e) {
            return null;
        }
    }

    function suggestionCacheKey() {
        return 'shoppingChatbotSuggestions:' + (getClientKey() || 'guest');
    }

    function botSessionKey() {
        return 'shoppingChatbotSession:' + (getClientKey() || 'guest');
    }

    function readBotSession() {
        try {
            var raw = window.sessionStorage.getItem(botSessionKey());
            var parsed = raw ? JSON.parse(raw) : [];
            return Array.isArray(parsed) ? parsed : [];
        } catch (e) {
            return [];
        }
    }

    function writeBotSession(entries) {
        try {
            window.sessionStorage.setItem(botSessionKey(), JSON.stringify(entries.slice(-80)));
        } catch (e) {
            // Chat still works if session storage is unavailable.
        }
    }

    function rememberBotSessionMessage(sender, content, statusLabel, suggestions) {
        var entries = readBotSession();
        entries.push({
            sender: sender,
            content: content || '',
            statusLabel: statusLabel || '',
            suggestions: Array.isArray(suggestions) ? suggestions : []
        });
        writeBotSession(entries);
    }

    function renderBotSession() {
        var sessionMessages = readBotSession();
        var messages = messagesByMode.bot;
        if (!messages) {
            return;
        }
        messages.innerHTML = '';
        if (sessionMessages.length === 0) {
            appendMessage('bot', 'bot', 'Chào bạn, mình có thể gợi ý sneaker theo hãng, màu, size, khoảng giá; hoặc hỏi về giỏ hàng, đơn hàng.');
            return;
        }
        sessionMessages.forEach(function (message) {
            var type = message.sender === 'CUSTOMER' ? 'user' : 'bot';
            appendMessage('bot', type, message.content || '', message.statusLabel || '');
            if (message.sender === 'BOT') {
                renderSuggestions('bot', message.suggestions);
            }
        });
    }

    function readSuggestionCache() {
        try {
            var raw = window.sessionStorage.getItem(suggestionCacheKey());
            var parsed = raw ? JSON.parse(raw) : [];
            return Array.isArray(parsed) ? parsed : [];
        } catch (e) {
            return [];
        }
    }

    function writeSuggestionCache(entries) {
        try {
            window.sessionStorage.setItem(suggestionCacheKey(), JSON.stringify(entries.slice(-40)));
        } catch (e) {
            // Storage can be unavailable in private browsing; chat still works without cached cards.
        }
    }

    function rememberSuggestions(question, answer, suggestions) {
        if (!suggestions || suggestions.length === 0) {
            return;
        }
        var entries = readSuggestionCache();
        entries.push({
            question: question || '',
            answer: answer || '',
            suggestions: suggestions
        });
        writeSuggestionCache(entries);
    }

    function cachedSuggestionsForHistory(messages, botIndex) {
        var cache = readSuggestionCache();
        var botMessages = messages.filter(function (message) {
            return message.sender === 'BOT';
        });
        var botMessage = botMessages[botIndex];
        if (!botMessage) {
            return [];
        }
        var sameAnswerBefore = botMessages.slice(0, botIndex + 1).filter(function (message) {
            return (message.content || '') === (botMessage.content || '');
        }).length - 1;
        var matchingEntries = cache.filter(function (entry) {
            return entry && entry.answer === (botMessage.content || '') && Array.isArray(entry.suggestions);
        });
        if (matchingEntries.length > sameAnswerBefore) {
            return matchingEntries[sameAnswerBefore].suggestions;
        }
        return matchingEntries.length ? matchingEntries[matchingEntries.length - 1].suggestions : [];
    }

    function clearSuggestionCache() {
        try {
            Object.keys(window.sessionStorage).forEach(function (key) {
                if (key.indexOf('shoppingChatbotSuggestions:') === 0
                        || key.indexOf('shoppingChatbotSession:') === 0) {
                    window.sessionStorage.removeItem(key);
                }
            });
        } catch (e) {
            // Ignore storage cleanup failures.
        }
    }

    function endpoint(path) {
        var url = new URL(path, window.location.origin);
        var clientKey = getClientKey();
        if (clientKey) {
            url.searchParams.set(PARAM, clientKey);
        }
        return url;
    }

    function setUnreadCount(count) {
        var unreadCount = Number(count || 0);
        latestUnreadCount = unreadCount;
        if (unreadBadge) {
            unreadBadge.hidden = unreadCount <= 0;
            unreadBadge.textContent = String(unreadCount);
        }
        if (customerBellBadge) {
            customerBellBadge.hidden = unreadCount <= 0;
            customerBellBadge.textContent = String(unreadCount);
        }
        modeButtons.forEach(function (button) {
            if (button.getAttribute('data-chatbot-mode') === 'admin') {
                button.textContent = unreadCount > 0 ? 'Nhắn Gold Goose (' + unreadCount + ')' : 'Nhắn Gold Goose';
            }
        });
        panel.classList.toggle('has-admin-unread', unreadCount > 0);
        renderCustomerBellMenu();
    }

    function renderCustomerBellMenu() {
        if (!customerBellMenu) {
            return;
        }
        var headCount = customerBellMenu.querySelector('.customer-chat-notification-head span');
        var list = customerBellMenu.querySelector('.customer-chat-notification-list');
        if (headCount) {
            headCount.textContent = latestUnreadCount + ' tin mới';
        }
        if (!list) {
            return;
        }
        list.innerHTML = '';
        if (!latestNotifications.length) {
            var empty = document.createElement('div');
            empty.className = 'customer-chat-notification-empty';
            empty.textContent = 'Chưa có thông báo mới.';
            list.appendChild(empty);
            return;
        }
        latestNotifications.forEach(function (notification) {
            var isChat = notification.type === 'CHAT';
            var item = document.createElement(isChat ? 'button' : 'a');
            item.className = 'customer-chat-notification-item';
            if (isChat) {
                item.type = 'button';
                item.setAttribute('data-open-admin-chat', 'true');
            } else {
                item.href = withClientKey(notification.url || '/khach-hang/don-hang');
                if (notification.id) {
                    item.setAttribute('data-notification-id', notification.id);
                }
            }
            item.innerHTML = ''
                + '<strong>' + escapeHtml(notification.title || 'Thông báo') + '</strong>'
                + '<span>' + escapeHtml(notification.content || '') + '</span>'
                + '<small>' + (isChat ? 'Xem tin nhắn' : 'Xem chi tiết') + '</small>';
            list.appendChild(item);
        });
    }

    function loadStatus() {
        var url = endpoint('/mua-hang/thong-bao');
        fetch(url.pathname + url.search, { cache: 'no-store', headers: { 'Accept': 'application/json' } })
                .then(function (response) { return response.ok ? response.json() : null; })
                .then(function (data) {
                    canChatAdmin = Boolean(data && data.canChatAdmin);
                    latestNotifications = data && Array.isArray(data.notifications) ? data.notifications : [];
                    setUnreadCount(data ? data.unreadCount : 0);
                    setAdminEnabled(canChatAdmin);
                    if (customerBell) {
                        customerBell.hidden = !canChatAdmin && latestNotifications.length === 0;
                    }
                })
                .catch(function () {
                    canChatAdmin = false;
                    latestNotifications = [];
                    setUnreadCount(0);
                    setAdminEnabled(false);
                    if (customerBell) {
                        customerBell.hidden = true;
                    }
                });
    }

    function withClientKey(path) {
        var url = endpoint(path);
        return url.pathname + url.search;
    }

    function escapeHtml(value) {
        return String(value)
                .replace(/&/g, '&amp;')
                .replace(/</g, '&lt;')
                .replace(/>/g, '&gt;')
                .replace(/"/g, '&quot;')
                .replace(/'/g, '&#39;');
    }

    function setOpen(open) {
        root.classList.toggle('is-open', open);
        panel.setAttribute('aria-hidden', open ? 'false' : 'true');
        if (open) {
            loadHistory(activeMode, historyLoaded[activeMode]);
            focusInput(activeMode);
        }
    }

    function focusInput(mode) {
        var input = inputsByMode[mode] || inputsByMode.bot;
        if (input && !input.disabled) {
            input.focus();
        }
    }

    function setAdminEnabled(enabled) {
        adminPane.classList.toggle('is-locked', !enabled);
        formsByMode.admin.hidden = !enabled;
        adminLock.hidden = enabled;
        inputsByMode.admin.disabled = !enabled;
        formsByMode.admin.querySelector('button').disabled = !enabled;
        if (!enabled && activeMode === 'admin') {
            setMode('bot');
        }
        if (!historyLoaded.admin) {
            renderHistory('admin', { messages: [] }, true);
        }
    }

    function activateMode(mode) {
        activeMode = mode;
        modeButtons.forEach(function (button) {
            button.classList.toggle('is-active', button.getAttribute('data-chatbot-mode') === mode);
        });
        panel.querySelectorAll('[data-chatbot-pane]').forEach(function (pane) {
            pane.classList.toggle('is-active', pane.getAttribute('data-chatbot-pane') === mode);
        });
    }

    function setMode(mode) {
        activateMode(mode);
        if (mode === 'admin' && !canChatAdmin) {
            renderHistory('admin', { messages: [] }, true);
        } else {
            loadHistory(mode, historyLoaded[mode]);
        }
        focusInput(mode);
    }

    function appendMessage(mode, type, text, statusLabel) {
        var messages = messagesByMode[mode];
        if (!messages) {
            return;
        }
        var bubble = document.createElement('div');
        bubble.className = 'chatbot-message ' + type;
        var content = document.createElement('span');
        content.textContent = text;
        bubble.appendChild(content);
        if (statusLabel) {
            var status = document.createElement('small');
            status.className = 'chatbot-message-status';
            status.textContent = statusLabel;
            bubble.appendChild(status);
        }
        messages.appendChild(bubble);
        messages.scrollTop = messages.scrollHeight;
    }

    function historyMessages(history) {
        return history && Array.isArray(history.messages) ? history.messages : [];
    }

    function renderHistory(mode, history, force) {
        var currentMessages = historyMessages(history);
        var signature = currentMessages.map(function (message) { return message.id; }).join('|');
        if (!force && signature === historySignature[mode]) {
            return;
        }
        historySignature[mode] = signature;
        var messages = messagesByMode[mode];
        if (!messages) {
            return;
        }
        messages.innerHTML = '';
        if (currentMessages.length === 0) {
            if (mode === 'admin') {
                appendMessage('admin', 'admin', canChatAdmin
                    ? 'Bạn nhập nội dung cần hỗ trợ, Gold Goose sẽ phản hồi trong khung này.'
                    : 'Đăng nhập tài khoản khách hàng để nhắn Gold Goose.');
                return;
            }
            appendMessage('bot', 'bot', 'Chào bạn, mình có thể gợi ý sneaker theo hãng, màu, size, khoảng giá; hoặc hỏi về giỏ hàng, đơn hàng.');
            return;
        }
        var botIndex = 0;
        currentMessages.forEach(function (message) {
            var type = message.sender === 'CUSTOMER' ? 'user' : (message.sender === 'ADMIN' ? 'admin' : 'bot');
            var statusLabel = type === 'user' ? message.statusLabel : '';
            appendMessage(mode, type, message.content || '', statusLabel);
            if (mode === 'bot' && message.sender === 'BOT') {
                renderSuggestions(mode, cachedSuggestionsForHistory(currentMessages, botIndex));
                botIndex++;
            }
        });
    }

    function loadHistory(mode, silent) {
        if (mode === 'bot') {
            historyLoaded.bot = true;
            renderBotSession();
            return;
        }
        var url = endpoint(mode === 'admin'
            ? '/mua-hang/chatbot/admin/lich-su'
            : '/mua-hang/chatbot/lich-su');
        var messages = messagesByMode[mode];
        if (!messages) {
            return;
        }
        var expectedVersion = messageVersion[mode];
        if (!silent) {
            messages.innerHTML = '';
            appendMessage(mode, mode === 'admin' ? 'admin' : 'bot', 'Đang tải lịch sử...');
        }
        fetch(url.pathname + url.search, { cache: 'no-store', headers: { 'Accept': 'application/json' } })
                .then(function (response) { return response.ok ? response.json() : null; })
                .then(function (data) {
                    if (expectedVersion !== messageVersion[mode]) {
                        return;
                    }
                    historyLoaded[mode] = true;
                    renderHistory(mode, data, !silent);
                    if (mode === 'admin') {
                        loadStatus();
                    }
                })
                .catch(function () {
                    if (expectedVersion !== messageVersion[mode]) {
                        return;
                    }
                    historyLoaded[mode] = true;
                    messages.innerHTML = '';
                    appendMessage(mode, mode === 'admin' ? 'admin' : 'bot', 'Chat đang hơi bận. Bạn thử lại sau ít phút nhé.');
                });
    }

    function formatCurrency(value) {
        var numericValue = Number(value || 0);
        return new Intl.NumberFormat('vi-VN').format(numericValue) + ' đ';
    }

    function absoluteUrl(path) {
        if (!path) {
            return '';
        }
        try {
            return new URL(path, window.location.origin).toString();
        } catch (e) {
            return '';
        }
    }

    function renderSuggestions(mode, suggestions) {
        if (!suggestions || suggestions.length === 0) {
            return;
        }
        var messages = messagesByMode[mode];
        if (!messages) {
            return;
        }
        var list = document.createElement('div');
        list.className = 'chatbot-suggestions';
        suggestions.forEach(function (suggestion) {
            var link = document.createElement('a');
            link.className = 'chatbot-suggestion';
            link.href = withClientKey(suggestion.productUrl || '/mua-hang/san-pham');

            var media = document.createElement('div');
            media.className = 'chatbot-suggestion-media';
            if (suggestion.imageUrl) {
                var image = document.createElement('img');
                image.src = absoluteUrl(suggestion.imageUrl);
                image.alt = suggestion.productName || 'Sản phẩm';
                image.loading = 'lazy';
                media.appendChild(image);
            } else {
                media.innerHTML = '<i class="bi bi-image"></i>';
            }

            var body = document.createElement('div');
            body.className = 'chatbot-suggestion-body';
            var category = document.createElement('span');
            category.className = 'chatbot-suggestion-category';
            category.textContent = suggestion.categoryName || 'Sneaker';
            var title = document.createElement('strong');
            title.textContent = suggestion.productName || 'Sản phẩm';
            var meta = document.createElement('span');
            meta.className = 'chatbot-suggestion-meta';
            meta.textContent = suggestion.variantSummary || 'Biến thể phù hợp';
            var foot = document.createElement('div');
            foot.className = 'chatbot-suggestion-foot';
            var price = document.createElement('small');
            price.textContent = formatCurrency(suggestion.price);
            var stock = document.createElement('em');
            stock.textContent = 'Còn ' + (suggestion.stock || 0);
            foot.appendChild(price);
            foot.appendChild(stock);

            body.appendChild(category);
            body.appendChild(title);
            body.appendChild(meta);
            body.appendChild(foot);
            link.appendChild(media);
            link.appendChild(body);
            list.appendChild(link);
        });
        messages.appendChild(list);
        messages.scrollTop = messages.scrollHeight;
    }

    function setLoading(mode, loading) {
        var form = formsByMode[mode];
        var input = inputsByMode[mode];
        if (!form || !input) {
            return;
        }
        form.querySelector('button').disabled = loading || (mode === 'admin' && !canChatAdmin);
        input.disabled = loading || (mode === 'admin' && !canChatAdmin);
    }

    function requestBot(cleanMessage) {
        var url = endpoint('/mua-hang/chatbot/goi-y');
        url.searchParams.set('message', cleanMessage);
        return fetch(url.pathname + url.search, { headers: { 'Accept': 'application/json' } });
    }

    function requestAdmin(cleanMessage) {
        if (!canChatAdmin) {
            return Promise.reject(new Error('Khách vãng lai không được nhắn Gold Goose'));
        }
        var url = endpoint('/mua-hang/chatbot/admin/gui');
        url.searchParams.set('message', cleanMessage);
        return fetch(url.pathname + url.search, { headers: { 'Accept': 'application/json' } });
    }

    function ask(mode, message) {
        var cleanMessage = (message || '').trim();
        if (!cleanMessage) {
            return;
        }
        var input = inputsByMode[mode];
        messageVersion[mode] += 1;
        appendMessage(mode, 'user', cleanMessage);
        if (mode === 'bot') {
            rememberBotSessionMessage('CUSTOMER', cleanMessage, 'Đã gửi', []);
        }
        input.value = '';
        setLoading(mode, true);

        var request = mode === 'admin' ? requestAdmin(cleanMessage) : requestBot(cleanMessage);
        request
                .then(function (response) {
                    if (!response.ok) {
                        throw new Error('Không gọi được chatbot');
                    }
                    return response.json();
                })
                .then(function (data) {
                    if (mode === 'admin' && data.history && data.history.length) {
                        renderHistory('admin', { messages: data.history }, true);
                        return;
                    }
                    var responseMessage = data.message || 'Mình đã nhận được tin nhắn của bạn.';
                    appendMessage(mode, mode === 'admin' ? 'admin' : 'bot', responseMessage);
                    if (mode === 'bot') {
                        rememberSuggestions(cleanMessage, responseMessage, data.suggestions);
                        rememberBotSessionMessage('BOT', responseMessage, '', data.suggestions);
                    }
                    renderSuggestions(mode, data.suggestions);
                })
                .catch(function () {
                    appendMessage(mode, mode === 'admin' ? 'admin' : 'bot', 'Chat đang hơi bận. Bạn thử lại sau ít phút nhé.');
                })
                .finally(function () {
                    setLoading(mode, false);
                    focusInput(mode);
                });
    }

    toggle.addEventListener('click', function () {
        setOpen(!root.classList.contains('is-open'));
    });
    closeButton.addEventListener('click', function () {
        setOpen(false);
    });
    Object.keys(formsByMode).forEach(function (mode) {
        formsByMode[mode].addEventListener('submit', function (event) {
            event.preventDefault();
            ask(mode, inputsByMode[mode].value);
        });
    });
    modeButtons.forEach(function (button) {
        button.addEventListener('click', function () {
            setMode(button.getAttribute('data-chatbot-mode'));
        });
    });
    panel.querySelectorAll('[data-chatbot-sample]').forEach(function (button) {
        button.addEventListener('click', function () {
            activateMode('bot');
            ask('bot', button.getAttribute('data-chatbot-sample'));
        });
    });
    document.querySelectorAll('form[action$="/logout"], form[action*="/logout"]').forEach(function (logoutForm) {
        logoutForm.addEventListener('submit', clearSuggestionCache);
    });
    window.setInterval(function () {
        if (activeMode === 'admin' && root.classList.contains('is-open')) {
            loadHistory('admin', true);
        }
    }, 2000);
    window.setInterval(loadStatus, 2000);
    setupCustomerBell();
    loadStatus();
})();
