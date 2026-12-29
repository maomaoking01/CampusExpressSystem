<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>我的寄件 - 校园快递驿站学员端</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/jspf/student-side.jsp">
  <jsp:param name="active" value="express"/>
</jsp:include>

<div class="main">
  <div class="page-title">我的寄件</div>

  <div class="card">
    <div class="card-title">寄件单<span class="muted" id="totalText"></span>
      <select class="form-select" id="q-status" style="float:right; width:130px" onchange="search()">
        <option value="">全部状态</option>
        <option value="0">已登记</option><option value="1">已揽收</option>
        <option value="2">运输中</option><option value="3">已签收</option><option value="4">已取消</option>
      </select>
    </div>
    <table class="table">
      <thead>
        <tr><th>寄件单号</th><th>收件人</th><th>目的地</th><th>公司</th><th>重量(kg)</th><th>运费(元)</th><th>状态</th><th>登记时间</th><th>操作</th></tr>
      </thead>
      <tbody id="listBody"></tbody>
    </table>
    <div class="pager" id="pager"></div>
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
var pageNum = 1, pageSize = 10;

function load() {
  var status = document.getElementById('q-status').value;
  apiGet('/api/student/expresses?pageNum=' + pageNum + '&pageSize=' + pageSize
    + (status === '' ? '' : '&status=' + status)).then(function (data) {
    document.getElementById('totalText').textContent = '（共 ' + data.total + ' 单）';
    var rows = '';
    data.records.forEach(function (o) {
      rows += '<tr>'
        + '<td>' + o.orderNo + '</td>'
        + '<td>' + o.receiverName + '</td>'
        + '<td class="muted" style="max-width:180px; overflow:hidden; text-overflow:ellipsis; white-space:nowrap">' + o.receiverAddress + '</td>'
        + '<td>' + o.company + '</td>'
        + '<td>' + o.weight + '</td>'
        + '<td>' + (o.freight == null ? '<span class="tag tag-warning">待录入</span>' : o.freight) + '</td>'
        + '<td>' + statusTag(o.status) + '</td>'
        + '<td class="muted">' + formatTime(o.createTime) + '</td>'
        + '<td style="white-space:nowrap">'
        + '<button class="btn btn-sm" onclick="openDetail(' + o.id + ')">详情</button>'
        + (o.status === 0 ? '<button class="btn btn-danger btn-sm" onclick="cancelOrder(' + o.id + ', \'' + o.orderNo + '\')">取消</button>' : '')
        + '</td></tr>';
    });
    document.getElementById('listBody').innerHTML = rows || '<tr><td colspan="9" class="empty">暂无寄件单</td></tr>';
    renderPager(document.getElementById('pager'), data.total, pageNum, pageSize, function (p) {
      pageNum = p; load();
    });
  }).catch(function () {});
}

function search() { pageNum = 1; load(); }

function openDetail(id) {
  apiGet('/api/student/expresses/' + id).then(function (data) {
    var o = data.order;
    document.getElementById('detailDesc').innerHTML =
      '<div class="dl">寄件单号</div><div class="dv">' + o.orderNo + '</div>'
      + '<div class="dl">收件人</div><div class="dv">' + o.receiverName + '（' + o.receiverPhone + '）</div>'
      + '<div class="dl">目的地</div><div class="dv">' + o.receiverAddress + '</div>'
      + '<div class="dl">快递公司</div><div class="dv">' + o.company + '</div>'
      + '<div class="dl">重量/运费</div><div class="dv">' + o.weight + ' kg / ' + (o.freight == null ? '待驿站录入' : o.freight + ' 元') + '</div>'
      + '<div class="dl">当前状态</div><div class="dv">' + statusTag(o.status) + '</div>'
      + '<div class="dl">登记时间</div><div class="dv">' + formatTime(o.createTime) + '</div>'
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

function cancelOrder(id, orderNo) {
  inputBox('取消寄件', '确定取消 ' + orderNo + ' 吗？可填取消原因（选填）', function (reason) {
    apiPost('/api/student/expresses/' + id + '/cancel', { reason: reason || '' }).then(function () {
      toast('寄件单已取消', 'success');
      load();
    }).catch(function () {});
  });
}
load();
</script>
</body>
</html>
