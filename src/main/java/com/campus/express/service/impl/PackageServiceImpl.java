package com.campus.express.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.express.common.BusinessException;
import com.campus.express.common.PageResult;
import com.campus.express.common.PackageStatus;
import com.campus.express.dto.PackageInboundDTO;
import com.campus.express.dto.PackageQueryDTO;
import com.campus.express.dto.PickupDTO;
import com.campus.express.entity.Package;
import com.campus.express.mapper.PackageMapper;
import com.campus.express.service.PackageService;
import com.campus.express.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 包裹服务实现
 */
@Service
@RequiredArgsConstructor
public class PackageServiceImpl implements PackageService {

    private final PackageMapper packageMapper;

    /** 超期天数（application.yml：campus.express.overdue-days） */
    @Value("${campus.express.overdue-days:3}")
    private int overdueDays;

    @Override
    public Package inbound(PackageInboundDTO dto, LoginVO operator) {
        // 快递单号唯一，防止重复入库
        Long exists = packageMapper.selectCount(new LambdaQueryWrapper<Package>()
                .eq(Package::getExpressNo, dto.getExpressNo()));
        if (exists > 0) {
            throw new BusinessException("该快递单号已入库，请勿重复登记");
        }

        Package p = new Package();
        p.setExpressNo(dto.getExpressNo());
        p.setCompany(dto.getCompany());
        p.setReceiverName(dto.getReceiverName());
        p.setReceiverPhone(dto.getReceiverPhone());
        p.setReceiverStudentNo(StringUtils.hasText(dto.getReceiverStudentNo()) ? dto.getReceiverStudentNo() : null);
        p.setShelfNo(dto.getShelfNo());
        p.setPickupCode(generatePickupCode());
        p.setStatus(PackageStatus.IN_STOCK);
        p.setInOperator(operator.getRealName());
        p.setInboundTime(LocalDateTime.now());
        p.setIsAgent(0);
        p.setRemindFlag(0);
        p.setOverdue(false);
        packageMapper.insert(p);
        return p;
    }

    /** 生成不重复的 6 位数字取件码 */
    private String generatePickupCode() {
        String code;
        do {
            code = RandomUtil.randomNumbers(6);
        } while (packageMapper.selectCount(new LambdaQueryWrapper<Package>()
                .eq(Package::getPickupCode, code)) > 0);
        return code;
    }

    @Override
    public PageResult<Package> page(PackageQueryDTO q) {
        long pageSize = Math.min(q.getPageSize() == null ? 10 : q.getPageSize(), 50);
        long pageNum = q.getPageNum() == null || q.getPageNum() < 1 ? 1 : q.getPageNum();

        // 注意：LambdaQueryWrapper 条件参数的 value 会立即求值，先判空再取值
        LocalDateTime startTime = q.getStartDate() == null ? null : q.getStartDate().atStartOfDay();
        LocalDateTime endTime = q.getEndDate() == null ? null : q.getEndDate().plusDays(1).atStartOfDay();

        LambdaQueryWrapper<Package> w = new LambdaQueryWrapper<>();
        if (q.getOverdueOnly() != null && q.getOverdueOnly() == 1) {
            // 仅看超期未取：待取 且 入库时间超过配置天数
            w.eq(Package::getStatus, PackageStatus.IN_STOCK)
                    .lt(Package::getInboundTime, LocalDateTime.now().minusDays(overdueDays));
        } else {
            w.eq(q.getStatus() != null, Package::getStatus, q.getStatus());
        }
        w.like(StringUtils.hasText(q.getExpressNo()), Package::getExpressNo, q.getExpressNo())
                .like(StringUtils.hasText(q.getReceiverPhone()), Package::getReceiverPhone, q.getReceiverPhone())
                .like(StringUtils.hasText(q.getReceiverName()), Package::getReceiverName, q.getReceiverName())
                .eq(StringUtils.hasText(q.getPickupCode()), Package::getPickupCode, q.getPickupCode())
                .ge(startTime != null, Package::getInboundTime, startTime)
                .lt(endTime != null, Package::getInboundTime, endTime)
                .orderByDesc(Package::getInboundTime);

        Page<Package> page = packageMapper.selectPage(new Page<>(pageNum, pageSize), w);
        page.getRecords().forEach(p -> p.setOverdue(isOverdue(p)));
        return PageResult.of(page);
    }

    /** 是否超期：待取 且 入库时间超过配置天数 */
    private boolean isOverdue(Package p) {
        return p.getStatus() == PackageStatus.IN_STOCK
                && p.getInboundTime().isBefore(LocalDateTime.now().minusDays(overdueDays));
    }

    @Override
    public Package pickup(Long id, PickupDTO dto, LoginVO operator) {
        Package p = packageMapper.selectById(id);
        if (p == null) {
            throw new BusinessException("包裹不存在");
        }
        // 防止重复取件：仅「待取」状态可核验
        if (p.getStatus() != PackageStatus.IN_STOCK) {
            throw new BusinessException("该包裹已取件，请勿重复核验");
        }
        // 核验取件码
        if (!p.getPickupCode().equals(dto.getPickupCode())) {
            throw new BusinessException("取件码不正确，请核对后重试");
        }
        // 核验收件人手机号后 4 位
        String phone = p.getReceiverPhone() == null ? "" : p.getReceiverPhone();
        String last4 = phone.length() >= 4 ? phone.substring(phone.length() - 4) : phone;
        if (!last4.equals(dto.getPhoneLast4())) {
            throw new BusinessException("手机号后 4 位不正确，请核对后重试");
        }
        // 代取：补录代取人信息；核验仍以收件人取件码 + 手机后 4 位为准
        if (dto.getIsAgent() != null && dto.getIsAgent() == 1) {
            if (!StringUtils.hasText(dto.getAgentName())) {
                throw new BusinessException("代取需填写代取人姓名");
            }
            if (!StringUtils.hasText(dto.getAgentPhone()) || !dto.getAgentPhone().matches("1\\d{10}")) {
                throw new BusinessException("代取人手机号格式不正确");
            }
            p.setIsAgent(1);
            p.setAgentName(dto.getAgentName());
            p.setAgentPhone(dto.getAgentPhone());
            p.setAgentRelation(StringUtils.hasText(dto.getAgentRelation()) ? dto.getAgentRelation() : null);
        } else {
            p.setIsAgent(0);
        }
        // 写入取件信息
        p.setStatus(PackageStatus.TAKEN);
        p.setTakenTime(LocalDateTime.now());
        p.setTakeOperator(operator.getRealName());
        packageMapper.updateById(p);
        p.setOverdue(false);
        return p;
    }

    @Override
    public Package remindToggle(Long id) {
        Package p = packageMapper.selectById(id);
        if (p == null) {
            throw new BusinessException("包裹不存在");
        }
        if (p.getStatus() != PackageStatus.IN_STOCK) {
            throw new BusinessException("已取件包裹无需催取");
        }
        p.setRemindFlag(p.getRemindFlag() != null && p.getRemindFlag() == 1 ? 0 : 1);
        packageMapper.updateById(p);
        p.setOverdue(isOverdue(p));
        return p;
    }

    @Override
    public List<Package> myPackages(String tab, LoginVO student) {
        boolean taken = "taken".equals(tab);
        LambdaQueryWrapper<Package> w = new LambdaQueryWrapper<Package>()
                // 按学员注册手机号匹配其包裹
                .eq(Package::getReceiverPhone, student.getPhone())
                .eq(Package::getStatus, taken ? PackageStatus.TAKEN : PackageStatus.IN_STOCK)
                .orderByDesc(taken ? Package::getTakenTime : Package::getInboundTime);
        List<Package> list = packageMapper.selectList(w);
        list.forEach(p -> p.setOverdue(isOverdue(p)));
        return list;
    }
}
