package com.campus.express.service.impl;

import com.campus.express.common.BusinessException;
import com.campus.express.common.Role;
import com.campus.express.dto.LoginDTO;
import com.campus.express.dto.RegisterDTO;
import com.campus.express.dto.UpdateMeDTO;
import com.campus.express.entity.SysUser;
import com.campus.express.mapper.SysUserMapper;
import com.campus.express.vo.LoginVO;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 认证服务单元测试：覆盖学员注册查重、密码加密、登录会话与个人信息修改
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private SysUserMapper sysUserMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private HttpSession session;

    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterDTO registerDTO;

    @BeforeEach
    void setUp() {
        registerDTO = new RegisterDTO();
        registerDTO.setUsername("2024009");
        registerDTO.setPassword("123456");
        registerDTO.setRealName("测试学员");
        registerDTO.setPhone("13800138009");
    }

    @Test
    @DisplayName("注册成功：学号手机号唯一，密码 BCrypt 加密并固定为 STUDENT 角色")
    void registerSuccess() {
        when(sysUserMapper.selectCount(any())).thenReturn(0L, 0L);
        when(passwordEncoder.encode("123456")).thenReturn("$2a$10$encoded");

        authService.register(registerDTO);

        ArgumentCaptor<SysUser> captor = ArgumentCaptor.forClass(SysUser.class);
        verify(sysUserMapper).insert(captor.capture());
        SysUser saved = captor.getValue();
        assertEquals("2024009", saved.getUsername());
        assertEquals("$2a$10$encoded", saved.getPassword());
        assertEquals("测试学员", saved.getRealName());
        assertEquals("13800138009", saved.getPhone());
        assertEquals(Role.STUDENT, saved.getRole());
        verify(passwordEncoder).encode("123456");
    }

    @Test
    @DisplayName("注册失败：学号已存在")
    void registerDuplicateUsername() {
        when(sysUserMapper.selectCount(any())).thenReturn(1L);

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.register(registerDTO));
        assertEquals("该学号已注册", ex.getMessage());
        verify(sysUserMapper, never()).insert(any());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    @DisplayName("注册失败：手机号已被占用")
    void registerDuplicatePhone() {
        when(sysUserMapper.selectCount(any())).thenReturn(0L, 1L);

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.register(registerDTO));
        assertEquals("该手机号已被其他账号使用", ex.getMessage());
        verify(sysUserMapper, never()).insert(any());
    }

    @Test
    @DisplayName("登录成功：校验密码后写入 Session")
    void loginSuccess() {
        SysUser user = baseUser();
        LoginDTO dto = new LoginDTO();
        dto.setUsername("2024001");
        dto.setPassword("501590");
        when(sysUserMapper.selectOne(any())).thenReturn(user);
        when(passwordEncoder.matches("501590", user.getPassword())).thenReturn(true);

        LoginVO vo = authService.login(dto, session);

        assertEquals(1L, vo.getId());
        assertEquals("2024001", vo.getUsername());
        assertEquals(Role.STUDENT, vo.getRole());
        verify(session).setAttribute(LoginVO.SESSION_KEY, vo);
    }

    @Test
    @DisplayName("登录失败：账号不存在或密码错误")
    void loginWrongPassword() {
        SysUser user = baseUser();
        LoginDTO dto = new LoginDTO();
        dto.setUsername("2024001");
        dto.setPassword("wrong");
        when(sysUserMapper.selectOne(any())).thenReturn(user);
        when(passwordEncoder.matches("wrong", user.getPassword())).thenReturn(false);

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.login(dto, session));
        assertEquals("账号或密码错误", ex.getMessage());
        verify(session, never()).setAttribute(any(), any());
    }

    @Test
    @DisplayName("修改个人信息：改密码必须先校验原密码")
    void updateMeWrongOldPassword() {
        LoginVO current = LoginVO.from(baseUser());
        when(session.getAttribute(LoginVO.SESSION_KEY)).thenReturn(current);
        when(sysUserMapper.selectById(1L)).thenReturn(baseUser());
        UpdateMeDTO dto = new UpdateMeDTO();
        dto.setOldPassword("wrong");
        dto.setNewPassword("654321");

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.updateMe(dto, session));
        assertEquals("原密码不正确", ex.getMessage());
        verify(sysUserMapper, never()).updateById(any());
    }

    @Test
    @DisplayName("修改个人信息：手机号不可与其他账号冲突")
    void updateMePhoneConflict() {
        LoginVO current = LoginVO.from(baseUser());
        when(session.getAttribute(LoginVO.SESSION_KEY)).thenReturn(current);
        when(sysUserMapper.selectById(1L)).thenReturn(baseUser());
        when(sysUserMapper.selectCount(any())).thenReturn(1L);
        UpdateMeDTO dto = new UpdateMeDTO();
        dto.setPhone("13900139000");

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.updateMe(dto, session));
        assertEquals("该手机号已被其他账号使用", ex.getMessage());
        verify(sysUserMapper, never()).updateById(any());
    }

    private SysUser baseUser() {
        SysUser user = new SysUser();
        user.setId(1L);
        user.setUsername("2024001");
        user.setPassword("$2a$10$hash");
        user.setRealName("张三");
        user.setPhone("13800138001");
        user.setRole(Role.STUDENT);
        return user;
    }
}
