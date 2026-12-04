(function () {
    'use strict';

    const form = document.getElementById('loginForm');
    const message = document.getElementById('message');
    const button = document.getElementById('loginBtn');

    form.addEventListener('submit', async function (event) {
        event.preventDefault();
        message.textContent = '';

        const studentId = document.getElementById('studentId').value.trim();
        const password = document.getElementById('password').value;
        if (!studentId || !password.trim()) {
            message.textContent = '请输入学号和密码';
            return;
        }

        button.disabled = true;
        try {
            const response = await fetch('./api/login', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8'},
                body: new URLSearchParams({studentId: studentId, password: password}),
                credentials: 'same-origin'
            });
            const result = await response.json();

            if (response.ok && result.code === 'SUCCESS') {
                window.location.assign('./courses.html');
                return;
            }
            if (result.code === 'INVALID_PARAMETER') {
                message.textContent = '学号和密码参数无效';
            } else if (result.code === 'INVALID_CREDENTIALS') {
                message.textContent = '学号或密码错误';
            } else if (result.code === 'INTERNAL_ERROR') {
                message.textContent = '服务器内部错误，请稍后重试';
            } else {
                message.textContent = '登录失败，请重试';
            }
        } catch (error) {
            message.textContent = '网络异常，请稍后重试';
        } finally {
            button.disabled = false;
        }
    });
})();
