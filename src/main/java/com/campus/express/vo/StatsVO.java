package com.campus.express.vo;

import lombok.Data;

/**
 * 首页看板统计数据
 */
@Data
public class StatsVO {

    /** 今日入库数 */
    private long todayInbound;

    /** 今日取件数 */
    private long todayTaken;

    /** 当前待取数 */
    private long waitingCount;

    /** 滞留件数（待取且超过超期天数） */
    private long overdueCount;

    /** 今日寄件数 */
    private long todayExpress;

    /** 注册学员数 */
    private long studentCount;
}
