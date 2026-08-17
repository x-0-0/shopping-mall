package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.entity.PmsSystemConfig;
import com.ecommerce.mapper.PmsSystemConfigMapper;
import com.ecommerce.service.PmsSystemConfigService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PmsSystemConfigServiceImpl extends ServiceImpl<PmsSystemConfigMapper, PmsSystemConfig> implements PmsSystemConfigService {

    @Resource
    private ObjectMapper objectMapper;

    @Override
    public Map<String, Object> getSystemConfig() {
        Map<String, Object> config = new HashMap<>();
        Map<String, Object> site = new HashMap<>();
        Map<String, Object> payment = new HashMap<>();
        Map<String, Object> logistics = new HashMap<>();

        LambdaQueryWrapper<PmsSystemConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsSystemConfig::getStatus, 1);
        List<PmsSystemConfig> configList = list(wrapper);

        for (PmsSystemConfig configItem : configList) {
            String key = configItem.getConfigKey();
            String value = configItem.getConfigValue();

            if (key.startsWith("site.")) {
                site.put(key.substring(5), value);
            } else if (key.startsWith("payment.")) {
                payment.put(key.substring(8), value);
            } else if (key.startsWith("logistics.")) {
                logistics.put(key.substring(10), value);
            }
        }

        config.put("site", site);
        config.put("payment", payment);
        config.put("logistics", logistics);
        return config;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSystemConfig(Map<String, Object> config) {
        if (config.containsKey("site")) {
            Map<String, Object> site = (Map<String, Object>) config.get("site");
            saveConfigMap("site", site);
        }
        if (config.containsKey("payment")) {
            Map<String, Object> payment = (Map<String, Object>) config.get("payment");
            saveConfigMap("payment", payment);
        }
        if (config.containsKey("logistics")) {
            Map<String, Object> logistics = (Map<String, Object>) config.get("logistics");
            saveConfigMap("logistics", logistics);
        }
    }

    private void saveConfigMap(String prefix, Map<String, Object> map) {
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String key = prefix + "." + entry.getKey();
            String value = entry.getValue() != null ? entry.getValue().toString() : "";

            if (entry.getValue() instanceof List) {
                try {
                    value = objectMapper.writeValueAsString(entry.getValue());
                } catch (JsonProcessingException e) {
                    value = "";
                }
            }

            PmsSystemConfig config = getByKey(key);
            if (config != null) {
                config.setConfigValue(value);
                updateById(config);
            } else {
                config = new PmsSystemConfig();
                config.setConfigKey(key);
                config.setConfigValue(value);
                config.setStatus(1);
                save(config);
            }
        }
    }

    private PmsSystemConfig getByKey(String key) {
        LambdaQueryWrapper<PmsSystemConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsSystemConfig::getConfigKey, key);
        return getOne(wrapper);
    }
}