package com.campus.express.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.express.common.BusinessException;
import com.campus.express.common.PackageStatus;
import com.campus.express.dto.PackageInboundDTO;
import com.campus.express.dto.PackageQueryDTO;
import com.campus.express.dto.PickupDTO;
import com.campus.express.entity.Package;
import com.campus.express.mapper.PackageMapper;
import com.campus.express.vo.LoginVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 包裹服务单元测试：覆盖入库、取件码/手机后4位核验、代取与超期标记
 */
@ExtendWith(MockitoExtension.class)
class PackageServiceImplTest {

    @Mock
    private PackageMapper packageMapper;

    @InjectMocks
    private PackageServiceImpl packageService;

    private LoginVO admin;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(packageService, "overdueDays", 3);
        admin = new LoginVO();
        admin.setId(1L);
        admin.setUsername("admin");
        admin.setRealName("驿站管理员");
        admin.setRole("ADMIN");
    }

    @Test
    @DisplayName("入库成功：生成 6 位数字取件码，状态为待取，经办人正确")
    void inboundSuccess() {
        PackageInboundDTO dto = inboundDTO();
        when(packageMapper.selectCount(any())).thenReturn(0L, 0L, 0L);

        Package saved = packageService.inbound(dto, admin);

        ArgumentCaptor<Package> captor = ArgumentCaptor.forClass(Package.class);
        verify(packageMapper).insert(captor.capture());
        assertEquals(captor.getValue(), saved);
        assertNotNull(saved.getPickupCode());
        assertTrue(saved.getPickupCode().matches("\\d{6}"));
        assertEquals(PackageStatus.IN_STOCK, saved.getStatus());
        assertEquals("驿站管理员", saved.getInOperator());
        assertEquals(0, saved.getIsAgent());
        assertEquals(false, saved.getOverdue());
        assertEquals("SF1234567890", saved.getExpressNo());
    }

    @Test
    @DisplayName("入库失败：快递单号重复")
    void inboundDuplicateExpressNo() {
        when(packageMapper.selectCount(any())).thenReturn(1L);

        BusinessException ex = assertThrows(BusinessException.class, () -> packageService.inbound(inboundDTO(), admin));
        assertEquals("该快递单号已入库，请勿重复登记", ex.getMessage());
        verify(packageMapper, never()).insert(any());
    }

    @Test
    @DisplayName("本人取件成功：核验取件码与手机号后 4 位，状态改为已取")
    void pickupSelfSuccess() {
        Package p = stockPackage();
        when(packageMapper.selectById(10L)).thenReturn(p);
        PickupDTO dto = pickupDTO("123456", "8001", 0);

        Package result = packageService.pickup(10L, dto, admin);

        assertEquals(PackageStatus.TAKEN, result.getStatus());
        assertNotNull(result.getTakenTime());
        assertEquals("驿站管理员", result.getTakeOperator());
        assertEquals(0, result.getIsAgent());
        assertFalse(result.getOverdue());
        verify(packageMapper).updateById(p);
    }

    @Test
    @DisplayName("取件失败：取件码错误")
    void pickupWrongCode() {
        when(packageMapper.selectById(10L)).thenReturn(stockPackage());
        PickupDTO dto = pickupDTO("000000", "8001", 0);

        BusinessException ex = assertThrows(BusinessException.class, () -> packageService.pickup(10L, dto, admin));
        assertEquals("取件码不正确，请核对后重试", ex.getMessage());
        verify(packageMapper, never()).updateById(any());
    }

    @Test
    @DisplayName("取件失败：手机号后 4 位错误")
    void pickupWrongPhoneLast4() {
        when(packageMapper.selectById(10L)).thenReturn(stockPackage());
        PickupDTO dto = pickupDTO("123456", "9999", 0);

        BusinessException ex = assertThrows(BusinessException.class, () -> packageService.pickup(10L, dto, admin));
        assertEquals("手机号后 4 位不正确，请核对后重试", ex.getMessage());
    }

    @Test
    @DisplayName("取件失败：重复核验已取包裹")
    void pickupAlreadyTaken() {
        Package p = stockPackage();
        p.setStatus(PackageStatus.TAKEN);
        when(packageMapper.selectById(10L)).thenReturn(p);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> packageService.pickup(10L, pickupDTO("123456", "8001", 0), admin));
        assertEquals("该包裹已取件，请勿重复核验", ex.getMessage());
    }

    @Test
    @DisplayName("代取成功：核验仍以收件人凭证为准，补录代取人姓名手机号与关系")
    void pickupAgentSuccess() {
        when(packageMapper.selectById(10L)).thenReturn(stockPackage());
        PickupDTO dto = pickupDTO("123456", "8001", 1);
        dto.setAgentName("李四");
        dto.setAgentPhone("13900139000");
        dto.setAgentRelation("同学");

        Package result = packageService.pickup(10L, dto, admin);

        assertEquals(1, result.getIsAgent());
        assertEquals("李四", result.getAgentName());
        assertEquals("13900139000", result.getAgentPhone());
        assertEquals("同学", result.getAgentRelation());
        assertEquals(PackageStatus.TAKEN, result.getStatus());
        verify(packageMapper).updateById(result);
    }

    @Test
    @DisplayName("代取失败：未填写代取人姓名")
    void pickupAgentMissingName() {
        when(packageMapper.selectById(10L)).thenReturn(stockPackage());
        PickupDTO dto = pickupDTO("123456", "8001", 1);
        dto.setAgentPhone("13900139000");

        BusinessException ex = assertThrows(BusinessException.class, () -> packageService.pickup(10L, dto, admin));
        assertEquals("代取需填写代取人姓名", ex.getMessage());
        verify(packageMapper, never()).updateById(any());
    }

    @Test
    @DisplayName("代取失败：代取人手机号格式不正确")
    void pickupAgentInvalidPhone() {
        when(packageMapper.selectById(10L)).thenReturn(stockPackage());
        PickupDTO dto = pickupDTO("123456", "8001", 1);
        dto.setAgentName("李四");
        dto.setAgentPhone("12345");

        BusinessException ex = assertThrows(BusinessException.class, () -> packageService.pickup(10L, dto, admin));
        assertEquals("代取人手机号格式不正确", ex.getMessage());
    }

    @Test
    @DisplayName("我的待取：按手机号匹配并动态计算超期标记")
    void myPackagesOverdueFlag() {
        Package overdue = stockPackage();
        overdue.setInboundTime(LocalDateTime.now().minusDays(5));
        Package fresh = stockPackage();
        fresh.setId(11L);
        fresh.setInboundTime(LocalDateTime.now().minusDays(1));
        when(packageMapper.selectList(any())).thenReturn(Arrays.asList(overdue, fresh));

        List<Package> list = packageService.myPackages("pending", student());

        assertEquals(2, list.size());
        assertTrue(list.get(0).getOverdue());
        assertFalse(list.get(1).getOverdue());
    }

    @Test
    @DisplayName("我的已取：已取包裹不显示超期")
    void myTakenPackagesNotOverdue() {
        Package taken = stockPackage();
        taken.setStatus(PackageStatus.TAKEN);
        taken.setInboundTime(LocalDateTime.now().minusDays(10));
        when(packageMapper.selectList(any())).thenReturn(Collections.singletonList(taken));

        List<Package> list = packageService.myPackages("taken", student());

        assertEquals(1, list.size());
        assertFalse(list.get(0).getOverdue());
    }

    @Test
    @DisplayName("管理端分页查询：返回记录逐条标记超期")
    void pageMarksOverdue() {
        Package overdue = stockPackage();
        overdue.setInboundTime(LocalDateTime.now().minusDays(4));
        Page<Package> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(overdue));
        page.setTotal(1);
        when(packageMapper.selectPage(any(), any())).thenReturn(page);
        PackageQueryDTO q = new PackageQueryDTO();

        List<Package> records = packageService.page(q).getRecords();
        assertEquals(1, records.size());
        assertTrue(records.get(0).getOverdue());
    }

    private PackageInboundDTO inboundDTO() {
        PackageInboundDTO dto = new PackageInboundDTO();
        dto.setExpressNo("SF1234567890");
        dto.setCompany("顺丰");
        dto.setReceiverName("张三");
        dto.setReceiverPhone("13800138001");
        dto.setShelfNo("A-01");
        return dto;
    }

    private Package stockPackage() {
        Package p = new Package();
        p.setId(10L);
        p.setExpressNo("SF1234567890");
        p.setReceiverName("张三");
        p.setReceiverPhone("13800138001");
        p.setPickupCode("123456");
        p.setStatus(PackageStatus.IN_STOCK);
        p.setInboundTime(LocalDateTime.now().minusHours(2));
        p.setIsAgent(0);
        p.setRemindFlag(0);
        return p;
    }

    private PickupDTO pickupDTO(String code, String last4, Integer isAgent) {
        PickupDTO dto = new PickupDTO();
        dto.setPickupCode(code);
        dto.setPhoneLast4(last4);
        dto.setIsAgent(isAgent);
        return dto;
    }

    private LoginVO student() {
        LoginVO vo = new LoginVO();
        vo.setId(2L);
        vo.setUsername("2024001");
        vo.setRealName("张三");
        vo.setPhone("13800138001");
        vo.setRole("STUDENT");
        return vo;
    }
}
