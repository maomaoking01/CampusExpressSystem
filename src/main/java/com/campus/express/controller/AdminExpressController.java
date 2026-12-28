package com.campus.express.controller;

import com.campus.express.common.PageResult;
import com.campus.express.common.Result;
import com.campus.express.dto.CancelDTO;
import com.campus.express.dto.ExpressUpdateDTO;
import com.campus.express.dto.StatusAdvanceDTO;
import com.campus.express.entity.ExpressOrder;
import com.campus.express.service.ExpressService;
import com.campus.express.vo.ExpressDetailVO;
import com.campus.express.vo.LoginVO;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端-寄件接口：查询 / 录运费 / 推进状态 / 取消
 */
@RestController
@RequestMapping("/api/admin/expresses")
@RequiredArgsConstructor
public class AdminExpressController {

    private final ExpressService expressService;

    /** 寄件单分页查询 */
    @GetMapping
    public Result<PageResult<ExpressOrder>> page(@RequestParam(required = false) String orderNo,
                                                 @RequestParam(required = false) Integer status,
                                                 @RequestParam(required = false) String senderName,
                                                 @RequestParam(defaultValue = "1") long pageNum,
                                                 @RequestParam(defaultValue = "10") long pageSize) {
        return Result.ok(expressService.adminPage(orderNo, status, senderName, pageNum, pageSize));
    }

    /** 寄件单详情（含状态流转时间线） */
    @GetMapping("/{id}")
    public Result<ExpressDetailVO> detail(@PathVariable Long id) {
        return Result.ok(expressService.detailForAdmin(id));
    }

    /** 完善寄件单信息：录入运费 / 修改重量备注 */
    @PutMapping("/{id}")
    public Result<ExpressOrder> updateInfo(@PathVariable Long id, @Valid @RequestBody ExpressUpdateDTO dto) {
        return Result.ok(expressService.updateInfo(id, dto));
    }

    /** 推进状态：已登记 → 已揽收 → 运输中 → 已签收 */
    @PostMapping("/{id}/status")
    public Result<ExpressOrder> advance(@PathVariable Long id, @Valid @RequestBody StatusAdvanceDTO dto,
                                        HttpSession session) {
        return Result.ok(expressService.advanceStatus(id, dto, LoginVO.current(session)));
    }

    /** 管理员取消寄件：非终态均可取消 */
    @PostMapping("/{id}/cancel")
    public Result<ExpressOrder> cancel(@PathVariable Long id,
                                       @Valid @RequestBody(required = false) CancelDTO dto,
                                       HttpSession session) {
        String reason = dto == null ? null : dto.getReason();
        return Result.ok(expressService.cancelByAdmin(id, reason, LoginVO.current(session)));
    }
}
