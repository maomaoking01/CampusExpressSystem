<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>数据看板 - 校园快递驿站管理端</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/jspf/admin-side.jsp">
  <jsp:param name="active" value="index"/>
</jsp:include>

<div class="main">
  <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:16px">
    <div class="page-title" style="margin-bottom:0">数据看板</div>
    <button class="btn" onclick="load()">↻ 刷新</button>
  </div>

  <div class="stat-grid" id="statGrid">
    <div class="stat-card"><div class="stat-num" style="color:#2f54eb" id="st-todayInbound">-</div><div class="stat-label">今日入库（件）</div></div>
    <div class="stat-card"><div class="stat-num" style="color:#2e9e5b" id="st-todayTaken">-</div><div class="stat-label">今日取件（件）</div></div>
    <div class="stat-card"><div class="stat-num" style="color:#f0862c" id="st-todayExpress">-</div><div class="stat-label">今日寄件（单）</div></div>
    <div class="stat-card"><div class="stat-num" style="color:#4062d8" id="st-waitingCount">-</div><div class="stat-label">当前待取（件）</div></div>
    <div class="stat-card"><div class="stat-num" style="color:#e5484d" id="st-overdueCount">-</div><div class="stat-label">滞留件 / 超期（件）</div></div>
    <div class="stat-card"><div class="stat-num" style="color:#13a8a8" id="st-studentCount">-</div><div class="stat-label">注册学员（人）</div></div>
  </div>

  <div class="card" style="margin-top:16px">
    <div class="card-title">快捷入口</div>
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/inbound">包裹入库</a>
    <a class="btn btn-success" href="${pageContext.request.contextPath}/admin/pickup">取件核验</a>
    <a class="btn btn-warn" href="${pageContext.request.contextPath}/admin/packages?overdueOnly=1">查看滞留件</a>
    <a class="btn" href="${pageContext.request.contextPath}/admin/express">寄件管理</a>
    <a class="btn" href="${pageContext.request.contextPath}/admin/students">学员列表</a>
  </div>
</div>

<script>window.CTX='${pageContext.request.contextPath}';</script>
  <script src="${pageContext.request.contextPath}/js/api.js"></script>
<script>
function load() {
  apiGet('/api/admin/stats/dashboard').then(function (data) {
    document.getElementById('st-todayInbound').textContent = data.todayInbound;
    document.getElementById('st-todayTaken').textContent = data.todayTaken;
    document.getElementById('st-todayExpress').textContent = data.todayExpress;
    document.getElementById('st-waitingCount').textContent = data.waitingCount;
    document.getElementById('st-overdueCount').textContent = data.overdueCount;
    document.getElementById('st-studentCount').textContent = data.studentCount;
  }).catch(function () {});
}
load();
</script>
</body>
</html>
