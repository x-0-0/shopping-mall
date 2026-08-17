package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("oms_order_item")
public class OmsOrderItem extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long orderId;

    private String orderNo;

    private Long spuId;

    private Long skuId;

    private String productName;

    private String productImage;

    private String specValues;

    private BigDecimal price;

    private Integer quantity;

    private BigDecimal totalAmount;

    public String getSkuName() {
        return this.productName;
    }

    public String getSkuPic() {
        return this.productImage;
    }

    public String getSkuAttrs() {
        return this.specValues;
    }

    public Integer getSkuQuantity() {
        return this.quantity;
    }
}