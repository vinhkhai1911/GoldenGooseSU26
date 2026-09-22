(function () {
    var paramName = 'clientKey';
    var params = new URLSearchParams(window.location.search);

    function mintClientKey() {
        return window.crypto && window.crypto.randomUUID
            ? window.crypto.randomUUID()
            : Date.now().toString(36) + Math.random().toString(36).substring(2);
    }

    function applyClientKey(nextKey) {
        var key = nextKey || mintClientKey();
        params.set(paramName, key);
        window.history.replaceState(null, '', window.location.pathname + '?' + params.toString() + window.location.hash);

        var input = document.getElementById('portalClientKey') || document.getElementById('shoppingClientKey');
        if (input) {
            input.value = key;
        }
        return key;
    }

    var key = applyClientKey(mintClientKey());

    var loginForm = document.querySelector('form');
    if (loginForm) {
        loginForm.addEventListener('submit', function () {
            applyClientKey(mintClientKey());
        });
    }

    document.querySelectorAll('[data-shopping-link]').forEach(function (link) {
        var href = link.getAttribute('href');
        if (!href) {
            return;
        }
        var url = new URL(href, window.location.origin);
        if (url.origin === window.location.origin && !url.searchParams.get(paramName)) {
            url.searchParams.set(paramName, key);
            link.href = url.pathname + url.search + url.hash;
        }
    });
})();
