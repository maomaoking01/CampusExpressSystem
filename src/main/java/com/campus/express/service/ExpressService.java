package com.campus.express.service;

import com.campus.express.common.PageResult;
import com.campus.express.dto.ExpressCreateDTO;
import com.campus.express.dto.ExpressUpdateDTO;
import com.campus.express.dto.StatusAdvanceDTO;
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

    /** 管理端寄件单分页查询 */
    PageResult<ExpressOrder> adminPage(String orderNo, Integer status, String senderName,
                                       long pageNum, long pageSize);

    /** 管理端查看详情（含流转时间线） */
    ExpressDetailVO detailForAdmin(Long id);

    /** 管理端完善寄件单信息：录入运费 / 修改重量备注 */
    ExpressOrder updateInfo(Long id, ExpressUpdateDTO dto);

    /** 管理端推进状态：按「已登记→已揽收→运输中→已签收」顺序，写流转记录 */
    ExpressOrder advanceStatus(Long id, StatusAdvanceDTO dto, LoginVO operator);

    /** 管理员取消寄件：非终态均可取消，记录原因与时间 */
    ExpressOrder cancelByAdmin(Long id, String reason, LoginVO operator);

    /** 写一条状态流转记录 */
    void insertLog(Long orderId, Integer fromStatus, int toStatus, Long operatorId,
                   String operatorName, String remark);
}
