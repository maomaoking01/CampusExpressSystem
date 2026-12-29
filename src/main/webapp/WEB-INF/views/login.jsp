<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>登录 - 校园快递驿站</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<div class="login-wrap">
  <div class="login-card">
    <div class="login-title">校园快递驿站</div>
    <div class="login-sub">取件 · 寄件 一站式服务</div>

    <div class="tabs">
      <div class="tab active" id="tab-login" onclick="switchTab('login')">登 录</div>
      <div class="tab" id="tab-register" onclick="switchTab('register')">注 册</div>
    </div>

    <!-- 登录表单 -->
    <div id="pane-login">
      <div class="form-item">
        <label class="form-label">账号（学员学号或管理员账号）</label>
        <input class="form-input" id="login-username" style="max-width:none" placeholder="请输入账号">
      </div>
      <div class="form-item">
        <label class="form-label">密码</label>
        <input class="form-input" id="login-password" style="max-width:none" type="password" placeholder="请输入密码">
      </div>
      <button class="btn btn-primary" style="width:100%; padding:10px" onclick="doLogin()">登 录</button>
    </div>

    <!-- 学员注册表单 -->
    <div id="pane-register" style="display:none">
      <div class="form-item">
        <label class="form-label">学号</label>
        <input class="form-input" id="reg-username" style="max-width:none" placeholder="6-15 位数字">
      </div>
      <div class="form-item">
        <label class="form-label">姓名</label>
        <input class="form-input" id="reg-realName" style="max-width:none" placeholder="请输入真实姓名">
      </div>
      <div class="form-item">
        <label class="form-label">手机号（用于匹配包裹与取件核验）</label>
        <input class="form-input" id="reg-phone" style="max-width:none" placeholder="请输入手机号">
      </div>
      <div class="form-item">
        <label class="form-label">密码（6-20 位）</label>
        <input class="form-input" id="reg-password" style="max-width:none" type="password">
      </div>
      <div class="form-item">
        <label class="form-label">确认密码</label>
        <input class="form-input" id="reg-confirm" style="max-width:none" type="password">
      </div>
      <button class="btn btn-primary" style="width:100%; padding:10px" onclick="doRegister()">注 册</button>
    </div>

    <div class="empty" style="padding:14px 0 0">注册仅面向学员；管理员账号由驿站统一分配</div>
  </div>
</div>

<script>window.CTX='${pageContext.request.contextPath}';</script>
  <script src="${pageContext.request.contextPath}/js/api.js"></script>
<script>
function switchTab(tab) {
  document.getElementById('tab-login').classList.toggle('active', tab === 'login');
  document.getElementById('tab-register').classList.toggle('active', tab === 'register');
  document.getElementById('pane-login').style.display = tab === 'login' ? 'block' : 'none';
  document.getElementById('pane-register').style.display = tab === 'register' ? 'block' : 'none';
}

function doLogin() {
  var username = document.getElementById('login-username').value.trim();
  var password = document.getElementById('login-password').value;
  if (!username) { toast('请输入账号', 'error'); return; }
  if (!password) { toast('请输入密码', 'error'); return; }
  apiPost('/api/auth/login', { username: username, password: password }).then(function (data) {
    toast('登录成功', 'success');
    setTimeout(function () {
      location.href = (window.CTX || '') + (data.role === 'ADMIN' ? '/admin' : '/student');
    }, 300);
  }).catch(function () {});
}

function doRegister() {
  var body = {
    username: document.getElementById('reg-username').value.trim(),
    realName: document.getElementById('reg-realName').value.trim(),
    phone: document.getElementById('reg-phone').value.trim(),
    password: document.getElementById('reg-password').value,
  };
  var confirm = document.getElementById('reg-confirm').value;
  if (!/^\d{6,15}$/.test(body.username)) { toast('学号须为 6-15 位数字', 'error'); return; }
  if (!body.realName) { toast('请输入姓名', 'error'); return; }
  if (!/^1\d{10}$/.test(body.phone)) { toast('手机号格式不正确', 'error'); return; }
  if (body.password.length < 6 || body.password.length > 20) { toast('密码长度须为 6-20 位', 'error'); return; }
  if (confirm !== body.password) { toast('两次输入的密码不一致', 'error'); return; }
  apiPost('/api/auth/register', body).then(function () {
    toast('注册成功，请登录', 'success');
    document.getElementById('login-username').value = body.username;
    switchTab('login');
  }).catch(function () {});
}
</script>
</body>
</html>
