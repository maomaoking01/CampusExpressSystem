<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>学员列表 - 校园快递驿站管理端</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/jspf/admin-side.jsp">
  <jsp:param name="active" value="students"/>
</jsp:include>

<div class="main">
  <div class="page-title">学员列表</div>

  <div class="card">
    <div class="card-title">搜索</div>
    <div class="inline-form">
      <div class="form-item"><label class="form-label">关键词</label><input class="form-input" id="q-keyword" placeholder="学号 / 姓名 / 手机号"></div>
      <div class="form-item">
        <button class="btn btn-primary" onclick="search()">查询</button>
        <button class="btn" onclick="resetQuery()">重置</button>
      </div>
    </div>
  </div>

  <div class="card">
    <div class="card-title">学员<span class="muted" id="totalText"></span></div>
    <table class="table">
      <thead>
        <tr><th>学号</th><th>姓名</th><th>手机号</th><th>待取件数</th><th>寄件单数</th><th>注册时间</th></tr>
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

function load() {
  apiGet('/api/admin/students?pageNum=' + pageNum + '&pageSize=' + pageSize
    + '&keyword=' + encodeURIComponent(v('q-keyword'))).then(function (data) {
    document.getElementById('totalText').textContent = '（共 ' + data.total + ' 人）';
    var rows = '';
    data.records.forEach(function (s) {
      rows += '<tr>'
        + '<td>' + s.username + '</td>'
        + '<td>' + s.realName + '</td>'
        + '<td>' + s.phone + '</td>'
        + '<td><span class="tag ' + (s.waitingCount > 0 ? 'tag-warning' : 'tag-info') + '">' + s.waitingCount + '</span></td>'
        + '<td><span class="tag ' + (s.expressCount > 0 ? 'tag-primary' : 'tag-info') + '">' + s.expressCount + '</span></td>'
        + '<td class="muted">' + formatTime(s.createTime) + '</td>'
        + '</tr>';
    });
    document.getElementById('listBody').innerHTML = rows || '<tr><td colspan="6" class="empty">没有符合条件的学员</td></tr>';
    renderPager(document.getElementById('pager'), data.total, pageNum, pageSize, function (p) {
      pageNum = p; load();
    });
  }).catch(function () {});
}

function search() { pageNum = 1; load(); }
function resetQuery() { set('q-keyword', ''); pageNum = 1; load(); }
function v(id) { return document.getElementById(id).value.trim(); }
function set(id, val) { document.getElementById(id).value = val; }
load();
</script>
</body>
</html>
