(function () {
    'use strict';

    const message = document.getElementById('message');
    const welcome = document.getElementById('welcome');
    const tableWrap = document.getElementById('courseArea');
    const tbody = document.getElementById('courseBody');
    const empty = document.getElementById('empty');

    function backToLogin(text) {
        message.textContent = text;
        welcome.textContent = '登录状态无效';
        window.setTimeout(function () {
            window.location.replace('./index.html');
        }, 1200);
    }

    function addCell(row, value) {
        const td = document.createElement('td');
        td.textContent = value;
        row.appendChild(td);
    }

    (async function load() {
        try {
            const response = await fetch('./api/courses', {
                credentials: 'same-origin'
            });
            const result = await response.json();

            if (!response.ok || result.code !== 'SUCCESS') {
                if (result.code === 'UNAUTHORIZED') {
                    backToLogin('请先登录');
                } else if (result.code === 'INTERNAL_ERROR') {
                    message.textContent = '服务器内部错误，请稍后重试';
                } else {
                    backToLogin('无法获取课程数据');
                }
                return;
            }

            welcome.textContent = '当前可选课程';
            tbody.textContent = '';
            const courses = result.data || [];
            if (courses.length === 0) {
                empty.hidden = false;
                return;
            }

            courses.forEach(function (course) {
                const row = document.createElement('tr');
                addCell(row, course.courseId);
                addCell(row, course.courseName);
                addCell(row, course.teacherName);
                addCell(row, course.credits);
                addCell(row, course.capacity);
                addCell(row, course.remaining);
                tbody.appendChild(row);
            });
            tableWrap.hidden = false;
        } catch (error) {
            message.textContent = '网络异常，请稍后重试';
        }
    })();
})();
