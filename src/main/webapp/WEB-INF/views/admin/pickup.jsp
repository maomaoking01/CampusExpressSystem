<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>取件核验 - 校园快递驿站管理端</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/jspf/admin-side.jsp">
  <jsp:param name="active" value="pickup"/>
</jsp:include>

<div class="main">
  <div class="page-title">取件核验</div>

  <div class="card">
    <div class="card-title">查找待取包裹<span class="muted">学员报取件码 + 手机号后 4 位进行核验</span></div>
    <div class="inline-form">
      <div class="form-item"><label class="form-label">取件码</label><input class="form-input" id="q-pickupCode" placeholder="6 位"></div>
      <div class="form-item"><label class="form-label">快递单号</label><input class="form-input" id="q-expressNo" placeholder="模糊查询"></div>
      <div class="form-item"><label class="form-label">手机号</label><input class="form-input" id="q-phone" placeholder="模糊查询"></div>
      <div class="form-item">
        <button class="btn btn-primary" onclick="search()">查询</button>
        <button class="btn" onclick="resetQuery()">重置</button>
      </div>
    </div>
  </div>

  <div class="card">
    <div class="card-title">待取列表<span class="muted" id="totalText"></span></div>
    <table class="table">
      <thead>
        <tr><th>快递单号</th><th>公司</th><th>收件人</th><th>手机号</th><th>货架/格口</th><th>取件码</th><th>标记</th><th>入库时间</th><th>操作</th></tr>
      </thead>
      <tbody id="listBody"></tbody>
    </table>
    <div class="pager" id="pager"></div>
  </div>
</div>

<!-- 取件核验弹窗 -->
<div class="modal-overlay" id="pickupModal">
  <div class="modal">
    <div class="modal-title">取件核验</div>
    <div class="desc" style="margin-bottom:14px">
      <div class="dl">快递单号</div><div class="dv" id="cur-expressNo"></div>
      <div class="dl">收件人</div><div class="dv" id="cur-receiver"></div>
      <div class="dl">货架/格口</div><div class="dv" id="cur-shelfNo"></div>
    </div>
    <div class="form-item">
      <label class="form-label">取件码</label>
      <input class="form-input" id="pk-code" maxlength="6" style="max-width:none" placeholder="请输入 6 位取件码">
    </div>
    <div class="form-item">
      <label class="form-label">收件人手机号后 4 位</label>
      <input class="form-input" id="pk-last4" maxlength="4" style="max-width:none" placeholder="请输入手机号后 4 位">
    </div>
    <div class="form-item">
      <label class="form-label">取件方式</label>
      <label style="margin-right:14px"><input type="radio" name="pk-agent" value="0" checked onchange="toggleAgent()"> 本人取件</label>
      <label><input type="radio" name="pk-agent" value="1" onchange="toggleAgent()"> 他人代取</label>
    </div>
    <div id="agentFields" style="display:none; border-top:1px dashed #e7eae8; padding-top:12px">
      <div class="form-item">
        <label class="form-label">代取人姓名</label>
        <input class="form-input" id="pk-agentName" style="max-width:none">
      </div>
      <div class="form-item">
        <label class="form-label">代取人手机号</label>
        <input class="form-input" id="pk-agentPhone" style="max-width:none" maxlength="11">
      </div>
      <div class="form-item">
        <label class="form-label">与收件人关系（选填）</label>
        <input class="form-input" id="pk-agentRelation" style="max-width:none" placeholder="如：同学、室友">
      </div>
    </div>
    <div class="modal-foot">
      <button class="btn" onclick="closeModal('pickupModal')">取消</button>
      <button class="btn btn-primary" onclick="submitPickup()">确认取件</button>
    </div>
  </div>
</div>

<script>window.CTX='${pageContext.request.contextPath}';</script>
  <script src="${pageContext.request.contextPath}/js/api.js"></script>
<script>
var currentId = null;
var pageNum = 1, pageSize = 10;

function load() {
  var qs = '?pageNum=' + pageNum + '&pageSize=' + pageSize + '&status=0'
    + '&pickupCode=' + encodeURIComponent(v('q-pickupCode'))
    + '&expressNo=' + encodeURIComponent(v('q-expressNo'))
    + '&receiverPhone=' + encodeURIComponent(v('q-phone'));
  apiGet('/api/admin/packages' + qs).then(function (data) {
    document.getElementById('totalText').textContent = '（共 ' + data.total + ' 件）';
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
        + (p.remindFlag === 1 ? '<span class="tag tag-warning">已催取</span>' : '<span class="muted">-</span>') + '</td>'
        + '<td class="muted">' + formatTime(p.inboundTime) + '</td>'
        + '<td><button class="btn btn-primary btn-sm" onclick="openPickup(' + p.id + ', \'' + p.expressNo + '\', \'' + p.receiverName + '\', \'' + p.shelfNo + '\')">核验取件</button></td>'
        + '</tr>';
    });
    document.getElementById('listBody').innerHTML = rows
      || '<tr><td colspan="9" class="empty">没有待取包裹</td></tr>';
    renderPager(document.getElementById('pager'), data.total, pageNum, pageSize, function (p) {
      pageNum = p; load();
    });
  }).catch(function () {});
}

function search() { pageNum = 1; load(); }
function resetQuery() {
  set('q-pickupCode', ''); set('q-expressNo', ''); set('q-phone', '');
  pageNum = 1; load();
}

function openPickup(id, expressNo, receiverName, shelfNo) {
  currentId = id;
  t('cur-expressNo', expressNo); t('cur-receiver', receiverName); t('cur-shelfNo', shelfNo);
  set('pk-code', ''); set('pk-last4', ''); set('pk-agentName', ''); set('pk-agentPhone', ''); set('pk-agentRelation', '');
  document.querySelectorAll('input[name="pk-agent"]')[0].checked = true;
  toggleAgent();
  openModal('pickupModal');
}

function toggleAgent() {
  var isAgent = document.querySelector('input[name="pk-agent"]:checked').value === '1';
  document.getElementById('agentFields').style.display = isAgent ? 'block' : 'none';
}

function submitPickup() {
  var isAgent = document.querySelector('input[name="pk-agent"]:checked').value === '1';
  var body = {
    pickupCode: v('pk-code'),
    phoneLast4: v('pk-last4'),
    isAgent: isAgent ? 1 : 0,
  };
  if (!/^\d{6}$/.test(body.pickupCode)) { toast('取件码须为 6 位数字', 'error'); return; }
  if (!/^\d{4}$/.test(body.phoneLast4)) { toast('请输入手机号后 4 位', 'error'); return; }
  if (isAgent) {
    if (!v('pk-agentName')) { toast('代取需填写代取人姓名', 'error'); return; }
    if (!/^1\d{10}$/.test(v('pk-agentPhone'))) { toast('代取人手机号格式不正确', 'error'); return; }
    body.agentName = v('pk-agentName');
    body.agentPhone = v('pk-agentPhone');
    body.agentRelation = v('pk-agentRelation') || undefined;
  }
  apiPost('/api/admin/packages/' + currentId + '/pickup', body).then(function (data) {
    toast('取件成功：' + data.expressNo, 'success');
    closeModal('pickupModal');
    load();
  }).catch(function () {});
}

function v(id) { return document.getElementById(id).value.trim(); }
function set(id, val) { document.getElementById(id).value = val; }
function t(id, text) { document.getElementById(id).textContent = text; }
load();
</script>
</body>
</html>
