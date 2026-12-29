<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>个人信息 - 校园快递驿站学员端</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/jspf/student-side.jsp">
  <jsp:param name="active" value="profile"/>
</jsp:include>

<div class="main">
  <div class="page-title">个人信息</div>

  <div class="card">
    <div class="card-title">基本信息</div>
    <div class="desc" style="max-width:560px">
      <div class="dl">学号</div><div class="dv">${empty sessionScope.loginUser ? '-' : sessionScope.loginUser.username}</div>
      <div class="dl">角色</div><div class="dv">学员</div>
      <div class="dl">姓名</div><div class="dv" id="d-realName">-</div>
      <div class="dl">手机号</div><div class="dv" id="d-phone">-</div>
    </div>
    <div style="margin-top:14px"><button class="btn btn-primary" onclick="openEdit()">修改资料</button></div>
    <div class="tag tag-warning" style="margin-top:14px">手机号用于匹配您的包裹与取件核验，修改后只能匹配新入库包裹，请谨慎修改</div>
  </div>

  <div class="card">
    <div class="card-title">修改密码</div>
    <div class="form-item">
      <label class="form-label">原密码</label>
      <input class="form-input" id="p-old" type="password" style="max-width:320px">
    </div>
    <div class="form-item">
      <label class="form-label">新密码（6-20 位）</label>
      <input class="form-input" id="p-new" type="password" style="max-width:320px">
    </div>
    <div class="form-item">
      <label class="form-label">确认新密码</label>
      <input class="form-input" id="p-confirm" type="password" style="max-width:320px">
    </div>
    <button class="btn btn-primary" onclick="submitPwd()">修改密码</button>
  </div>
</div>

<!-- 修改资料弹窗 -->
<div class="modal-overlay" id="editModal">
  <div class="modal">
    <div class="modal-title">修改资料</div>
    <div class="form-item">
      <label class="form-label">姓名</label>
      <input class="form-input" id="e-realName" style="max-width:none" maxlength="32">
    </div>
    <div class="form-item">
      <label class="form-label">手机号</label>
      <input class="form-input" id="e-phone" style="max-width:none" maxlength="11">
    </div>
    <div class="modal-foot">
      <button class="btn" onclick="closeModal('editModal')">取消</button>
      <button class="btn btn-primary" onclick="submitEdit()">保存</button>
    </div>
  </div>
</div>

<script>window.CTX='${pageContext.request.contextPath}';</script>
  <script src="${pageContext.request.contextPath}/js/api.js"></script>
<script>
function openEdit() {
  document.getElementById('e-realName').value = document.getElementById('d-realName').textContent;
  document.getElementById('e-phone').value = document.getElementById('d-phone').textContent;
  openModal('editModal');
}

function submitEdit() {
  var realName = document.getElementById('e-realName').value.trim();
  var phone = document.getElementById('e-phone').value.trim();
  if (!realName) { toast('请输入姓名', 'error'); return; }
  if (!/^1\d{10}$/.test(phone)) { toast('手机号格式不正确', 'error'); return; }
  apiPut('/api/auth/me', { realName: realName, phone: phone }).then(function (data) {
    document.getElementById('d-realName').textContent = data.realName;
    document.getElementById('d-phone').textContent = data.phone;
    toast('资料已更新', 'success');
    closeModal('editModal');
  }).catch(function () {});
}

function submitPwd() {
  var oldPassword = document.getElementById('p-old').value;
  var newPassword = document.getElementById('p-new').value;
  var confirm = document.getElementById('p-confirm').value;
  if (!oldPassword) { toast('请输入原密码', 'error'); return; }
  if (newPassword.length < 6 || newPassword.length > 20) { toast('密码长度须为 6-20 位', 'error'); return; }
  if (confirm !== newPassword) { toast('两次输入的密码不一致', 'error'); return; }
  apiPut('/api/auth/me', { oldPassword: oldPassword, newPassword: newPassword }).then(function () {
    toast('密码修改成功，请重新登录', 'success');
    setTimeout(function () { location.href = (window.CTX || '') + '/login'; }, 800);
  }).catch(function () {});
}

// 初始化：读取当前用户信息
apiGet('/api/auth/me').then(function (data) {
  document.getElementById('d-realName').textContent = data.realName;
  document.getElementById('d-phone').textContent = data.phone;
}).catch(function () {});
</script>
</body>
</html>
