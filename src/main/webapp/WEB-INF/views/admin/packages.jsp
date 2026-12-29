<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>包裹查询 - 校园快递驿站管理端</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/jspf/admin-side.jsp">
  <jsp:param name="active" value="packages"/>
</jsp:include>

<div class="main">
  <div class="page-title">包裹查询</div>

  <div class="card">
    <div class="card-title">筛选条件</div>
    <div class="inline-form">
      <div class="form-item"><label class="form-label">快递单号</label><input class="form-input" id="q-expressNo" placeholder="模糊查询"></div>
      <div class="form-item"><label class="form-label">手机号</label><input class="form-input" id="q-phone" placeholder="模糊查询"></div>
      <div class="form-item"><label class="form-label">收件人</label><input class="form-input" id="q-name" placeholder="模糊查询"></div>
      <div class="form-item"><label class="form-label">取件码</label><input class="form-input" id="q-pickupCode" placeholder="精确查询"></div>
      <div class="form-item">
        <label class="form-label">状态</label>
        <select class="form-select" id="q-status">
          <option value="">全部</option><option value="0">待取</option><option value="1">已取</option>
        </select>
      </div>
      <div class="form-item"><label class="form-label">入库起始</label><input class="form-input" id="q-start" type="date"></div>
      <div class="form-item"><label class="form-label">入库截止</label><input class="form-input" id="q-end" type="date"></div>
      <div class="form-item">
        <label class="form-label">仅超期</label>
        <label style="display:flex; align-items:center; gap:6px; height:36px"><input type="checkbox" id="q-overdue"> 只看待取超期</label>
      </div>
      <div class="form-item">
        <button class="btn btn-primary" onclick="search()">查询</button>
        <button class="btn" onclick="resetQuery()">重置</button>
      </div>
    </div>
  </div>

  <div class="card">
    <div class="card-title">查询结果<span class="muted" id="totalText"></span></div>
    <table class="table">
      <thead>
        <tr><th>快递单号</th><th>公司</th><th>收件人</th><th>手机号</th><th>学号</th><th>货架/格口</th><th>取件码</th><th>状态</th><th>入库时间</th><th>取件时间</th><th>操作</th></tr>
      </thead>
      <tbody id="listBody"></tbody>
    </table>
    <div class="pager" id="pager"></div>
  </div>
</div>

<script>window.CTX='${pageContext.request.contextPath}';</script>
  <script src="${pageContext.request.contextPath}/js/api.js"></script>
<script>
var pageNum = 1, pageSize = 10;

// 支持从看板跳转：?overdueOnly=1 直接筛选滞留件
if (urlParam('overdueOnly') === '1') {
  document.getElementById('q-overdue').checked = true;
}

function load() {
  var qs = '?pageNum=' + pageNum + '&pageSize=' + pageSize
    + '&expressNo=' + encodeURIComponent(v('q-expressNo'))
    + '&receiverPhone=' + encodeURIComponent(v('q-phone'))
    + '&receiverName=' + encodeURIComponent(v('q-name'))
    + '&pickupCode=' + encodeURIComponent(v('q-pickupCode'))
    + '&status=' + (v('q-status') === '' ? '' : v('q-status'))
    + '&startDate=' + v('q-start')
    + '&endDate=' + v('q-end')
    + (document.getElementById('q-overdue').checked ? '&overdueOnly=1' : '');
  apiGet('/api/admin/packages' + qs).then(function (data) {
    document.getElementById('totalText').textContent = '（共 ' + data.total + ' 条）';
    var rows = '';
    data.records.forEach(function (p) {
      rows += '<tr>'
        + '<td>' + p.expressNo + '</td>'
        + '<td>' + p.company + '</td>'
        + '<td>' + p.receiverName + '</td>'
        + '<td>' + p.receiverPhone + '</td>'
        + '<td>' + (p.receiverStudentNo || '-') + '</td>'
        + '<td>' + p.shelfNo + '</td>'
        + '<td class="pickup-code">' + p.pickupCode + '</td>'
        + '<td>' + (p.overdue ? '<span class="tag tag-danger">超期</span>' : '')
        + (p.remindFlag === 1 ? '<span class="tag tag-warning">已催取</span>' : '')
        + '<span class="tag ' + (p.status === 1 ? 'tag-success' : 'tag-warning') + '">' + (p.status === 1 ? '已取' : '待取') + '</span></td>'
        + '<td class="muted">' + formatTime(p.inboundTime) + '</td>'
        + '<td class="muted">' + formatTime(p.takenTime) + '</td>'
        + '<td>' + (p.status === 0
          ? '<button class="btn btn-warn btn-sm" onclick="toggleRemind(' + p.id + ', this)">' + (p.remindFlag === 1 ? '取消催取' : '标记催取') + '</button>'
          : '<span class="muted">-</span>') + '</td>'
        + '</tr>';
    });
    document.getElementById('listBody').innerHTML = rows || '<tr><td colspan="11" class="empty">没有符合条件的包裹</td></tr>';
    renderPager(document.getElementById('pager'), data.total, pageNum, pageSize, function (p) {
      pageNum = p; load();
    });
  }).catch(function () {});
}

function search() { pageNum = 1; load(); }
function resetQuery() {
  ['q-expressNo', 'q-phone', 'q-name', 'q-pickupCode', 'q-start', 'q-end'].forEach(function (id) { set(id, ''); });
  document.getElementById('q-status').value = '';
  document.getElementById('q-overdue').checked = false;
  pageNum = 1; load();
}

function toggleRemind(id, btn) {
  apiPost('/api/admin/packages/' + id + '/remind').then(function (data) {
    toast(data.remindFlag === 1 ? '已标记催取' : '已取消催取标记', 'success');
    btn.textContent = data.remindFlag === 1 ? '取消催取' : '标记催取';
  }).catch(function () {});
}

function v(id) { return document.getElementById(id).value.trim(); }
function set(id, val) { document.getElementById(id).value = val; }
load();
</script>
</body>
</html>
