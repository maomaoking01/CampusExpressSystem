package com.campus.express.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.express.common.PackageStatus;
import com.campus.express.common.PageResult;
import com.campus.express.common.Role;
import com.campus.express.entity.Package;
import com.campus.express.entity.SysUser;
import com.campus.express.mapper.ExpressOrderMapper;
import com.campus.express.mapper.PackageMapper;
import com.campus.express.mapper.SysUserMapper;
import com.campus.express.service.StudentService;
import com.campus.express.vo.StudentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 学员管理服务实现
 */
@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final SysUserMapper sysUserMapper;
    private final PackageMapper packageMapper;
    private final ExpressOrderMapper expressOrderMapper;

    @Override
    public PageResult<StudentVO> pageStudents(String keyword, long pageNum, long pageSize) {
        LambdaQueryWrapper<SysUser> w = new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRole, Role.STUDENT)
                .and(StringUtils.hasText(keyword), x -> x
                        .like(SysUser::getUsername, keyword)
                        .or().like(SysUser::getRealName, keyword)
                        .or().like(SysUser::getPhone, keyword))
                .orderByDesc(SysUser::getCreateTime);
        Page<SysUser> page = sysUserMapper.selectPage(new Page<>(pageNum, Math.min(pageSize, 50)), w);
        List<SysUser> users = page.getRecords();

        // 附带统计：待取件数（按手机号）、寄件单数（按学员 id）
        Map<String, Long> waitingByPhone = countByGroup(users.stream().map(SysUser::getPhone).distinct().toList(),
                phone -> packageMapper.selectMaps(new QueryWrapper<Package>()
                        .select("receiver_phone", "count(*) as cnt")
                        .eq("status", PackageStatus.IN_STOCK)
                        .in("receiver_phone", phone)
                        .groupBy("receiver_phone")),
                "receiver_phone");
        Map<Long, Long> expressBySender = countByGroup(users.stream().map(SysUser::getId).distinct().toList(),
                ids -> expressOrderMapper.selectMaps(new QueryWrapper<com.campus.express.entity.ExpressOrder>()
                        .select("sender_id", "count(*) as cnt")
                        .in("sender_id", ids)
                        .groupBy("sender_id")),
                "sender_id");

        List<StudentVO> vos = users.stream().map(u -> {
            StudentVO vo = new StudentVO();
            vo.setId(u.getId());
            vo.setUsername(u.getUsername());
            vo.setRealName(u.getRealName());
            vo.setPhone(u.getPhone());
            vo.setCreateTime(u.getCreateTime());
            vo.setWaitingCount(waitingByPhone.getOrDefault(u.getPhone(), 0L));
            vo.setExpressCount(expressBySender.getOrDefault(u.getId(), 0L));
            return vo;
        }).collect(Collectors.toList());

        Page<StudentVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(vos);
        return PageResult.of(voPage);
    }

    /** 通用：按分组统计 count，返回 分组值 -> 数量 的映射 */
    private <K> Map<K, Long> countByGroup(List<K> keys,
                                          Function<List<K>, List<Map<String, Object>>> queryFn,
                                          String groupColumn) {
        if (keys.isEmpty()) {
            return Map.of();
        }
        return queryFn.apply(keys).stream().collect(Collectors.toMap(
                row -> {
                    Object key = row.get(groupColumn);
                    @SuppressWarnings("unchecked")
                    K cast = (K) key;
                    return cast;
                },
                row -> ((Number) row.get("cnt")).longValue()
        ));
    }
}
