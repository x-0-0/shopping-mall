package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.OmsLogisticsCompany;

import java.util.List;
import java.util.Map;

public interface OmsLogisticsCompanyService extends IService<OmsLogisticsCompany> {

    List<OmsLogisticsCompany> listAll();

    PageResult<OmsLogisticsCompany> listPage(Map<String, Object> params);

    void add(OmsLogisticsCompany company);

    void updateCompany(OmsLogisticsCompany company);

    void deleteById(Long id);

    void batchDelete(List<Long> ids);

    Map<String, Object> getTrack(String companyCode, String trackingNo);
}