// ============================================================
// 前端公共脚本：axios 封装 + 通用工具函数（所有页面引入）
// 依赖顺序：element-plus -> axios -> common.js
// ============================================================

/**
 * 统一 API 请求封装：
 * - 后端统一返回 { code, message, data }，code !== 0 时自动弹出错误提示并 reject
 * - 页面中调用：api.get('/api/xxx').then(body => body.data)
 */
const api = axios.create({ timeout: 15000 });
api.interceptors.response.use(
  function (resp) {
    const body = resp.data;
    if (body && typeof body.code === 'number' && body.code !== 0) {
      ElementPlus.ElMessage.error(body.message || '请求失败');
      return Promise.reject(new Error(body.message || '请求失败'));
    }
    return body;
  },
  function (err) {
    ElementPlus.ElMessage.error('网络异常，请稍后重试');
    return Promise.reject(err);
  }
);

/**
 * 时间显示格式化：'2026-12-28T10:00:00' -> '2026-12-28 10:00:00'
 */
function formatTime(s) {
  if (!s) return '-';
  return String(s).replace('T', ' ').slice(0, 19);
}

/**
 * 注册 Element Plus 图标组件（页面创建 Vue app 后调用）
 */
function registerIcons(app) {
  Object.entries(ElementPlusIconsVue).forEach(function (entry) {
    app.component(entry[0], entry[1]);
  });
}

/**
 * 校验登录态与角色（role 传 'ADMIN' / 'STUDENT' / 不传）；
 * 未登录或角色不符时提示并自动跳回登录页
 */
function checkLogin(role) {
  return api.get('/api/auth/me').then(function (body) {
    if (role && body.data.role !== role) {
      ElementPlus.ElMessage.warning('账号角色不符，请使用对应账号登录');
      throw new Error('role mismatch');
    }
    return body.data;
  }).catch(function (e) {
    setTimeout(function () { location.href = '/login.html'; }, 800);
    throw e;
  });
}

/**
 * 寄件/包裹状态标签映射（后端状态码 -> 中文文案）
 */
const STATUS_TEXT = {
  0: '已登记', 1: '已揽收', 2: '运输中', 3: '已签收', 4: '已取消'
};

/**
 * 退出登录：清 Session 后回登录页
 */
function doLogout() {
  api.post('/api/auth/logout').finally(function () {
    location.href = '/login.html';
  });
}
