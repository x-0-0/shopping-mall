package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.common.PageResult;
import com.ecommerce.context.UserContext;
import com.ecommerce.dto.*;
import com.ecommerce.entity.*;
import com.ecommerce.enums.OrderStatusEnum;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.OmsOrderItemMapper;
import com.ecommerce.mapper.OmsOrderMapper;
import com.ecommerce.mapper.PmsProductSkuMapper;
import com.ecommerce.mapper.UmsUserAddressMapper;
import com.ecommerce.service.OmsOrderService;
import com.ecommerce.utils.RedisUtil;
import com.ecommerce.utils.SnowFlakeUtil;
import com.ecommerce.vo.*;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import javax.annotation.Resource;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class OmsOrderServiceImpl extends ServiceImpl<OmsOrderMapper, OmsOrder> implements OmsOrderService {

    @Resource
    private OmsOrderItemMapper orderItemMapper;

    @Resource
    private PmsProductSkuMapper productSkuMapper;

    @Resource
    private UmsUserAddressMapper userAddressMapper;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private com.ecommerce.mq.MessageProducer messageProducer;

    @Value("${mall.redis.prefix.order-token:mall:order:token:}")
    private String orderTokenPrefix;

    @Value("${mall.redis.prefix.lock:mall:lock:}")
    private String lockPrefix;

    @Value("${mall.order.pay-timeout:1800}")
    private Integer payTimeout;

    private static final String ORDER_TIMEOUT_PREFIX = "mall:order:timeout:";
    private static final String ORDER_ITEM_CACHE_PREFIX = "mall:cache:order:item:";

    @Override
    public OrderConfirmVO confirmOrder(OrderCreateDTO dto) {
        Long userId = UserContext.getUserId();
        OrderConfirmVO vo = new OrderConfirmVO();

        List<OrderItemDTO> skuList = dto.getSkuList();
        if (skuList == null || skuList.isEmpty()) {
            throw new BusinessException("商品列表不能为空");
        }

        List<OrderItemVO> orderItemVOList = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemDTO itemDTO : skuList) {
            PmsProductSku sku = productSkuMapper.selectById(itemDTO.getSkuId());
            if (sku == null || sku.getStatus() == 0) {
                throw new BusinessException("商品不存在或已下架");
            }
            if (sku.getStock() == null || sku.getStock().compareTo(itemDTO.getQuantity()) < 0) {
                throw new BusinessException("商品库存不足：" + sku.getSkuName());
            }

            OrderItemVO itemVO = new OrderItemVO();
            itemVO.setSkuId(sku.getId());
            itemVO.setSpuId(sku.getSpuId());
            itemVO.setSkuName(sku.getSkuName());
            itemVO.setSkuPic(sku.getImage());
            itemVO.setSkuSpec(sku.getSpecValues());
            itemVO.setPrice(sku.getPrice());
            itemVO.setQuantity(itemDTO.getQuantity());
            BigDecimal itemTotal = sku.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity()));
            itemVO.setTotalAmount(itemTotal);
            orderItemVOList.add(itemVO);
            totalAmount = totalAmount.add(itemTotal);
        }

        vo.setSkuList(orderItemVOList);

        UmsUserAddress address;
        if (dto.getAddressId() != null) {
            address = userAddressMapper.selectById(dto.getAddressId());
            if (address == null || !address.getUserId().equals(userId)) {
                throw new BusinessException("地址不存在");
            }
        } else {
            LambdaQueryWrapper<UmsUserAddress> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(UmsUserAddress::getUserId, userId)
                    .eq(UmsUserAddress::getIsDefault, 1);
            address = userAddressMapper.selectOne(wrapper);
            if (address == null) {
                LambdaQueryWrapper<UmsUserAddress> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(UmsUserAddress::getUserId, userId)
                        .orderByDesc(UmsUserAddress::getCreateTime)
                        .last("LIMIT 1");
                address = userAddressMapper.selectOne(queryWrapper);
            }
        }

        if (address != null) {
            AddressVO addressVO = new AddressVO();
            BeanUtils.copyProperties(address, addressVO);
            vo.setAddress(addressVO);
        }

        BigDecimal freightAmount = totalAmount.compareTo(new BigDecimal("99")) >= 0 ? BigDecimal.ZERO : new BigDecimal("10");
        BigDecimal discountAmount = BigDecimal.ZERO;
        BigDecimal payAmount = totalAmount.add(freightAmount).subtract(discountAmount);

        vo.setTotalAmount(totalAmount);
        vo.setFreightAmount(freightAmount);
        vo.setDiscountAmount(discountAmount);
        vo.setPayAmount(payAmount);
        vo.setCouponId(dto.getCouponId());

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderCreateResultVO createOrder(OrderCreateDTO dto) {
        Long userId = UserContext.getUserId();

        String token = dto.getToken();
        if (token == null || token.isEmpty()) {
            throw new BusinessException("非法请求");
        }
        String tokenKey = orderTokenPrefix + userId + ":" + token;
        Boolean deleted = redisUtil.del(tokenKey);
        if (!deleted) {
            throw new BusinessException("请勿重复提交");
        }

        List<OrderItemDTO> skuList = dto.getSkuList();
        if (skuList == null || skuList.isEmpty()) {
            throw new BusinessException("商品列表不能为空");
        }

        skuList.sort((a, b) -> a.getSkuId().compareTo(b.getSkuId()));

        List<RLock> locks = new ArrayList<>();
        try {
            for (OrderItemDTO itemDTO : skuList) {
                String lockKey = lockPrefix + "sku:" + itemDTO.getSkuId();
                RLock lock = redissonClient.getLock(lockKey);
                lock.lock(10, TimeUnit.SECONDS);
                locks.add(lock);
            }

            for (OrderItemDTO itemDTO : skuList) {
                PmsProductSku sku = productSkuMapper.selectById(itemDTO.getSkuId());
                if (sku == null || sku.getStatus() == 0) {
                    throw new BusinessException("商品不存在或已下架");
                }
                if (sku.getStock() == null || sku.getStock().compareTo(itemDTO.getQuantity()) < 0) {
                    throw new BusinessException("商品库存不足：" + sku.getSkuName());
                }
            }

            UmsUserAddress address = userAddressMapper.selectById(dto.getAddressId());
            if (address == null || !address.getUserId().equals(userId)) {
                throw new BusinessException("地址不存在");
            }

            List<OmsOrderItem> orderItemList = new ArrayList<>();
            BigDecimal totalAmount = BigDecimal.ZERO;
            String orderNo = String.valueOf(SnowFlakeUtil.generateId());

            for (OrderItemDTO itemDTO : skuList) {
                PmsProductSku sku = productSkuMapper.selectById(itemDTO.getSkuId());

                OmsOrderItem orderItem = new OmsOrderItem();
                orderItem.setOrderNo(orderNo);
                orderItem.setSpuId(sku.getSpuId());
                orderItem.setSkuId(sku.getId());
                orderItem.setProductName(sku.getSkuName());
                orderItem.setProductImage(sku.getImage());
                orderItem.setSpecValues(sku.getSpecValues());
                orderItem.setPrice(sku.getPrice());
                orderItem.setQuantity(itemDTO.getQuantity());
                BigDecimal itemTotal = sku.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity()));
                orderItem.setTotalAmount(itemTotal);
                orderItemList.add(orderItem);
                totalAmount = totalAmount.add(itemTotal);

                productSkuMapper.decreaseStock(itemDTO.getSkuId(), itemDTO.getQuantity());
            }

            BigDecimal freightAmount = totalAmount.compareTo(new BigDecimal("99")) >= 0 ? BigDecimal.ZERO : new BigDecimal("10");
            BigDecimal discountAmount = BigDecimal.ZERO;
            BigDecimal payAmount = totalAmount.add(freightAmount).subtract(discountAmount);

            OmsOrder order = new OmsOrder();
            order.setOrderNo(orderNo);
            order.setUserId(userId);
            order.setStatus(OrderStatusEnum.WAIT_PAY.getCode());
            order.setTotalAmount(totalAmount);
            order.setFreightAmount(freightAmount);
            order.setDiscountAmount(discountAmount);
            order.setPayAmount(payAmount);
            order.setPayType(0);
            order.setReceiverName(address.getReceiverName());
            order.setReceiverPhone(address.getReceiverPhone());
            order.setReceiverAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
            order.setRemark(dto.getRemark());
            order.setCouponId(dto.getCouponId());
            save(order);

            for (OmsOrderItem item : orderItemList) {
                item.setOrderId(order.getId());
                orderItemMapper.insert(item);
            }

            String timeoutKey = ORDER_TIMEOUT_PREFIX + order.getId();
            redisUtil.set(timeoutKey, order.getId(), payTimeout, TimeUnit.SECONDS);

            sendOrderCreateNotify(order.getId());

            return new OrderCreateResultVO(order.getId(), orderNo, payAmount);
        } finally {
            for (RLock lock : locks) {
                if (lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            }
        }
    }

    @Override
    public OrderDetailVO getOrderDetail(Long orderId) {
        Long userId = UserContext.getUserId();
        OmsOrder order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }

        OrderDetailVO orderDetail = baseMapper.selectOrderDetailById(orderId);
        if (orderDetail == null) {
            throw new BusinessException("订单不存在");
        }
        return orderDetail;
    }

    @Override
    public PageResult<OrderListVO> listUserOrders(OrderQueryDTO dto) {
        Long userId = UserContext.getUserId();
        Page<OrderListVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        IPage<OrderListVO> result = baseMapper.selectUserOrderPage(page, userId, dto.getStatus());
        return PageResult.of(result.getRecords(), result.getTotal(), dto.getPageNum(), dto.getPageSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId, String reason) {
        Long userId = UserContext.getUserId();
        OmsOrder order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        if (!OrderStatusEnum.WAIT_PAY.getCode().equals(order.getStatus())) {
            throw new BusinessException("当前订单状态不支持取消");
        }

        cancelOrderInternal(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmReceive(Long orderId) {
        Long userId = UserContext.getUserId();
        OmsOrder order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        if (!OrderStatusEnum.WAIT_RECEIVE.getCode().equals(order.getStatus())) {
            throw new BusinessException("当前订单状态不支持确认收货");
        }

        LambdaUpdateWrapper<OmsOrder> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(OmsOrder::getId, orderId)
                .set(OmsOrder::getStatus, OrderStatusEnum.COMPLETED.getCode())
                .set(OmsOrder::getReceiveTime, LocalDateTime.now());
        update(updateWrapper);

        Integer points = order.getTotalAmount().intValue() / 10;
        if (points < 1) {
            points = 1;
        }
        messageProducer.sendPointsMessage(userId, points);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void paySuccess(String orderNo) {
        OmsOrder order = getOne(new LambdaQueryWrapper<OmsOrder>().eq(OmsOrder::getOrderNo, orderNo));
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!OrderStatusEnum.WAIT_PAY.getCode().equals(order.getStatus())) {
            return;
        }

        LambdaUpdateWrapper<OmsOrder> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(OmsOrder::getId, order.getId())
                .set(OmsOrder::getStatus, OrderStatusEnum.WAIT_DELIVERY.getCode())
                .set(OmsOrder::getPayTime, LocalDateTime.now())
                .set(OmsOrder::getPayType, 1);
        update(updateWrapper);

        String timeoutKey = ORDER_TIMEOUT_PREFIX + order.getId();
        redisUtil.del(timeoutKey);

        messageProducer.sendOrderNotifyMessage(order.getId());
        messageProducer.sendLogisticsMessage(order.getId());
    }

    @Override
    public String generateOrderToken() {
        Long userId = UserContext.getUserId();
        String token = UUID.randomUUID().toString().replace("-", "");
        String key = orderTokenPrefix + userId + ":" + token;
        redisUtil.set(key, token, 15, TimeUnit.MINUTES);
        return token;
    }

    @Override
    public PageResult<OrderDetailVO> listPage(OrderQueryDTO dto) {
        Page<OrderDetailVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        IPage<OrderDetailVO> result = baseMapper.selectAdminOrderPage(page, dto);
        for (OrderDetailVO orderDetail : result.getRecords()) {
            parseAddress(orderDetail);
        }
        return PageResult.of(result.getRecords(), result.getTotal(), dto.getPageNum(), dto.getPageSize());
    }

    @Override
    public OrderDetailVO getDetail(Long id) {
        OrderDetailVO orderDetail = baseMapper.selectOrderDetailById(id);
        if (orderDetail == null) {
            throw new BusinessException("订单不存在");
        }
        parseAddress(orderDetail);
        return orderDetail;
    }

    private void parseAddress(OrderDetailVO orderDetail) {
        String fullAddress = orderDetail.getReceiverAddress();
        if (fullAddress == null || fullAddress.isEmpty()) {
            return;
        }
        String province = "";
        String city = "";
        String region = "";
        String detail = fullAddress;

        String[] provinceList = {"北京市", "天津市", "上海市", "重庆市", "河北省", "山西省", "辽宁省", "吉林省", "黑龙江省",
                "江苏省", "浙江省", "安徽省", "福建省", "江西省", "山东省", "河南省", "湖北省", "湖南省", "广东省",
                "海南省", "四川省", "贵州省", "云南省", "陕西省", "甘肃省", "青海省", "台湾省", "内蒙古自治区",
                "广西壮族自治区", "西藏自治区", "宁夏回族自治区", "新疆维吾尔自治区", "香港特别行政区", "澳门特别行政区"};

        for (String p : provinceList) {
            if (fullAddress.startsWith(p)) {
                province = p;
                detail = fullAddress.substring(p.length());
                break;
            }
        }

        if (!province.isEmpty()) {
            String[] citySuffix = {"市", "地区", "自治州", "盟"};
            for (String suffix : citySuffix) {
                int idx = detail.indexOf(suffix);
                if (idx > 0) {
                    city = detail.substring(0, idx + suffix.length());
                    detail = detail.substring(idx + suffix.length());
                    break;
                }
            }

            if (!city.isEmpty()) {
                String[] regionSuffix = {"区", "县", "县级市", "旗", "自治县", "自治旗"};
                for (String suffix : regionSuffix) {
                    int idx = detail.indexOf(suffix);
                    if (idx > 0 && idx < 6) {
                        region = detail.substring(0, idx + suffix.length());
                        detail = detail.substring(idx + suffix.length());
                        break;
                    }
                }
            }
        }

        orderDetail.setReceiverProvince(province);
        orderDetail.setReceiverCity(city);
        orderDetail.setReceiverRegion(region);
        orderDetail.setReceiverDetailAddress(detail);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delivery(OrderDeliveryDTO dto) {
        OmsOrder order = getById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!OrderStatusEnum.WAIT_DELIVERY.getCode().equals(order.getStatus())) {
            throw new BusinessException("当前订单状态不支持发货");
        }

        LambdaUpdateWrapper<OmsOrder> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(OmsOrder::getId, dto.getOrderId())
                .set(OmsOrder::getStatus, OrderStatusEnum.WAIT_RECEIVE.getCode())
                .set(OmsOrder::getDeliveryCompany, dto.getDeliveryCompany())
                .set(OmsOrder::getDeliveryNo, dto.getDeliveryNo())
                .set(OmsOrder::getDeliveryTime, LocalDateTime.now());
        update(updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeOrder(Long id) {
        OmsOrder order = getById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!OrderStatusEnum.WAIT_PAY.getCode().equals(order.getStatus())) {
            throw new BusinessException("当前订单状态不支持关闭");
        }

        cancelOrderInternal(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelivery(List<OrderDeliveryDTO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        for (OrderDeliveryDTO dto : list) {
            delivery(dto);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void timeoutCancelOrder(Long orderId) {
        OmsOrder order = getById(orderId);
        if (order == null) {
            return;
        }
        if (!OrderStatusEnum.WAIT_PAY.getCode().equals(order.getStatus())) {
            return;
        }

        cancelOrderInternal(order);
    }

    private void cancelOrderInternal(OmsOrder order) {
        LambdaUpdateWrapper<OmsOrder> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(OmsOrder::getId, order.getId())
                .eq(OmsOrder::getStatus, order.getStatus())
                .set(OmsOrder::getStatus, OrderStatusEnum.CANCELLED.getCode());
        boolean updated = update(updateWrapper);
        if (!updated) {
            throw new BusinessException("订单状态已变更，请刷新后重试");
        }

        List<OmsOrderItem> orderItems = orderItemMapper.selectList(
                new LambdaQueryWrapper<OmsOrderItem>().eq(OmsOrderItem::getOrderId, order.getId())
        );

        for (OmsOrderItem item : orderItems) {
            productSkuMapper.updateStock(item.getSkuId(), item.getSkuQuantity());
        }

        String timeoutKey = ORDER_TIMEOUT_PREFIX + order.getId();
        redisUtil.del(timeoutKey);
    }

    public void sendOrderCreateNotify(Long orderId) {
        messageProducer.sendOrderNotifyMessage(orderId);
    }

    @Override
    public OrderStatsVO getOrderStats() {
        OrderStatsVO stats = new OrderStatsVO();
        
        LambdaQueryWrapper<OmsOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsOrder::getDeleted, 0);
        List<OmsOrder> allOrders = list(wrapper);
        
        stats.setTotal(allOrders.size());
        stats.setPendingPayment(0);
        stats.setPendingDelivery(0);
        stats.setShipped(0);
        stats.setCompleted(0);
        stats.setCancelled(0);
        
        for (OmsOrder order : allOrders) {
            switch (order.getStatus()) {
                case 0: stats.setPendingPayment(stats.getPendingPayment() + 1); break;
                case 1: stats.setPendingDelivery(stats.getPendingDelivery() + 1); break;
                case 2: stats.setShipped(stats.getShipped() + 1); break;
                case 3: stats.setCompleted(stats.getCompleted() + 1); break;
                case 4: stats.setCancelled(stats.getCancelled() + 1); break;
            }
        }
        
        return stats;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminConfirmReceive(Long id) {
        OmsOrder order = getById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!OrderStatusEnum.WAIT_RECEIVE.getCode().equals(order.getStatus())) {
            throw new BusinessException("当前订单状态不支持确认收货");
        }

        LambdaUpdateWrapper<OmsOrder> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(OmsOrder::getId, id)
                .set(OmsOrder::getStatus, OrderStatusEnum.COMPLETED.getCode())
                .set(OmsOrder::getReceiveTime, LocalDateTime.now());
        update(updateWrapper);
    }

    @Override
    public OrderStatsVO getUserOrderStats() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("请先登录");
        }

        OrderStatsVO stats = new OrderStatsVO();
        
        LambdaQueryWrapper<OmsOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsOrder::getUserId, userId)
                .eq(OmsOrder::getDeleted, 0);
        List<OmsOrder> allOrders = list(wrapper);
        
        stats.setTotal(allOrders.size());
        stats.setPendingPayment(0);
        stats.setPendingDelivery(0);
        stats.setShipped(0);
        stats.setCompleted(0);
        stats.setCancelled(0);
        
        for (OmsOrder order : allOrders) {
            switch (order.getStatus()) {
                case 0: stats.setPendingPayment(stats.getPendingPayment() + 1); break;
                case 1: stats.setPendingDelivery(stats.getPendingDelivery() + 1); break;
                case 2: stats.setShipped(stats.getShipped() + 1); break;
                case 3: stats.setCompleted(stats.getCompleted() + 1); break;
                case 4: stats.setCancelled(stats.getCancelled() + 1); break;
            }
        }
        
        return stats;
    }

    @Override
    public byte[] exportOrders(OrderQueryDTO dto) {
        Page<OrderDetailVO> page = new Page<>(1, Integer.MAX_VALUE);
        IPage<OrderDetailVO> result = baseMapper.selectAdminOrderPage(page, dto);
        
        List<OrderDetailVO> orderList = result.getRecords();
        for (OrderDetailVO orderDetail : orderList) {
            parseAddress(orderDetail);
        }

        ExcelWriter writer = ExcelUtil.getWriter(true);

        writer.writeRow(Arrays.asList("订单ID", "订单编号", "订单状态", "商品信息", "订单金额", "支付方式", 
                "收货人", "联系电话", "收货地址", "下单时间", "支付时间", "发货时间", "物流公司", "物流单号"));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        for (OrderDetailVO order : orderList) {
            StringBuilder productInfo = new StringBuilder();
            if (order.getOrderItems() != null) {
                for (int i = 0; i < order.getOrderItems().size(); i++) {
                    OrderItemVO item = order.getOrderItems().get(i);
                    if (i > 0) productInfo.append("; ");
                    productInfo.append(item.getSkuName());
                    if (item.getSkuSpec() != null && !item.getSkuSpec().isEmpty()) {
                        productInfo.append("(").append(item.getSkuSpec()).append(")");
                    }
                    productInfo.append(" ×").append(item.getQuantity());
                }
            }

            String statusText = getStatusText(order.getStatus());
            String payTypeText = getPayTypeText(order.getPayType());
            String address = (order.getReceiverProvince() != null ? order.getReceiverProvince() : "") +
                    (order.getReceiverCity() != null ? order.getReceiverCity() : "") +
                    (order.getReceiverRegion() != null ? order.getReceiverRegion() : "") +
                    (order.getReceiverDetailAddress() != null ? order.getReceiverDetailAddress() : "");

            writer.writeRow(Arrays.asList(
                    order.getId(),
                    order.getOrderNo(),
                    statusText,
                    productInfo.toString(),
                    order.getTotalAmount() != null ? order.getTotalAmount().doubleValue() : 0,
                    payTypeText,
                    order.getReceiverName() != null ? order.getReceiverName() : "",
                    order.getReceiverPhone() != null ? order.getReceiverPhone() : "",
                    address,
                    order.getCreateTime() != null ? order.getCreateTime().format(formatter) : "",
                    order.getPayTime() != null ? order.getPayTime().format(formatter) : "",
                    order.getDeliveryTime() != null ? order.getDeliveryTime().format(formatter) : "",
                    order.getDeliveryCompany() != null ? order.getDeliveryCompany() : "",
                    order.getDeliveryNo() != null ? order.getDeliveryNo() : ""
            ));
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        writer.flush(outputStream);
        writer.close();
        return outputStream.toByteArray();
    }

    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待付款";
            case 1: return "待发货";
            case 2: return "已发货";
            case 3: return "已完成";
            case 4: return "已取消";
            default: return "未知";
        }
    }

    private String getPayTypeText(Integer payType) {
        if (payType == null || payType == 0) return "未支付";
        switch (payType) {
            case 1: return "微信支付";
            case 2: return "支付宝";
            case 3: return "余额支付";
            default: return "未支付";
        }
    }
}
