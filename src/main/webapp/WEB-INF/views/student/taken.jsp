<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>已取记录 - 校园快递驿站学员端</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/jspf/student-side.jsp">
  <jsp:param name="active" value="taken"/>
</jsp:include>

<div class="main">
  <div class="page-title">已取记录</div>

  <div class="card">
    <div class="card-title">记录<span class="muted" id="countText"></span></div>
    <table class="table">
      <thead>
        <tr><th>快递单号</th><th>公司</th><th>货架/格口</th><th>取件方式</th><th>代取人</th><th>取件时间</th><th>核验经办</th></tr>
      </thead>
      <tbody id="listBody"></tbody>
    </table>
    <div class="empty" id="emptyTip" style="display:none">暂无已取记录</div>
  </div>
</div>

<script>window.CTX='${pageContext.request.contextPath}';</script>
  <script src="${pageContext.request.contextPath}/js/api.js"></script>
<script>
function load() {
  apiGet('/api/student/packages?tab=taken').then(function (data) {
    var list = data || [];
    document.getElementById('countText').textContent = '（共 ' + list.length + ' 条）';
    var rows = '';
    list.forEach(function (p) {
      rows += '<tr>'
        + '<td>' + p.expressNo + '</td>'
        + '<td>' + p.company + '</td>'
        + '<td>' + p.shelfNo + '</td>'
        + '<td>' + (p.isAgent === 1 ? '<span class="tag tag-warning">代取</span>' : '<span class="tag tag-success">本人</span>') + '</td>'
        + '<td>' + (p.isAgent === 1 ? p.agentName + (p.agentRelation ? '<span class="muted">（' + p.agentRelation + '）</span>' : '') : '-') + '</td>'
        + '<td class="muted">' + formatTime(p.takenTime) + '</td>'
        + '<td>' + p.takeOperator + '</td>'
        + '</tr>';
    });
    document.getElementById('listBody').innerHTML = rows
      || '<tr><td colspan="7" class="empty">暂无已取记录</td></tr>';
  }).catch(function () {});
}
load();
</script>
</body>
</html>
