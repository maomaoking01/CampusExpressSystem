package com.campus.express.controller;

import com.campus.express.common.PageResult;
import com.campus.express.common.Result;
import com.campus.express.dto.CancelDTO;
import com.campus.express.dto.ExpressCreateDTO;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 学员端-寄件接口：寄件登记 / 我的寄件 / 取消
 */
@RestController
@RequestMapping("/api/student/expresses")
@RequiredArgsConstructor
public class StudentExpressController {

    private final ExpressService expressService;

    /** 寄件登记 */
    @PostMapping
    public Result<ExpressOrder> create(@Valid @RequestBody ExpressCreateDTO dto, HttpSession session) {
        return Result.ok(expressService.create(dto, LoginVO.current(session)));
    }

    /** 我的寄件分页列表 */
    @GetMapping
    public Result<PageResult<ExpressOrder>> myOrders(@RequestParam(required = false) Integer status,
                                                     @RequestParam(defaultValue = "1") long pageNum,
                                                     @RequestParam(defaultValue = "10") long pageSize,
                                                     HttpSession session) {
        LoginVO user = LoginVO.current(session);
        return Result.ok(expressService.myOrders(user.getId(), status, pageNum, pageSize));
    }

    /** 寄件单详情（含状态流转时间线） */
    @GetMapping("/{id}")
    public Result<ExpressDetailVO> detail(@PathVariable Long id, HttpSession session) {
        return Result.ok(expressService.detailForStudent(id, LoginVO.current(session)));
    }

    /** 学员取消寄件：仅「已登记」状态可取消 */
    @PostMapping("/{id}/cancel")
    public Result<ExpressOrder> cancel(@PathVariable Long id,
                                       @Valid @RequestBody(required = false) CancelDTO dto,
                                       HttpSession session) {
        String reason = dto == null ? null : dto.getReason();
        return Result.ok(expressService.cancelByStudent(id, reason, LoginVO.current(session)));
    }
}
