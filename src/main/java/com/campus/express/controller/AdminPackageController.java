package com.campus.express.controller;

import com.campus.express.common.PageResult;
import com.campus.express.common.Result;
import com.campus.express.dto.PackageInboundDTO;
import com.campus.express.dto.PackageQueryDTO;
import com.campus.express.entity.Package;
import com.campus.express.service.PackageService;
import com.campus.express.vo.LoginVO;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端-包裹接口：入库登记、查询
 */
@RestController
@RequestMapping("/api/admin/packages")
@RequiredArgsConstructor
public class AdminPackageController {

    private final PackageService packageService;

    /** 包裹入库登记 */
    @PostMapping
    public Result<Package> inbound(@Valid @RequestBody PackageInboundDTO dto, HttpSession session) {
        return Result.ok(packageService.inbound(dto, LoginVO.current(session)));
    }

    /** 多条件分页查询 */
    @GetMapping
    public Result<PageResult<Package>> page(PackageQueryDTO query) {
        return Result.ok(packageService.page(query));
    }
}
