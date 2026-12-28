package com.campus.express.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.util.List;

/**
 * 统一分页响应结构
 */
@Data
public class PageResult<T> {

    private long total;      // 总条数
    private long pageNum;    // 当前页码
    private long pageSize;   // 每页条数
    private List<T> records; // 当前页数据

    public static <T> PageResult<T> of(IPage<T> page) {
        PageResult<T> p = new PageResult<>();
        p.total = page.getTotal();
        p.pageNum = page.getCurrent();
        p.pageSize = page.getSize();
        p.records = page.getRecords();
        return p;
    }
}
