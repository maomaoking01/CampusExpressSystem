package com.campus.express.vo;

import com.campus.express.entity.ExpressOrder;
import com.campus.express.entity.ExpressStatusLog;
import lombok.Data;

import java.util.List;

/**
 * 寄件单详情：单据信息 + 状态流转时间线（按时间正序）
 */
@Data
public class ExpressDetailVO {

    private ExpressOrder order;

    private List<ExpressStatusLog> logs;
}
