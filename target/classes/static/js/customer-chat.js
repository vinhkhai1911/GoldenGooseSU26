(function () {
    function pickReply(message) {
        var text = message.toLowerCase();

        if (text.includes('size') || text.includes('kích') || text.includes('kich')) {
            return 'Bạn có thể chọn đúng size đang đi thường ngày. Nếu phân vân giữa 2 size, sneaker form ôm nên chọn lớn hơn 0.5 size.';
        }

        if (text.includes('giao') || text.includes('ship') || text.includes('vận chuyển') || text.includes('van chuyen')) {
            return 'Shop giao toàn quốc trong khoảng 2-5 ngày làm việc. Phí vận chuyển sẽ được tính ở bước giỏ hàng theo địa chỉ nhận.';
        }

        if (text.includes('đổi') || text.includes('doi') || text.includes('trả') || text.includes('tra') || text.includes('hoàn')) {
            return 'Bạn có thể đổi trả trong 30 ngày nếu sản phẩm còn nguyên tem, hộp và chưa qua sử dụng ngoài trời.';
        }

        if (text.includes('thanh toán') || text.includes('thanh toan') || text.includes('qr') || text.includes('tiền mặt') || text.includes('tien mat')) {
            return 'Shop hỗ trợ thanh toán khi nhận hàng và QR chuyển khoản. Với đơn QR, bạn kiểm tra mã thanh toán trong chi tiết đơn.';
        }

        if (text.includes('giá') || text.includes('gia') || text.includes('khuyến mãi') || text.includes('khuyen mai')) {
            return 'Giá và ưu đãi mới nhất được hiển thị trực tiếp trên từng sản phẩm. Bạn có thể kiểm tra thêm mã giảm giá ở giỏ hàng.';
        }

        return 'Cảm ơn bạn đã nhắn tin. Bạn vui lòng để lại câu hỏi cụ thể về sản phẩm, size, giao hàng hoặc đổi trả để shop hỗ trợ nhanh hơn.';
    }

    function appendMessage(body, text, type) {
        var message = document.createElement('div');
        message.className = 'customer-chat__message is-' + type;
        message.textContent = text;
        body.appendChild(message);
        body.scrollTop = body.scrollHeight;
    }

    document.querySelectorAll('[data-customer-chat]').forEach(function (chat) {
        var toggle = chat.querySelector('.customer-chat__toggle');
        var close = chat.querySelector('.customer-chat__close');
        var body = chat.querySelector('.customer-chat__body');
        var form = chat.querySelector('.customer-chat__form');
        var input = form.querySelector('input[name="message"]');
        var quickButtons = chat.querySelectorAll('[data-chat-prompt]');

        function setOpen(isOpen) {
            chat.classList.toggle('is-open', isOpen);
            toggle.setAttribute('aria-expanded', String(isOpen));
            toggle.setAttribute('aria-label', isOpen ? 'Đóng chat hỗ trợ' : 'Mở chat hỗ trợ');
            if (isOpen) {
                window.setTimeout(function () { input.focus(); }, 120);
            }
        }

        function sendMessage(text) {
            var value = text.trim();
            if (!value) {
                return;
            }

            appendMessage(body, value, 'user');
            window.setTimeout(function () {
                appendMessage(body, pickReply(value), 'bot');
            }, 420);
        }

        toggle.addEventListener('click', function () {
            setOpen(!chat.classList.contains('is-open'));
        });

        close.addEventListener('click', function () {
            setOpen(false);
        });

        form.addEventListener('submit', function (event) {
            event.preventDefault();
            sendMessage(input.value);
            input.value = '';
        });

        quickButtons.forEach(function (button) {
            button.addEventListener('click', function () {
                setOpen(true);
                sendMessage(button.dataset.chatPrompt || button.textContent);
            });
        });
    });
})();
