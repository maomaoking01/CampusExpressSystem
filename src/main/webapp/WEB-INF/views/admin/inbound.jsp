<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>包裹入库 - 校园快递驿站管理端</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/jspf/admin-side.jsp">
  <jsp:param name="active" value="inbound"/>
</jsp:include>

<div class="main">
  <div class="page-title">包裹入库</div>

  <!-- 入库登记表单 -->
  <div class="card">
    <div class="card-title">入库登记<span class="muted">单号自动查重，系统生成 6 位取件码</span></div>
    <div class="form-item">
      <label class="form-label">快递单号</label>
      <input class="form-input" id="f-expressNo" placeholder="请输入快递面单上的单号">
    </div>
    <div class="form-item">
      <label class="form-label">快递公司</label>
      <input class="form-input" id="f-company" list="companyList" placeholder="选择或输入快递公司">
      <datalist id="companyList">
        <option>顺丰速运</option><option>中通快递</option><option>圆通速递</option>
        <option>韵达快递</option><option>申通快递</option><option>京东物流</option>
        <option>中国邮政</option><option>极兔速递</option><option>菜鸟速递</option>
      </datalist>
    </div>
    <div class="form-item">
      <label class="form-label">收件人姓名</label>
      <input class="form-input" id="f-receiverName">
    </div>
    <div class="form-item">
      <label class="form-label">收件人手机号<span class="muted">（取件核验使用后 4 位，需与学员注册手机号一致才能看到取件码）</span></label>
      <input class="form-input" id="f-receiverPhone" maxlength="11">
    </div>
    <div class="form-item">
      <label class="form-label">收件人学号（选填）</label>
      <input class="form-input" id="f-receiverStudentNo">
    </div>
    <div class="form-item">
      <label class="form-label">货架号 / 格口编号</label>
      <input class="form-input" id="f-shelfNo" placeholder="如：A区-01-3">
    </div>
    <button class="btn btn-primary" onclick="submitInbound()">确认入库</button>
  </div>

  <!-- 最近入库记录 -->
  <div class="card">
    <div class="card-title">最近入库记录</div>
    <table class="table">
      <thead>
        <tr><th>快递单号</th><th>公司</th><th>收件人</th><th>手机号</th><th>货架/格口</th><th>取件码</th><th>状态</th><th>入库经办</th><th>入库时间</th></tr>
      </thead>
      <tbody id="recentBody"></tbody>
    </table>
  </div>
</div>

<!-- 入库成功弹窗 -->
<div class="modal-overlay" id="successModal">
  <div class="modal" style="text-align:center">
    <div class="modal-title">✅ 包裹入库成功</div>
    <div style="margin:10px 0 4px">快递单号：<b id="okExpressNo"></b></div>
    <div style="margin:12px 0">取件码</div>
    <div style="font-size:30px; font-weight:700; color:#f0862c; letter-spacing:6px" id="okPickupCode"></div>
    <div class="modal-foot" style="justify-content:center">
      <button class="btn btn-primary" onclick="closeModal('successModal')">好的</button>
    </div>
  </div>
</div>

<script>window.CTX='${pageContext.request.contextPath}';</script>
  <script src="${pageContext.request.contextPath}/js/api.js"></script>
<script>
function submitInbound() {
  var body = {
    expressNo: val('f-expressNo'),
    company: val('f-company'),
    receiverName: val('f-receiverName'),
    receiverPhone: val('f-receiverPhone'),
    receiverStudentNo: val('f-receiverStudentNo') || undefined,
    shelfNo: val('f-shelfNo'),
  };
  if (!body.expressNo) { toast('请输入快递单号', 'error'); return; }
  if (!body.company) { toast('请选择快递公司', 'error'); return; }
  if (!body.receiverName) { toast('请输入收件人姓名', 'error'); return; }
  if (!/^1\d{10}$/.test(body.receiverPhone || '')) { toast('收件人手机号格式不正确', 'error'); return; }
  if (!body.shelfNo) { toast('请输入货架号/格口编号', 'error'); return; }
  apiPost('/api/admin/packages', body).then(function (data) {
    document.getElementById('okExpressNo').textContent = data.expressNo;
    document.getElementById('okPickupCode').textContent = data.pickupCode;
    openModal('successModal');
    setVal('f-expressNo', ''); setVal('f-receiverName', ''); setVal('f-receiverPhone', '');
    setVal('f-receiverStudentNo', ''); setVal('f-shelfNo', '');
    loadRecent();
  }).catch(function () {});
}

function val(id) { return document.getElementById(id).value.trim(); }
function setVal(id, v) { document.getElementById(id).value = v; }

function loadRecent() {
  apiGet('/api/admin/packages?pageNum=1&pageSize=8').then(function (data) {
    var rows = '';
    data.records.forEach(function (p) {
      rows += '<tr>'
        + '<td>' + p.expressNo + '</td>'
        + '<td>' + p.company + '</td>'
        + '<td>' + p.receiverName + '</td>'
        + '<td>' + p.receiverPhone + '</td>'
        + '<td>' + p.shelfNo + '</td>'
        + '<td class="pickup-code">' + p.pickupCode + '</td>'
        + '<td>' + (p.overdue ? '<span class="tag tag-danger">超期</span>' : '')
        + (p.remindFlag === 1 ? '<span class="tag tag-warning">已催取</span>' : '')
        + '<span class="tag ' + (p.status === 1 ? 'tag-success' : 'tag-warning') + '">' + (p.status === 1 ? '已取' : '待取') + '</span></td>'
        + '<td>' + p.inOperator + '</td>'
        + '<td class="muted">' + formatTime(p.inboundTime) + '</td>'
        + '</tr>';
    });
    document.getElementById('recentBody').innerHTML = rows || '<tr><td colspan="9" class="empty">暂无记录</td></tr>';
  }).catch(function () {});
}
loadRecent();
</script>
</body>
</html>
