/* ===================================================================
   Gold Goose — điều hướng không tải lại trang (mini-PJAX).
   Quy tắc: click link / submit form GET mà ĐÍCH ĐẾN CÙNG PATH với trang
   hiện tại (chỉ khác query: lọc, tìm kiếm, sắp xếp, phân trang, tab...)
   thì fetch nền và thay vùng nội dung chính, không reload cả trang.
   Đích đến khác path (sang trang mới) → điều hướng bình thường.
   Form POST (thao tác ghi dữ liệu) → submit bình thường.
   =================================================================== */
(function () {
    'use strict';

    var CONTAINERS = ['.admin-content', '.shop-main', '.store-main'];

    /* ---------- thông báo kiểm tra biểu mẫu bằng tiếng Việt ---------- */
    function vietnameseValidationMessage(field) {
        var validity = field.validity;
        if (!validity || validity.valid) return '';
        if (validity.valueMissing) {
            if (field.tagName === 'SELECT') return 'Vui lòng chọn một mục.';
            if (field.type === 'checkbox') return 'Vui lòng đánh dấu ô này.';
            if (field.type === 'radio') return 'Vui lòng chọn một phương án.';
            if (field.type === 'file') return 'Vui lòng chọn tệp đính kèm.';
            return 'Vui lòng điền thông tin vào ô này.';
        }
        if (validity.typeMismatch) {
            if (field.type === 'email') return 'Vui lòng nhập đúng định dạng email.';
            if (field.type === 'url') return 'Vui lòng nhập đúng định dạng đường dẫn.';
            return 'Dữ liệu nhập chưa đúng định dạng.';
        }
        if (validity.patternMismatch) {
            return field.title || 'Dữ liệu nhập chưa đúng định dạng.';
        }
        if (validity.tooShort) return 'Vui lòng nhập ít nhất ' + field.minLength + ' ký tự.';
        if (validity.tooLong) return 'Vui lòng không nhập quá ' + field.maxLength + ' ký tự.';
        if (validity.rangeUnderflow) return 'Giá trị phải lớn hơn hoặc bằng ' + field.min + '.';
        if (validity.rangeOverflow) return 'Giá trị phải nhỏ hơn hoặc bằng ' + field.max + '.';
        if (validity.stepMismatch) return 'Vui lòng nhập giá trị hợp lệ.';
        if (validity.badInput) return 'Vui lòng nhập số hợp lệ.';
        return 'Dữ liệu nhập chưa hợp lệ.';
    }

    document.addEventListener('invalid', function (event) {
        var field = event.target;
        if (!field || !field.validity || field.validity.customError) return;
        var message = vietnameseValidationMessage(field);
        if (message) {
            field.setCustomValidity(message);
            field.dataset.viValidationMessage = 'true';
        }
    }, true);

    function clearVietnameseValidationMessage(event) {
        var field = event.target;
        if (field && field.dataset && field.dataset.viValidationMessage === 'true') {
            field.setCustomValidity('');
            delete field.dataset.viValidationMessage;
        }
    }

    document.addEventListener('input', clearVietnameseValidationMessage, true);
    document.addEventListener('change', clearVietnameseValidationMessage, true);

    function findContainer(doc) {
        for (var i = 0; i < CONTAINERS.length; i++) {
            var el = doc.querySelector(CONTAINERS[i]);
            if (el) return { sel: CONTAINERS[i], el: el };
        }
        return null;
    }

    function samePath(url) {
        return url.origin === location.origin && url.pathname === location.pathname;
    }

    /* clientKey của TAB này (xem portal-tab-session.js): mọi request SPA
       phải mang key này, nếu thiếu server sẽ rơi về phiên đăng nhập gần
       nhất và tab bị "nhảy" sang tài khoản khác. */
    function tabClientKey() {
        var urlKey = new URLSearchParams(location.search).get('clientKey');
        if (urlKey) return urlKey;
        if (window.ggPortalTab && window.ggPortalTab.key) return window.ggPortalTab.key;
        try { return window.sessionStorage.getItem('clientKey'); } catch (e) { return null; }
    }

    function withClientKey(href) {
        var url = new URL(href, location.href);
        if (!url.searchParams.get('clientKey')) {
            var key = tabClientKey();
            if (key) url.searchParams.set('clientKey', key);
        }
        return url.href;
    }

    /* ---------- thanh tiến trình trên cùng ---------- */
    var bar = null;
    var barTimer = null;

    function showProgress() {
        if (!bar) {
            bar = document.createElement('div');
            bar.setAttribute('aria-hidden', 'true');
            bar.style.cssText = 'position:fixed;top:0;left:0;height:3px;width:0;z-index:9999;' +
                'background:linear-gradient(90deg,#E350A8,#9543A7,#B8E7EA);' +
                'transition:width .25s ease,opacity .3s ease;pointer-events:none;';
            document.body.appendChild(bar);
        }
        bar.style.opacity = '1';
        bar.style.width = '15%';
        clearInterval(barTimer);
        barTimer = setInterval(function () {
            var w = parseFloat(bar.style.width) || 0;
            if (w < 85) bar.style.width = (w + Math.random() * 12) + '%';
        }, 250);
    }

    function hideProgress() {
        clearInterval(barTimer);
        if (!bar) return;
        bar.style.width = '100%';
        setTimeout(function () {
            if (bar) { bar.style.opacity = '0'; bar.style.width = '0'; }
        }, 250);
    }

    /* ---------- thay nội dung ---------- */
    function reviveScripts(root) {
        root.querySelectorAll('script').forEach(function (old) {
            var s = document.createElement('script');
            for (var i = 0; i < old.attributes.length; i++) {
                s.setAttribute(old.attributes[i].name, old.attributes[i].value);
            }
            if (!old.src) s.textContent = old.textContent;
            old.replaceWith(s);
        });
    }

    function swapFrom(html, url, push) {
        var doc = new DOMParser().parseFromString(html, 'text/html');
        var cur = findContainer(document);
        var next = cur ? doc.querySelector(cur.sel) : null;
        if (!cur || !next) { location.href = url; return; }

        cur.el.replaceWith(next);
        reviveScripts(next);
        if (doc.title) document.title = doc.title;
        if (push) history.pushState({ ggspa: true }, '', url);

        next.style.animation = 'ggSpaFade .25s ease';
        document.dispatchEvent(new CustomEvent('gg:spa:load', { detail: { url: url } }));
    }

    function visit(url, push) {
        url = withClientKey(url);
        showProgress();
        var cur = findContainer(document);
        if (cur) { cur.el.style.transition = 'opacity .15s ease'; cur.el.style.opacity = '.45'; }

        fetch(url, { headers: { 'X-Requested-With': 'gg-spa' }, credentials: 'same-origin' })
            .then(function (r) {
                if (!r.ok) throw new Error('HTTP ' + r.status);
                var finalUrl = new URL(r.url, location.href);
                var wanted = new URL(url, location.href);
                if (finalUrl.pathname !== wanted.pathname) {
                    location.href = r.url;
                    return null;
                }
                return r.text().then(function (html) {
                    /* dùng URL CUỐI CÙNG server trả về (đã kèm clientKey đúng)
                       cho thanh địa chỉ, để F5 hay copy link vẫn giữ đúng tab */
                    swapFrom(html, r.url || url, push);
                });
            })
            .catch(function () { location.href = url; })
            .finally(function () {
                hideProgress();
                var c = findContainer(document);
                if (c) c.el.style.opacity = '';
            });
    }

    /* ---------- chặn click link cùng path ---------- */
    document.addEventListener('click', function (e) {
        if (e.defaultPrevented || e.button !== 0 || e.metaKey || e.ctrlKey || e.shiftKey || e.altKey) return;
        var a = e.target.closest('a[href]');
        if (!a || a.target || a.hasAttribute('download') || a.hasAttribute('data-no-spa')) return;
        var href = a.getAttribute('href');
        if (!href || href.charAt(0) === '#' || href.indexOf('javascript:') === 0) return;

        var url;
        try { url = new URL(a.href, location.href); } catch (err) { return; }
        if (!samePath(url)) return;
        if (url.search === location.search && url.hash) return;

        e.preventDefault();
        visit(url.href, true);
    }, true);

    /* ---------- chặn submit form GET cùng path ---------- */
    document.addEventListener('submit', function (e) {
        if (e.defaultPrevented) return;
        var form = e.target;
        if (!(form instanceof HTMLFormElement) || form.hasAttribute('data-no-spa')) return;
        if ((form.method || 'get').toLowerCase() !== 'get') return;

        var action;
        try { action = new URL(form.getAttribute('action') || location.href, location.href); } catch (err) { return; }
        if (!samePath(action)) return;

        e.preventDefault();
        var params = new URLSearchParams(new FormData(form));
        action.search = params.toString();
        action.hash = '';
        visit(action.href, true);
    }, true);

    /* ---------- nút back / forward ---------- */
    window.addEventListener('popstate', function (e) {
        if (e.state && e.state.ggspa) visit(location.href, false);
    });
    history.replaceState({ ggspa: true }, '', location.href);

    /* ---------- keyframe fade ---------- */
    var style = document.createElement('style');
    style.textContent = '@keyframes ggSpaFade{from{opacity:0;transform:translateY(6px)}to{opacity:1;transform:none}}';
    document.head.appendChild(style);
})();
