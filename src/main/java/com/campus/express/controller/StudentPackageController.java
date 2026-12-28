package com.campus.express.controller;

import com.campus.express.common.Result;
import com.campus.express.entity.Package;
import com.campus.express.service.PackageService;
import com.campus.express.vo.LoginVO;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 学员端-我的包裹接口：待取（含取件码）/ 已取记录
 */
@RestController
@RequestMapping("/api/student/packages")
@RequiredArgsConstructor
public class StudentPackageController {

    private final PackageService packageService;

    /** 我的包裹列表：tab = waiting 待取（默认）/ taken 已取 */
    @GetMapping
    public Result<List<Package>> myPackages(@RequestParam(defaultValue = "waiting") String tab,
                                            HttpSession session) {
        return Result.ok(packageService.myPackages(tab, LoginVO.current(session)));
    }
}
