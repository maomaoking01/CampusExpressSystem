// ============================================================
// 管理端公共脚本：统一布局（侧边菜单 + 顶栏）
// 页面模板写法：template: `${ADMIN_LAYOUT_PRE} 页面内容 ${ADMIN_LAYOUT_POST}`
// 页面 setup 需定义 activeMenu（当前页路径）与 adminName（通过 checkLogin 获得）
// ============================================================

const ADMIN_LAYOUT_PRE = `
<el-container class="admin-shell">
  <el-aside width="200px" class="admin-aside">
    <div class="admin-logo"><el-icon><Box/></el-icon><span>校园快递驿站</span></div>
    <el-menu :default-active="activeMenu" router background-color="#001529" text-color="#a6adb4"
             active-text-color="#ffffff">
      <el-menu-item index="/admin/inbound.html"><el-icon><Box/></el-icon><span>包裹入库</span></el-menu-item>
      <el-menu-item index="/admin/pickup.html"><el-icon><CircleCheck/></el-icon><span>取件核验</span></el-menu-item>
      <el-menu-item index="/admin/packages.html"><el-icon><Search/></el-icon><span>包裹查询</span></el-menu-item>
      <el-menu-item index="/admin/express.html"><el-icon><Promotion/></el-icon><span>寄件管理</span></el-menu-item>
      <el-menu-item index="/admin/index.html"><el-icon><DataLine/></el-icon><span>统计看板</span></el-menu-item>
      <el-menu-item index="/admin/students.html"><el-icon><User/></el-icon><span>学员列表</span></el-menu-item>
    </el-menu>
  </el-aside>
  <el-container>
    <el-header class="admin-header">
      <div class="admin-header-title">快递驿站管理端</div>
      <div class="admin-header-user">
        <el-icon><UserFilled/></el-icon>
        <span>{{ adminName || '管理员' }}</span>
        <el-button link type="danger" @click="doLogout">退出登录</el-button>
      </div>
    </el-header>
    <el-main class="admin-main">`;

const ADMIN_LAYOUT_POST = `
    </el-main>
  </el-container>
</el-container>`;
