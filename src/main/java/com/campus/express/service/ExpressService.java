package com.campus.express.service;

import com.campus.express.common.PageResult;
import com.campus.express.dto.ExpressCreateDTO;
import com.campus.express.entity.ExpressOrder;
import com.campus.express.vo.ExpressDetailVO;
import com.campus.express.vo.LoginVO;

/**
 * 寄件服务：学员寄件登记 / 我的寄件 / 管理端推进与取消
 */
public interface ExpressService {

    /** 学员寄件登记：生成唯一单号并写入「已登记」流转记录 */
    ExpressOrder create(ExpressCreateDTO dto, LoginVO sender);

    /** 学员我的寄件分页列表 */
    PageResult<ExpressOrder> myOrders(Long senderId, Integer status, long pageNum, long pageSize);

    /** 学员查看寄件单详情（含流转时间线），校验归属 */
    ExpressDetailVO detailForStudent(Long id, LoginVO sender);

    /** 学员取消寄件：仅「已登记」状态可取消 */
    ExpressOrder cancelByStudent(Long id, String reason, LoginVO sender);

    /** 写一条状态流转记录 */
    void insertLog(Long orderId, Integer fromStatus, int toStatus, Long operatorId,
                   String operatorName, String remark);
}
