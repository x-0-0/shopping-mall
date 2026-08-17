package com.ecommerce.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SeckillActivityVO {

    private Long id;

    private String name;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer status;

    private String bannerUrl;

    private String notice;

    private Integer sort;

    private LocalDateTime createTime;

    private List<SeckillSkuVO> skuList;
}
