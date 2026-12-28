package com.campus.express.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.express.common.BusinessException;
import com.campus.express.common.Role;
import com.campus.express.dto.LoginDTO;
import com.campus.express.dto.RegisterDTO;
import com.campus.express.dto.UpdateMeDTO;
import com.campus.express.entity.SysUser;
import com.campus.express.mapper.SysUserMapper;
import com.campus.express.service.AuthService;
import com.campus.express.vo.LoginVO;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 认证服务实现
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void register(RegisterDTO dto) {
        // 学号唯一
        Long exists = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (exists > 0) {
            throw new BusinessException("该学号已注册");
        }
        // 手机号唯一：手机号是包裹匹配与取件核验的依据，不允许重复
        Long phoneUsed = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getPhone, dto.getPhone()));
        if (phoneUsed > 0) {
            throw new BusinessException("该手机号已被其他账号使用");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setRole(Role.STUDENT);
        sysUserMapper.insert(user);
    }

    @Override
    public LoginVO login(LoginDTO dto, HttpSession session) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }
        LoginVO vo = LoginVO.from(user);
        session.setAttribute(LoginVO.SESSION_KEY, vo);
        return vo;
    }

    @Override
    public LoginVO me(HttpSession session) {
        return LoginVO.current(session);
    }

    @Override
    public LoginVO updateMe(UpdateMeDTO dto, HttpSession session) {
        LoginVO current = LoginVO.current(session);
        SysUser user = sysUserMapper.selectById(current.getId());
        if (user == null) {
            throw new BusinessException("账号不存在");
        }
        // 修改密码：需先校验原密码
        if (StringUtils.hasText(dto.getNewPassword())) {
            if (!StringUtils.hasText(dto.getOldPassword())
                    || !passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
                throw new BusinessException("原密码不正确");
            }
            user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        }
        if (StringUtils.hasText(dto.getRealName())) {
            user.setRealName(dto.getRealName());
        }
        if (StringUtils.hasText(dto.getPhone()) && !dto.getPhone().equals(user.getPhone())) {
            Long used = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getPhone, dto.getPhone())
                    .ne(SysUser::getId, user.getId()));
            if (used > 0) {
                throw new BusinessException("该手机号已被其他账号使用");
            }
            user.setPhone(dto.getPhone());
        }
        sysUserMapper.updateById(user);
        // 同步刷新 Session 中的登录信息
        LoginVO vo = LoginVO.from(user);
        session.setAttribute(LoginVO.SESSION_KEY, vo);
        return vo;
    }
}
