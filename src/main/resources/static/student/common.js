// ============================================================
// 学员端公共脚本：统一布局（顶部导航）
// 页面模板写法：template: `${STUDENT_LAYOUT_PRE} 页面内容 ${STUDENT_LAYOUT_POST}`
// 页面 setup 需定义 activeMenu（当前页路径）与 userName（通过 checkLogin 获得）
// ============================================================

const STUDENT_LAYOUT_PRE = `
<el-container class="student-shell">
  <el-header class="student-header">
    <div class="student-logo"><el-icon><Box/></el-icon><span>校园快递驿站</span></div>
    <el-menu mode="horizontal" :default-active="activeMenu" router class="student-menu" :ellipsis="false">
      <el-menu-item index="/student/index.html">我的待取包裹</el-menu-item>
      <el-menu-item index="/student/taken.html">已取记录</el-menu-item>
      <el-menu-item index="/student/express-new.html">寄件登记</el-menu-item>
      <el-menu-item index="/student/express.html">我的寄件</el-menu-item>
      <el-menu-item index="/student/profile.html">个人信息</el-menu-item>
    </el-menu>
    <div class="student-header-user">
      <el-icon><UserFilled/></el-icon>
      <span>{{ userName || '学员' }}</span>
      <el-button link type="danger" @click="doLogout">退出</el-button>
    </div>
  </el-header>
  <el-main class="student-main">`;

const STUDENT_LAYOUT_POST = `
  </el-main>
</el-container>`;
