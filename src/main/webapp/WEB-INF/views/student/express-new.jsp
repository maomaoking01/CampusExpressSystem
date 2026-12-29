<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>寄件登记 - 校园快递驿站学员端</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/jspf/student-side.jsp">
  <jsp:param name="active" value="express-new"/>
</jsp:include>

<div class="main">
  <div class="page-title">寄件登记</div>

  <div class="card">
    <div class="card-title">填写寄件信息</div>
    <div class="tag tag-info" style="margin-bottom:14px">运费由驿站工作人员揽收时录入，无需在线支付；提交后可在「我的寄件」中随时查看进度</div>
    <div class="form-item">
      <label class="form-label">收件人姓名</label>
      <input class="form-input" id="f-receiverName">
    </div>
    <div class="form-item">
      <label class="form-label">收件人手机号</label>
      <input class="form-input" id="f-receiverPhone" maxlength="11">
    </div>
    <div class="form-item">
      <label class="form-label">目的地（省市区 + 详细地址）</label>
      <input class="form-input" id="f-receiverAddress" placeholder="如：湖南省长沙市岳麓区麓山路 1 号">
    </div>
    <div class="form-item">
      <label class="form-label">快递公司</label>
      <select class="form-select" id="f-company">
        <option value="">请选择</option>
        <option>顺丰速运</option><option>中通快递</option><option>圆通速递</option>
        <option>韵达快递</option><option>申通快递</option><option>京东物流</option>
        <option>中国邮政</option><option>极兔速递</option><option>菜鸟速递</option>
      </select>
    </div>
    <div class="form-item">
      <label class="form-label">重量(kg)</label>
      <input class="form-input" id="f-weight" type="number" step="0.5" min="0.01" max="999.99" value="1" style="width:180px">
    </div>
    <div class="form-item">
      <label class="form-label">备注（选填，如：易碎品、需要包装）</label>
      <textarea class="form-textarea" id="f-remark" maxlength="200" style="max-width:none"></textarea>
    </div>
    <button class="btn btn-primary" onclick="submit()">提交登记</button>
  </div>
</div>

<script>window.CTX='${pageContext.request.contextPath}';</script>
  <script src="${pageContext.request.contextPath}/js/api.js"></script>
<script>
function submit() {
  var body = {
    receiverName: v('f-receiverName'),
    receiverPhone: v('f-receiverPhone'),
    receiverAddress: v('f-receiverAddress'),
    company: v('f-company'),
    weight: parseFloat(v('f-weight')),
    remark: v('f-remark') || undefined,
  };
  if (!body.receiverName) { toast('请输入收件人姓名', 'error'); return; }
  if (!/^1\d{10}$/.test(body.receiverPhone)) { toast('手机号格式不正确', 'error'); return; }
  if (!body.receiverAddress) { toast('请输入目的地', 'error'); return; }
  if (!body.company) { toast('请选择快递公司', 'error'); return; }
  if (!(body.weight > 0)) { toast('请填写重量', 'error'); return; }
  apiPost('/api/student/expresses', body).then(function (data) {
    confirmBox('登记成功', '寄件单号：' + data.orderNo + '，可在「我的寄件」中随时查看进度', function () {
      location.href = (window.CTX || '') + '/student/express';
    });
    setTimeout(function () { location.href = (window.CTX || '') + '/student/express'; }, 2500);
  }).catch(function () {});
}

function v(id) { return document.getElementById(id).value.trim(); }
</script>
</body>
</html>
