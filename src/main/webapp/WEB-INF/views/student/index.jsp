<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>我的待取包裹 - 校园快递驿站学员端</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/jspf/student-side.jsp">
  <jsp:param name="active" value="index"/>
</jsp:include>

<div class="main">
  <div class="page-title">我的待取包裹</div>

  <div class="card">
    <div class="card-title">包裹列表<span class="muted" id="countText"></span>
      <input class="form-input" id="q-keyword" placeholder="按快递单号 / 快递公司 / 货架号筛选"
             style="max-width:280px; float:right; width:280px" oninput="render()">
    </div>
    <div class="pkg-grid" id="pkgGrid"></div>
    <div class="empty" id="emptyTip" style="display:none">暂无待取包裹</div>
  </div>
</div>

<script>window.CTX='${pageContext.request.contextPath}';</script>
  <script src="${pageContext.request.contextPath}/js/api.js"></script>
<script>
var list = [];

function load() {
  apiGet('/api/student/packages?tab=waiting').then(function (data) {
    list = data || [];
    render();
  }).catch(function () {});
}

function render() {
  var kw = document.getElementById('q-keyword').value.trim().toLowerCase();
  var filtered = !kw ? list : list.filter(function (p) {
    return (p.expressNo || '').toLowerCase().indexOf(kw) >= 0
      || (p.company || '').toLowerCase().indexOf(kw) >= 0
      || (p.shelfNo || '').toLowerCase().indexOf(kw) >= 0;
  });
  document.getElementById('countText').textContent = '（' + filtered.length + ' 件）';
  var html = '';
  filtered.forEach(function (p) {
    html += '<div class="pkg-card">'
      + '<div style="display:flex; justify-content:space-between; align-items:center">'
      + '<span class="tag tag-info">' + p.company + '</span>'
      + '<span>' + (p.overdue ? '<span class="tag tag-danger">超期</span>' : '')
      + (p.remindFlag === 1 ? '<span class="tag tag-warning">驿站催取</span>' : '') + '</span>'
      + '</div>'
      + '<div class="pkg-code"><div class="muted" style="font-size:12px">取件码</div><div class="num">' + p.pickupCode + '</div></div>'
      + '<div class="pkg-line">单号：' + p.expressNo + '</div>'
      + '<div class="pkg-line">货架/格口：' + p.shelfNo + '</div>'
      + '<div class="pkg-line">入库时间：' + formatTime(p.inboundTime) + '</div>'
      + (p.overdue ? '<div class="tag tag-danger" style="margin-top:8px">包裹已超期，请尽快到驿站取件</div>' : '')
      + '</div>';
  });
  document.getElementById('pkgGrid').innerHTML = html;
  document.getElementById('emptyTip').style.display = filtered.length === 0 ? 'block' : 'none';
}
load();
</script>
</body>
</html>
