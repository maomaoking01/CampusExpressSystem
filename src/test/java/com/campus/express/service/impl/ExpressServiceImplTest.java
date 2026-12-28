package com.campus.express.service.impl;

import com.campus.express.common.BusinessException;
import com.campus.express.common.ExpressStatus;
import com.campus.express.dto.ExpressCreateDTO;
import com.campus.express.dto.ExpressUpdateDTO;
import com.campus.express.dto.StatusAdvanceDTO;
import com.campus.express.entity.ExpressOrder;
import com.campus.express.entity.ExpressStatusLog;
import com.campus.express.mapper.ExpressOrderMapper;
import com.campus.express.mapper.ExpressStatusLogMapper;
import com.campus.express.vo.ExpressDetailVO;
import com.campus.express.vo.LoginVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 寄件服务单元测试：覆盖寄件登记、状态顺序推进、越权/跳级拦截与取消规则
 */
@ExtendWith(MockitoExtension.class)
class ExpressServiceImplTest {

    @Mock
    private ExpressOrderMapper expressOrderMapper;

    @Mock
    private ExpressStatusLogMapper expressStatusLogMapper;

    @InjectMocks
    private ExpressServiceImpl expressService;

    private LoginVO student;
    private LoginVO admin;

    @BeforeEach
    void setUp() {
        student = new LoginVO();
        student.setId(2L);
        student.setUsername("2024001");
        student.setRealName("张三");
        student.setPhone("13800138001");
        student.setRole("STUDENT");

        admin = new LoginVO();
        admin.setId(1L);
        admin.setUsername("admin");
        admin.setRealName("驿站管理员");
        admin.setRole("ADMIN");
    }

    @Test
    @DisplayName("寄件登记成功：生成 S+日期+6位单号，初始已登记并写入首条流转记录")
    void createSuccess() {
        when(expressOrderMapper.selectCount(any())).thenReturn(0L);

        ExpressOrder created = expressService.create(createDTO(), student);

        String prefix = "S" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        assertTrue(created.getOrderNo().startsWith(prefix));
        assertEquals(6, created.getOrderNo().length() - prefix.length());
        assertEquals(ExpressStatus.REGISTERED, created.getStatus());
        assertEquals(student.getId(), created.getSenderId());
        assertEquals(student.getRealName(), created.getSenderName());
        assertEquals(new BigDecimal("1.50"), created.getWeight());
        verify(expressOrderMapper).insert(created);

        ArgumentCaptor<ExpressStatusLog> logCaptor = ArgumentCaptor.forClass(ExpressStatusLog.class);
        verify(expressStatusLogMapper).insert(logCaptor.capture());
        assertEquals(ExpressStatus.REGISTERED, logCaptor.getValue().getToStatus());
        assertEquals("寄件登记", logCaptor.getValue().getRemark());
        assertEquals(student.getRealName(), logCaptor.getValue().getOperatorName());
    }

    @Test
    @DisplayName("学员查看寄件详情：返回单据与按时间线正序的流转记录")
    void detailForStudentSuccess() {
        ExpressOrder order = orderWithStatus(ExpressStatus.TRANSPORTING);
        ExpressStatusLog log = new ExpressStatusLog();
        log.setOrderId(99L);
        log.setToStatus(ExpressStatus.TRANSPORTING);
        when(expressOrderMapper.selectById(99L)).thenReturn(order);
        when(expressStatusLogMapper.selectList(any())).thenReturn(Collections.singletonList(log));

        ExpressDetailVO vo = expressService.detailForStudent(99L, student);

        assertEquals(order, vo.getOrder());
        assertEquals(1, vo.getLogs().size());
        assertEquals(ExpressStatus.TRANSPORTING, vo.getLogs().get(0).getToStatus());
    }

    @Test
    @DisplayName("学员查看寄件详情：非本人寄件单被拒绝")
    void detailForStudentOtherSenderDenied() {
        ExpressOrder order = orderWithStatus(ExpressStatus.REGISTERED);
        order.setSenderId(999L);
        when(expressOrderMapper.selectById(99L)).thenReturn(order);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> expressService.detailForStudent(99L, student));
        assertEquals("寄件单不存在或无权查看", ex.getMessage());
        verifyNoInteractions(expressStatusLogMapper);
    }

    @Test
    @DisplayName("管理端推进状态：已登记 → 已揽收，并写入流转记录")
    void advanceStatusSuccess() {
        when(expressOrderMapper.selectById(99L)).thenReturn(orderWithStatus(ExpressStatus.REGISTERED));
        StatusAdvanceDTO dto = new StatusAdvanceDTO();
        dto.setToStatus(ExpressStatus.COLLECTED);
        dto.setRemark("已由驿站揽收");

        ExpressOrder result = expressService.advanceStatus(99L, dto, admin);

        assertEquals(ExpressStatus.COLLECTED, result.getStatus());
        verify(expressOrderMapper).updateById(result);
        ArgumentCaptor<ExpressStatusLog> captor = ArgumentCaptor.forClass(ExpressStatusLog.class);
        verify(expressStatusLogMapper).insert(captor.capture());
        assertEquals(ExpressStatus.REGISTERED, captor.getValue().getFromStatus());
        assertEquals(ExpressStatus.COLLECTED, captor.getValue().getToStatus());
        assertEquals("已由驿站揽收", captor.getValue().getRemark());
    }

    @Test
    @DisplayName("管理端推进状态：跳级 0→2 被拒绝")
    void advanceStatusSkipRejected() {
        when(expressOrderMapper.selectById(99L)).thenReturn(orderWithStatus(ExpressStatus.REGISTERED));
        StatusAdvanceDTO dto = new StatusAdvanceDTO();
        dto.setToStatus(ExpressStatus.TRANSPORTING);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> expressService.advanceStatus(99L, dto, admin));
        assertTrue(ex.getMessage().contains("状态流转不合法"));
        verify(expressOrderMapper, never()).updateById(any());
        verifyNoInteractions(expressStatusLogMapper);
    }

    @Test
    @DisplayName("管理端推进状态：已签收为终态，不可再推进")
    void advanceStatusFromSignedRejected() {
        when(expressOrderMapper.selectById(99L)).thenReturn(orderWithStatus(ExpressStatus.SIGNED));
        StatusAdvanceDTO dto = new StatusAdvanceDTO();
        dto.setToStatus(ExpressStatus.COLLECTED);

        assertThrows(BusinessException.class, () -> expressService.advanceStatus(99L, dto, admin));
        verify(expressOrderMapper, never()).updateById(any());
    }

    @Test
    @DisplayName("学员取消寄件：仅已登记可取消，并记录取消原因")
    void cancelByStudentSuccess() {
        when(expressOrderMapper.selectById(99L)).thenReturn(orderWithStatus(ExpressStatus.REGISTERED));

        ExpressOrder result = expressService.cancelByStudent(99L, "填错地址", student);

        assertEquals(ExpressStatus.CANCELLED, result.getStatus());
        assertEquals("填错地址", result.getCancelReason());
        assertNotNull(result.getCancelTime());
        verify(expressOrderMapper).updateById(result);
        verify(expressStatusLogMapper).insert(any(ExpressStatusLog.class));
    }

    @Test
    @DisplayName("学员取消寄件：已揽收后不允许取消")
    void cancelByStudentAfterCollectedRejected() {
        when(expressOrderMapper.selectById(99L)).thenReturn(orderWithStatus(ExpressStatus.COLLECTED));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> expressService.cancelByStudent(99L, null, student));
        assertEquals("仅「已登记」状态的寄件单可以取消", ex.getMessage());
        verify(expressOrderMapper, never()).updateById(any());
    }

    @Test
    @DisplayName("管理员取消寄件：已签收终态不可取消")
    void cancelByAdminSignedRejected() {
        when(expressOrderMapper.selectById(99L)).thenReturn(orderWithStatus(ExpressStatus.SIGNED));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> expressService.cancelByAdmin(99L, "测试", admin));
        assertEquals("当前状态不可取消（已签收、已取消为终态）", ex.getMessage());
        verify(expressOrderMapper, never()).updateById(any());
    }

    @Test
    @DisplayName("修改寄件信息：已签收寄件单不可修改")
    void updateInfoSignedRejected() {
        when(expressOrderMapper.selectById(99L)).thenReturn(orderWithStatus(ExpressStatus.SIGNED));
        ExpressUpdateDTO dto = new ExpressUpdateDTO();
        dto.setFreight(new BigDecimal("12.00"));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> expressService.updateInfo(99L, dto));
        assertEquals("已签收或已取消的寄件单不能再修改信息", ex.getMessage());
        verify(expressOrderMapper, never()).updateById(any());
    }

    @Test
    @DisplayName("状态规则：canAdvance 仅允许顺序推进一格，cancellable 排除终态")
    void statusRules() {
        assertTrue(ExpressStatus.canAdvance(0, 1));
        assertTrue(ExpressStatus.canAdvance(1, 2));
        assertTrue(ExpressStatus.canAdvance(2, 3));
        assertFalse(ExpressStatus.canAdvance(0, 2));
        assertFalse(ExpressStatus.canAdvance(3, 4));
        assertTrue(ExpressStatus.cancellable(ExpressStatus.REGISTERED));
        assertTrue(ExpressStatus.cancellable(ExpressStatus.TRANSPORTING));
        assertFalse(ExpressStatus.cancellable(ExpressStatus.SIGNED));
        assertFalse(ExpressStatus.cancellable(ExpressStatus.CANCELLED));
    }

    private ExpressCreateDTO createDTO() {
        ExpressCreateDTO dto = new ExpressCreateDTO();
        dto.setReceiverName("王五");
        dto.setReceiverPhone("13900139000");
        dto.setReceiverAddress("北京市海淀区学院路");
        dto.setCompany("中通");
        dto.setWeight(new BigDecimal("1.50"));
        return dto;
    }

    private ExpressOrder orderWithStatus(int status) {
        ExpressOrder o = new ExpressOrder();
        o.setId(99L);
        o.setOrderNo("S20261228000001");
        o.setSenderId(student.getId());
        o.setSenderName(student.getRealName());
        o.setSenderPhone(student.getPhone());
        o.setStatus(status);
        return o;
    }
}
