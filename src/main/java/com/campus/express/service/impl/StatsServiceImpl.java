package com.campus.express.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.express.common.ExpressStatus;
import com.campus.express.common.PackageStatus;
import com.campus.express.common.Role;
import com.campus.express.entity.ExpressOrder;
import com.campus.express.entity.Package;
import com.campus.express.entity.SysUser;
import com.campus.express.mapper.ExpressOrderMapper;
import com.campus.express.mapper.PackageMapper;
import com.campus.express.mapper.SysUserMapper;
import com.campus.express.service.StatsService;
import com.campus.express.vo.StatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 统计服务实现：直接按条件 count，数据量小足够用
 */
@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final PackageMapper packageMapper;
    private final ExpressOrderMapper expressOrderMapper;
    private final SysUserMapper sysUserMapper;

    /** 超期天数（与包裹查询口径一致） */
    @Value("${campus.express.overdue-days:3}")
    private int overdueDays;

    @Override
    public StatsVO dashboard() {
        LocalDateTime todayStart = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime overdueLine = LocalDateTime.now().minusDays(overdueDays);

        StatsVO vo = new StatsVO();
        vo.setTodayInbound(packageMapper.selectCount(new LambdaQueryWrapper<Package>()
                .ge(Package::getInboundTime, todayStart)));
        vo.setTodayTaken(packageMapper.selectCount(new LambdaQueryWrapper<Package>()
                .eq(Package::getStatus, PackageStatus.TAKEN)
                .ge(Package::getTakenTime, todayStart)));
        vo.setWaitingCount(packageMapper.selectCount(new LambdaQueryWrapper<Package>()
                .eq(Package::getStatus, PackageStatus.IN_STOCK)));
        vo.setOverdueCount(packageMapper.selectCount(new LambdaQueryWrapper<Package>()
                .eq(Package::getStatus, PackageStatus.IN_STOCK)
                .lt(Package::getInboundTime, overdueLine)));
        vo.setTodayExpress(expressOrderMapper.selectCount(new LambdaQueryWrapper<ExpressOrder>()
                .ge(ExpressOrder::getCreateTime, todayStart)));
        vo.setStudentCount(sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRole, Role.STUDENT)));
        return vo;
    }
}
