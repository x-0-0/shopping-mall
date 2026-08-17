package com.ecommerce.service;

import com.ecommerce.common.PageQuery;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.UmsOperationLog;
import com.ecommerce.vo.OperationLogVO;

public interface UmsOperationLogService {

    PageResult<OperationLogVO> listPage(PageQuery pageQuery);

    void add(UmsOperationLog log);

    void asyncSave(UmsOperationLog log);
}
