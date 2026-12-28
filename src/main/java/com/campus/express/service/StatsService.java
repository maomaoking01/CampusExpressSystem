package com.campus.express.service;

import com.campus.express.vo.StatsVO;

/**
 * 统计服务：首页看板
 */
public interface StatsService {

    /** 看板统计：今日入库/取件、待取、滞留、今日寄件、学员数 */
    StatsVO dashboard();
}
