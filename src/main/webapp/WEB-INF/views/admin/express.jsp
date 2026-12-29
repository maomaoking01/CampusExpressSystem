<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>寄件管理 - 校园快递驿站管理端</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/jspf/admin-side.jsp">
  <jsp:param name="active" value="express"/>
</jsp:include>

<div class="main">
  <div class="page-title">寄件管理</div>

  <div class="card">
    <div class="card-title">筛选条件</div>
    <div class="inline-form">
      <div class="form-item"><label class="form-label">寄件单号</label><input class="form-input" id="q-orderNo" placeholder="模糊查询"></div>
      <div class="form-item"><label class="form-label">寄件人</label><input class="form-input" id="q-sender" placeholder="姓名模糊查询"></div>
      <div class="form-item">
        <label class="form-label">状态</label>
        <select class="form-select" id="q-status">
          <option value="">全部</option><option value="0">已登记</option><option value="1">已揽收</option>
          <option value="2">运输中</option><option value="3">已签收</option><option value="4">已取消</option>
        </select>
      </div>
      <div class="form-item">
        <button class="btn btn-primary" onclick="search()">查询</button>
        <button class="btn" onclick="resetQuery()">重置</button>
      </div>
    </div>
  </div>

  <div class="card">
    <div class="card-title">寄件单<span class="muted" id="totalText"></span></div>
    <table class="table">
      <thead>
        <tr><th>寄件单号</th><th>寄件人</th><th>收件人</th><th>目的地</th><th>公司</th><th>重量(kg)</th><th>运费(元)</th><th>状态</th><th>登记时间</th><th>操作</th></tr>
      </thead>
      <tbody id="listBody"></tbody>
    </table>
    <div class="pager" id="pager"></div>
  </div>
</div>

<!-- 录运费/完善信息弹窗 -->
<div class="modal-overlay" id="editModal">
  <div class="modal">
    <div class="modal-title">完善寄件单信息</div>
    <div class="form-item">
      <label class="form-label">重量(kg)</label>
      <input class="form-input" id="e-weight" type="number" step="0.5" min="0.01" max="999.99">
    </div>
    <div class="form-item">
      <label class="form-label">运费(元)<span class="muted">（由工作人员录入）</span></label>
      <input class="form-input" id="e-freight" type="number" step="1" min="0">
    </div>
    <div class="form-item">
      <label class="form-label">备注</label>
      <textarea class="form-textarea" id="e-remark" maxlength="200" style="max-width:none"></textarea>
    </div>
    <div class="modal-foot">
      <button class="btn" onclick="closeModal('editModal')">取消</button>
      <button class="btn btn-primary" onclick="submitEdit()">保存</button>
    </div>
  </div>
</div>

<!-- 详情弹窗 -->
<div class="modal-overlay" id="detailModal">
  <div class="modal" style="width:560px">
    <div class="modal-title">寄件详情</div>
    <div class="desc" id="detailDesc"></div>
    <div class="card-title" style="margin:16px 0 10px">状态流转时间线</div>
    <ul class="timeline" id="detailTimeline"></ul>
    <div class="modal-foot">
      <button class="btn" onclick="closeModal('detailModal')">关闭</button>
    </div>
  </div>
</div>

<script>window.CTX='${pageContext.request.contextPath}';</script>
  <script src="${pageContext.request.contextPath}/js/api.js"></script>
<script>
var NEXT_ACTION = { 0: '揽收', 1: '发运', 2: '签收' };
var editId = null;
var pageNum = 1, pageSize = 10;

function load() {
  var qs = '?pageNum=' + pageNum + '&pageSize=' + pageSize
    + '&orderNo=' + encodeURIComponent(v('q-orderNo'))
    + '&senderName=' + encodeURIComponent(v('q-sender'))
    + '&status=' + v('q-status');
  apiGet('/api/admin/expresses' + qs).then(function (data) {
    document.getElementById('totalText').textContent = '（共 ' + data.total + ' 条）';
    var rows = '';
    data.records.forEach(function (o) {
      var editable = o.status >= 0 && o.status <= 2;
      rows += '<tr>'
        + '<td>' + o.orderNo + '</td>'
        + '<td>' + o.senderName + '</td>'
        + '<td>' + o.receiverName + '</td>'
        + '<td class="muted" style="max-width:180px; overflow:hidden; text-overflow:ellipsis; white-space:nowrap">' + o.receiverAddress + '</td>'
        + '<td>' + o.company + '</td>'
        + '<td>' + o.weight + '</td>'
        + '<td>' + (o.freight == null ? '<span class="tag tag-warning">待录入</span>' : o.freight) + '</td>'
        + '<td>' + statusTag(o.status) + '</td>'
        + '<td class="muted">' + formatTime(o.createTime) + '</td>'
        + '<td style="white-space:nowrap">'
        + '<button class="btn btn-sm" onclick="openDetail(' + o.id + ')">详情</button>'
        + (editable ? '<button class="btn btn-sm" onclick="openEdit(' + o.id + ', ' + o.weight + ', ' + (o.freight == null ? 0 : o.freight) + ')">录运费</button>' : '')
        + (editable ? '<button class="btn btn-success btn-sm" onclick="advance(' + o.id + ', ' + o.status + ', \'' + o.orderNo + '\')">' + NEXT_ACTION[o.status] + '</button>' : '')
        + (editable ? '<button class="btn btn-danger btn-sm" onclick="cancelOrder(' + o.id + ', \'' + o.orderNo + '\')">取消</button>' : '')
        + '</td></tr>';
    });
    document.getElementById('listBody').innerHTML = rows || '<tr><td colspan="10" class="empty">没有符合条件的寄件单</td></tr>';
    renderPager(document.getElementById('pager'), data.total, pageNum, pageSize, function (p) {
      pageNum = p; load();
    });
  }).catch(function () {});
}

function search() { pageNum = 1; load(); }
function resetQuery() {
  set('q-orderNo', ''); set('q-sender', ''); document.getElementById('q-status').value = '';
  pageNum = 1; load();
}

function openEdit(id, weight, freight) {
  editId = id;
  document.getElementById('e-weight').value = weight;
  document.getElementById('e-freight').value = freight;
  document.getElementById('e-remark').value = '';
  openModal('editModal');
}

function submitEdit() {
  var body = {
    weight: parseFloat(document.getElementById('e-weight').value),
    freight: parseFloat(document.getElementById('e-freight').value),
    remark: document.getElementById('e-remark').value.trim() || undefined,
  };
  apiPut('/api/admin/expresses/' + editId, body).then(function () {
    toast('已保存', 'success');
    closeModal('editModal');
    load();
  }).catch(function () {});
}

function advance(id, status, orderNo) {
  var to = status + 1;
  inputBox('推进状态', '将 ' + orderNo + ' 推进为「' + STATUS_TEXT[to] + '」，可填备注（选填）', function (remark) {
    apiPost('/api/admin/expresses/' + id + '/status', { toStatus: to, remark: remark || undefined }).then(function () {
      toast('已推进为「' + STATUS_TEXT[to] + '」', 'success');
      load();
    }).catch(function () {});
  });
}

function cancelOrder(id, orderNo) {
  inputBox('取消寄件', '确定取消 ' + orderNo + ' 吗？可填取消原因（选填）', function (reason) {
    apiPost('/api/admin/expresses/' + id + '/cancel', { reason: reason || '' }).then(function () {
      toast('寄件单已取消', 'success');
      load();
    }).catch(function () {});
  });
}

function openDetail(id) {
  apiGet('/api/admin/expresses/' + id).then(function (data) {
    var o = data.order;
    document.getElementById('detailDesc').innerHTML =
      '<div class="dl">寄件单号</div><div class="dv">' + o.orderNo + '</div>'
      + '<div class="dl">寄件人</div><div class="dv">' + o.senderName + '（' + o.senderPhone + '）</div>'
      + '<div class="dl">收件人</div><div class="dv">' + o.receiverName + '（' + o.receiverPhone + '）</div>'
      + '<div class="dl">目的地</div><div class="dv">' + o.receiverAddress + '</div>'
      + '<div class="dl">快递公司</div><div class="dv">' + o.company + '</div>'
      + '<div class="dl">重量/运费</div><div class="dv">' + o.weight + ' kg / ' + (o.freight == null ? '待录入' : o.freight + ' 元') + '</div>'
      + '<div class="dl">当前状态</div><div class="dv">' + statusTag(o.status) + '</div>'
      + '<div class="dl">备注</div><div class="dv">' + (o.remark || '-') + '</div>'
      + (o.status === 4 ? '<div class="dl">取消原因</div><div class="dv">' + (o.cancelReason || '-') + '（' + formatTime(o.cancelTime) + '）</div>' : '');
    var items = '';
    (data.logs || []).forEach(function (log) {
      items += '<li><div class="tl-time">' + formatTime(log.createTime) + '</div>'
        + '<div class="tl-title">' + STATUS_TEXT[log.toStatus] + '</div>'
        + '<div class="tl-sub">操作人：' + log.operatorName + (log.remark ? '　备注：' + log.remark : '') + '</div></li>';
    });
    document.getElementById('detailTimeline').innerHTML = items || '<li><span class="muted">暂无流转记录</span></li>';
    openModal('detailModal');
  }).catch(function () {});
}

function v(id) { return document.getElementById(id).value.trim(); }
function set(id, val) { document.getElementById(id).value = val; }
load();
</script>
</body>
</html>
