package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.entity.PmsSystemConfig;

import java.util.Map;

public interface PmsSystemConfigService extends IService<PmsSystemConfig> {

    Map<String, Object> getSystemConfig();

    void updateSystemConfig(Map<String, Object> config);
}