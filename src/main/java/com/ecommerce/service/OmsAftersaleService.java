package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.OmsAftersale;
import com.ecommerce.entity.OmsAftersaleItem;

import java.util.List;
import java.util.Map;

public interface OmsAftersaleService extends IService<OmsAftersale> {

    PageResult<OmsAftersale> listPage(Map<String, Object> params);

    OmsAftersale getDetail(Long id);

    void audit(Long id, Integer status, String remark);

    void confirmRefund(Long id);

    void handleAftersale(Long id, Map<String, Object> data);
}