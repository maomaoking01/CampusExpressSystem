<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!-- 管理端侧边栏：active 取值 index/inbound/pickup/packages/express/students -->
<aside class="side">
  <div class="side-logo">
    <div class="logo-name">校园快递驿站</div>
    <div class="logo-sub">管理端 · 快递驿站工作台</div>
  </div>
  <nav class="menu">
    <a class="menu-item ${param.active == 'index' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin"><span class="mi">📊</span>数据看板</a>
    <a class="menu-item ${param.active == 'inbound' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/inbound"><span class="mi">📥</span>包裹入库</a>
    <a class="menu-item ${param.active == 'pickup' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/pickup"><span class="mi">✅</span>取件核验</a>
    <a class="menu-item ${param.active == 'packages' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/packages"><span class="mi">🔍</span>包裹查询</a>
    <a class="menu-item ${param.active == 'express' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/express"><span class="mi">📤</span>寄件管理</a>
    <a class="menu-item ${param.active == 'students' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/students"><span class="mi">👥</span>学员列表</a>
  </nav>
  <div class="side-user">
    <div class="u-avatar">${empty sessionScope.loginUser ? '?' : fn:substring(sessionScope.loginUser.realName, 0, 1)}</div>
    <div class="u-name">${empty sessionScope.loginUser ? '管理员' : sessionScope.loginUser.realName}</div>
    <a class="u-logout" href="javascript:;" onclick="doLogout()">退出</a>
  </div>
</aside>
