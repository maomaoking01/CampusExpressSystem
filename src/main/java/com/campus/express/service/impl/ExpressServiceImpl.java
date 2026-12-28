package com.campus.express.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.express.common.BusinessException;
import com.campus.express.common.ExpressStatus;
import com.campus.express.common.PageResult;
import com.campus.express.dto.ExpressCreateDTO;
import com.campus.express.entity.ExpressOrder;
import com.campus.express.entity.ExpressStatusLog;
import com.campus.express.mapper.ExpressOrderMapper;
import com.campus.express.mapper.ExpressStatusLogMapper;
import com.campus.express.service.ExpressService;
import com.campus.express.vo.ExpressDetailVO;
import com.campus.express.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 寄件服务实现
 */
@Service
@RequiredArgsConstructor
public class ExpressServiceImpl implements ExpressService {

    private final ExpressOrderMapper expressOrderMapper;
    private final ExpressStatusLogMapper expressStatusLogMapper;

    @Override
    public ExpressOrder create(ExpressCreateDTO dto, LoginVO sender) {
        ExpressOrder o = new ExpressOrder();
        o.setOrderNo(generateOrderNo());
        o.setSenderId(sender.getId());
        o.setSenderName(sender.getRealName());
        o.setSenderPhone(sender.getPhone());
        o.setReceiverName(dto.getReceiverName());
        o.setReceiverPhone(dto.getReceiverPhone());
        o.setReceiverAddress(dto.getReceiverAddress());
        o.setCompany(dto.getCompany());
        o.setWeight(dto.getWeight());
        o.setRemark(StringUtils.hasText(dto.getRemark()) ? dto.getRemark() : null);
        o.setStatus(ExpressStatus.REGISTERED);
        expressOrderMapper.insert(o);
        // 写入登记流转记录
        insertLog(o.getId(), null, ExpressStatus.REGISTERED, sender.getId(), sender.getRealName(), "寄件登记");
        return o;
    }

    /** 生成不重复寄件单号：S + 日期 + 随机 6 位 */
    private String generateOrderNo() {
        String prefix = "S" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String orderNo;
        do {
            orderNo = prefix + RandomUtil.randomNumbers(6);
        } while (expressOrderMapper.selectCount(new LambdaQueryWrapper<ExpressOrder>()
                .eq(ExpressOrder::getOrderNo, orderNo)) > 0);
        return orderNo;
    }

    @Override
    public PageResult<ExpressOrder> myOrders(Long senderId, Integer status, long pageNum, long pageSize) {
        LambdaQueryWrapper<ExpressOrder> w = new LambdaQueryWrapper<ExpressOrder>()
                .eq(ExpressOrder::getSenderId, senderId)
                .eq(status != null, ExpressOrder::getStatus, status)
                .orderByDesc(ExpressOrder::getCreateTime);
        Page<ExpressOrder> page = expressOrderMapper.selectPage(new Page<>(pageNum, Math.min(pageSize, 50)), w);
        return PageResult.of(page);
    }

    @Override
    public ExpressDetailVO detailForStudent(Long id, LoginVO sender) {
        ExpressOrder o = expressOrderMapper.selectById(id);
        if (o == null || !o.getSenderId().equals(sender.getId())) {
            throw new BusinessException("寄件单不存在或无权查看");
        }
        return buildDetail(o);
    }

    @Override
    public ExpressOrder cancelByStudent(Long id, String reason, LoginVO sender) {
        ExpressOrder o = expressOrderMapper.selectById(id);
        if (o == null || !o.getSenderId().equals(sender.getId())) {
            throw new BusinessException("寄件单不存在或无权操作");
        }
        if (o.getStatus() != ExpressStatus.REGISTERED) {
            throw new BusinessException("仅「已登记」状态的寄件单可以取消");
        }
        String finalReason = StringUtils.hasText(reason) ? reason : "学员主动取消";
        o.setStatus(ExpressStatus.CANCELLED);
        o.setCancelTime(LocalDateTime.now());
        o.setCancelReason(finalReason);
        expressOrderMapper.updateById(o);
        insertLog(o.getId(), ExpressStatus.REGISTERED, ExpressStatus.CANCELLED,
                sender.getId(), sender.getRealName(), finalReason);
        return o;
    }

    /** 组装详情：单据 + 流转时间线（按写入顺序正序） */
    private ExpressDetailVO buildDetail(ExpressOrder o) {
        ExpressDetailVO vo = new ExpressDetailVO();
        vo.setOrder(o);
        vo.setLogs(expressStatusLogMapper.selectList(new LambdaQueryWrapper<ExpressStatusLog>()
                .eq(ExpressStatusLog::getOrderId, o.getId())
                .orderByAsc(ExpressStatusLog::getId)));
        return vo;
    }

    @Override
    public void insertLog(Long orderId, Integer fromStatus, int toStatus, Long operatorId,
                          String operatorName, String remark) {
        ExpressStatusLog log = new ExpressStatusLog();
        log.setOrderId(orderId);
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setOperatorId(operatorId);
        log.setOperatorName(operatorName);
        log.setRemark(StringUtils.hasText(remark) ? remark : null);
        expressStatusLogMapper.insert(log);
    }
}
