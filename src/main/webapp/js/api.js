// ============================================================
// 前端公共脚本（JSP 版，原生 fetch）：请求封装 + toast/弹窗/分页工具
// 页面引入：<script src="/css/../js/api.js"></script>
// ============================================================

/** 顶部 toast 提示 */
function toast(msg, type) {
  var el = document.createElement('div');
  el.className = 'toast' + (type ? ' ' + type : '');
  el.textContent = msg;
  document.body.appendChild(el);
  setTimeout(function () { el.remove(); }, 2500);
}

/** 统一请求封装：code !== 0 自动 toast 并 reject，成功返回 data 字段 */
function apiRequest(method, url, body) {
  url = (window.CTX || '') + url;
  return fetch(url, {
    method: method,
    headers: { 'Content-Type': 'application/json;charset=UTF-8' },
    body: body === undefined ? undefined : JSON.stringify(body),
  }).then(function (resp) {
    return resp.json().catch(function () { throw new Error('服务异常'); });
  }).then(function (res) {
    if (res.code !== 0) {
      toast(res.message || '请求失败', 'error');
      throw new Error(res.message || '请求失败');
    }
    return res.data;
  }).catch(function (err) {
    if (err instanceof TypeError) { toast('网络异常，请稍后重试', 'error'); }
    throw err;
  });
}

function apiGet(url) { return apiRequest('GET', url); }
function apiPost(url, body) { return apiRequest('POST', url, body || {}); }
function apiPut(url, body) { return apiRequest('PUT', url, body || {}); }

/** 退出登录 */
function doLogout() {
  apiPost('/api/auth/logout').catch(function () {}).then(function () {
    location.href = (window.CTX || '') + '/login';
  });
}

/** 时间显示格式化：'2026-12-28T10:00:00' -> '2026-12-28 10:00:00' */
function formatTime(s) {
  if (!s) return '-';
  return String(s).replace('T', ' ').slice(0, 19);
}

/** 寄件状态文案与标签样式 */
var STATUS_TEXT = { 0: '已登记', 1: '已揽收', 2: '运输中', 3: '已签收', 4: '已取消' };
var STATUS_CLASS = { 0: 'tag-info', 1: 'tag-warning', 2: 'tag-primary', 3: 'tag-success', 4: 'tag-danger' };
function statusTag(s) {
  return '<span class="tag ' + STATUS_CLASS[s] + '">' + STATUS_TEXT[s] + '</span>';
}

// ---------------- 通用弹窗（确认 / 单行输入） ----------------
var _boxEl = null;
function _ensureBox() {
  if (_boxEl) return;
  _boxEl = document.createElement('div');
  _boxEl.className = 'modal-overlay';
  _boxEl.innerHTML =
    '<div class="modal">' +
    '  <div class="modal-title box-title"></div>' +
    '  <div class="box-text muted" style="margin-bottom:10px"></div>' +
    '  <input class="form-input box-input" style="max-width:none" />' +
    '  <div class="modal-foot">' +
    '    <button class="btn box-cancel">取消</button>' +
    '    <button class="btn btn-primary box-ok">确定</button>' +
    '  </div>' +
    '</div>';
  document.body.appendChild(_boxEl);
  _boxEl.querySelector('.box-cancel').onclick = function () { _boxEl.classList.remove('show'); };
}

/**
 * 单行输入弹窗：inputBox(title, placeholder, cb)
 * 确定时回调 cb(inputValue)，取消不回调
 */
function inputBox(title, placeholder, cb) {
  _ensureBox();
  _boxEl.querySelector('.box-title').textContent = title;
  _boxEl.querySelector('.box-text').textContent = '';
  var input = _boxEl.querySelector('.box-input');
  input.style.display = 'block';
  input.value = '';
  input.placeholder = placeholder || '';
  _boxEl.classList.add('show');
  input.focus();
  _boxEl.querySelector('.box-ok').onclick = function () {
    _boxEl.classList.remove('show');
    cb(input.value);
  };
}

/** 确认弹窗：confirmBox(title, text, cb) 确定时回调 cb() */
function confirmBox(title, text, cb) {
  _ensureBox();
  _boxEl.querySelector('.box-title').textContent = title;
  _boxEl.querySelector('.box-text').textContent = text || '';
  _boxEl.querySelector('.box-input').style.display = 'none';
  _boxEl.classList.add('show');
  _boxEl.querySelector('.box-ok').onclick = function () {
    _boxEl.classList.remove('show');
    cb();
  };
}

/** 打开/关闭页面内定义的弹窗（.modal-overlay 元素） */
function openModal(id) { document.getElementById(id).classList.add('show'); }
function closeModal(id) { document.getElementById(id).classList.remove('show'); }

/** 分页渲染：renderPager(el, total, pageNum, pageSize, onPage) */
function renderPager(el, total, pageNum, pageSize, onPage) {
  var pages = Math.max(1, Math.ceil(total / pageSize));
  var html = '共 ' + total + ' 条';
  html += ' <button class="btn btn-sm" data-p="' + (pageNum - 1) + '"' + (pageNum <= 1 ? ' disabled' : '') + '>上一页</button>';
  html += ' <span>第 ' + pageNum + ' / ' + pages + ' 页</span>';
  html += ' <button class="btn btn-sm" data-p="' + (pageNum + 1) + '"' + (pageNum >= pages ? ' disabled' : '') + '>下一页</button>';
  el.innerHTML = html;
  el.querySelectorAll('button[data-p]').forEach(function (btn) {
    btn.onclick = function () { onPage(parseInt(btn.getAttribute('data-p'), 10)); };
  });
}

/** 取整页查询字符串中指定参数 */
function urlParam(name) {
  return new URLSearchParams(location.search).get(name);
}
