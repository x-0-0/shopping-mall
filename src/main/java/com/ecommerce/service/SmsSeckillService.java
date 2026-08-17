package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.common.PageResult;
import com.ecommerce.dto.SeckillActivityAddDTO;
import com.ecommerce.dto.SeckillSkuAddDTO;
import com.ecommerce.entity.SmsSeckillActivity;
import com.ecommerce.vo.SeckillActivityVO;
import com.ecommerce.vo.SeckillSkuVO;

import java.util.List;

public interface SmsSeckillService extends IService<SmsSeckillActivity> {

    PageResult<SeckillActivityVO> listActivities(Integer pageNum, Integer pageSize, String name, Integer status);

    void addActivity(SeckillActivityAddDTO dto);

    void updateActivity(SeckillActivityAddDTO dto);

    void deleteActivity(Long id);

    void addSeckillSku(SeckillSkuAddDTO dto);

    void updateSeckillStock(Long seckillSkuId, Integer stock);

    List<SeckillActivityVO> listCurrentActivities();

    List<SeckillSkuVO> getSeckillSkus(Long activityId);

    SeckillSkuVO getSeckillSkuDetail(Long seckillSkuId);

    String seckill(Long userId, Long seckillSkuId);

    String getSeckillResult(Long seckillSkuId);

    void preheatSeckillStock(Long activityId);

    void preheatSeckillProducts(Long activityId);

    List<SeckillSkuVO> listAllCurrentSeckillSkus();

    void updateActivityStatus(Long id, Integer status);

    void deleteSeckillSku(Long id);
}
