package com.campus.express.service;

import com.campus.express.common.PageResult;
import com.campus.express.vo.StudentVO;

/**
 * 学员管理服务：管理端学员列表
 */
public interface StudentService {

    /** 学员分页列表：支持按学号/姓名/手机号模糊搜索，附带待取件数与寄件单数 */
    PageResult<StudentVO> pageStudents(String keyword, long pageNum, long pageSize);
}
