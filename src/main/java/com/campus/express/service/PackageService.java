package com.campus.express.service;

import com.campus.express.common.PageResult;
import com.campus.express.dto.PackageInboundDTO;
import com.campus.express.dto.PackageQueryDTO;
import com.campus.express.entity.Package;
import com.campus.express.vo.LoginVO;

/**
 * 包裹服务：入库登记 / 查询
 */
public interface PackageService {

    /** 包裹入库：单号查重 + 生成唯一取件码 */
    Package inbound(PackageInboundDTO dto, LoginVO operator);

    /** 管理端多条件分页查询 */
    PageResult<Package> page(PackageQueryDTO query);
}
