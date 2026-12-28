<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!-- 学员端侧边栏：active 取值 index/taken/express-new/express/profile -->
<aside class="side">
  <div class="side-logo">
    <div class="logo-name">校园快递驿站</div>
    <div class="logo-sub">学员端 · 我的快递</div>
  </div>
  <nav class="menu">
    <a class="menu-item ${param.active == 'index' ? 'active' : ''}" href="/student"><span class="mi">📦</span>我的待取包裹</a>
    <a class="menu-item ${param.active == 'taken' ? 'active' : ''}" href="/student/taken"><span class="mi">🕘</span>已取记录</a>
    <a class="menu-item ${param.active == 'express-new' ? 'active' : ''}" href="/student/express-new"><span class="mi">📝</span>寄件登记</a>
    <a class="menu-item ${param.active == 'express' ? 'active' : ''}" href="/student/express"><span class="mi">🚚</span>我的寄件</a>
    <a class="menu-item ${param.active == 'profile' ? 'active' : ''}" href="/student/profile"><span class="mi">👤</span>个人信息</a>
  </nav>
  <div class="side-user">
    <div class="u-avatar">${empty sessionScope.loginUser ? '?' : fn:substring(sessionScope.loginUser.realName, 0, 1)}</div>
    <div class="u-name">${empty sessionScope.loginUser ? '学员' : sessionScope.loginUser.realName}</div>
    <a class="u-logout" href="javascript:;" onclick="doLogout()">退出</a>
  </div>
</aside>
