package com.campus.express.controller;

import com.campus.express.common.Result;
import com.campus.express.service.StatsService;
import com.campus.express.vo.StatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端-统计接口：首页看板
 */
@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
public class AdminStatsController {

    private final StatsService statsService;

    /** 看板统计 */
    @GetMapping("/dashboard")
    public Result<StatsVO> dashboard() {
        return Result.ok(statsService.dashboard());
    }
}
