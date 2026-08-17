package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.channel.PaymentChannel;
import com.ecommerce.dto.PayCallbackDTO;
import com.ecommerce.dto.PayRequestDTO;
import com.ecommerce.dto.ReconciliationQueryDTO;
import com.ecommerce.entity.OmsOrder;
import com.ecommerce.entity.PmsPaymentRecord;
import com.ecommerce.enums.PayStatusEnum;
import com.ecommerce.enums.PayTypeEnum;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.OmsOrderMapper;
import com.ecommerce.mapper.PmsPaymentRecordMapper;
import com.ecommerce.mapper.PmsRefundRecordMapper;
import com.ecommerce.service.PaymentService;
import com.ecommerce.utils.RedisUtil;
import com.ecommerce.utils.SnowFlakeUtil;
import com.ecommerce.vo.PayOrderVO;
import com.ecommerce.vo.PaymentRecordVO;
import com.ecommerce.vo.ReconciliationVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class PaymentServiceImpl extends ServiceImpl<PmsPaymentRecordMapper, PmsPaymentRecord> implements PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);

    private static final String PAYMENT_IDEMPOTENT_PREFIX = "payment:idempotent:";
    private static final String PAYMENT_STATUS_PREFIX = "payment:status:";
    private static final String RECONCILIATION_PREFIX = "payment:reconciliation:";
    private static final String PAYMENT_CALLBACK_SET = "payment:callback:set";
    private static final long PAYMENT_EXPIRE_HOURS = 24;
    private static final long STATUS_EXPIRE_MINUTES = 30;
    private static final long RECONCILIATION_EXPIRE_HOURS = 48;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private OmsOrderMapper omsOrderMapper;

    @Resource
    private PmsRefundRecordMapper refundRecordMapper;

    @Resource
    private List<PaymentChannel> paymentChannels;

    private final Map<Integer, PaymentChannel> channelMap = new HashMap<>();

    @PostConstruct
    public void init() {
        for (PaymentChannel channel : paymentChannels) {
            channelMap.put(channel.getPayType(), channel);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PayOrderVO createPayOrder(PayRequestDTO dto) {
        Long orderId = dto.getOrderId();
        Integer payType = dto.getPayType();

        if (!PayTypeEnum.WECHAT.getCode().equals(payType)
                && !PayTypeEnum.ALIPAY.getCode().equals(payType)) {
            throw new BusinessException("不支持的支付方式");
        }

        OmsOrder order = omsOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        if (order.getStatus() != 0) {
            throw new BusinessException("订单状态异常，无法支付");
        }

        LambdaQueryWrapper<PmsPaymentRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsPaymentRecord::getOrderId, orderId)
                .eq(PmsPaymentRecord::getPayStatus, PayStatusEnum.PENDING.getCode());
        PmsPaymentRecord existRecord = getOne(wrapper);
        if (existRecord != null) {
            return buildPayOrderVO(existRecord);
        }

        String paymentNo = "PAY" + SnowFlakeUtil.generateId();

        PmsPaymentRecord paymentRecord = new PmsPaymentRecord();
        paymentRecord.setPaymentNo(paymentNo);
        paymentRecord.setOrderId(orderId);
        paymentRecord.setOrderNo(order.getOrderNo());
        paymentRecord.setUserId(order.getUserId());
        paymentRecord.setPayAmount(order.getPayAmount());
        paymentRecord.setPayType(payType);
        paymentRecord.setPayStatus(PayStatusEnum.PENDING.getCode());
        paymentRecord.setSubject("订单支付-" + order.getOrderNo());
        save(paymentRecord);

        redisUtil.sAdd(PAYMENT_CALLBACK_SET, paymentNo);
        redisUtil.expire(PAYMENT_CALLBACK_SET, PAYMENT_EXPIRE_HOURS, TimeUnit.HOURS);
        redisUtil.set(PAYMENT_STATUS_PREFIX + orderId, PayStatusEnum.PENDING.getCode(),
                STATUS_EXPIRE_MINUTES, TimeUnit.MINUTES);

        return buildPayOrderVO(paymentRecord);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String handlePayCallback(PayCallbackDTO dto, Integer payType) {
        String paymentNo = dto.getPaymentNo();

        PaymentChannel channel = channelMap.get(payType);
        if (channel == null) {
            throw new BusinessException("不支持的支付渠道");
        }

        if (!channel.verifyCallback(dto)) {
            throw new BusinessException("签名验证失败");
        }

        if (!redisUtil.sIsMember(PAYMENT_CALLBACK_SET, paymentNo)) {
            log.warn("支付回调重复处理，paymentNo: {}", paymentNo);
            return "success";
        }

        LambdaQueryWrapper<PmsPaymentRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsPaymentRecord::getPaymentNo, paymentNo);
        PmsPaymentRecord paymentRecord = getOne(wrapper);
        if (paymentRecord == null) {
            throw new BusinessException("支付记录不存在");
        }

        if (PayStatusEnum.SUCCESS.getCode().equals(paymentRecord.getPayStatus())) {
            redisUtil.sRem(PAYMENT_CALLBACK_SET, paymentNo);
            return "success";
        }

        if (paymentRecord.getPayAmount().compareTo(dto.getPayAmount()) != 0) {
            log.error("支付金额不一致，paymentNo: {}, 订单金额: {}, 回调金额: {}",
                    paymentNo, paymentRecord.getPayAmount(), dto.getPayAmount());
            throw new BusinessException("支付金额不一致");
        }

        Integer payStatus = dto.getPayStatus();
        paymentRecord.setPayStatus(payStatus);
        paymentRecord.setThirdPartyTradeNo(dto.getThirdPartyTradeNo());
        if (PayStatusEnum.SUCCESS.getCode().equals(payStatus)) {
            paymentRecord.setPayTime(LocalDateTime.now());
        }
        updateById(paymentRecord);

        redisUtil.set(PAYMENT_STATUS_PREFIX + paymentRecord.getOrderId(), payStatus,
                STATUS_EXPIRE_MINUTES, TimeUnit.MINUTES);

        if (PayStatusEnum.SUCCESS.getCode().equals(payStatus)) {
            updateOrderStatus(paymentRecord);
            sendPaySuccessNotify(paymentRecord);
            preAggregateFinanceData(paymentRecord);
        }

        redisUtil.sRem(PAYMENT_CALLBACK_SET, paymentNo);

        return "success";
    }

    @Override
    public Integer queryPayStatus(Long orderId) {
        Object statusObj = redisUtil.get(PAYMENT_STATUS_PREFIX + orderId);
        if (statusObj != null) {
            return (Integer) statusObj;
        }

        LambdaQueryWrapper<PmsPaymentRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsPaymentRecord::getOrderId, orderId)
                .orderByDesc(PmsPaymentRecord::getCreateTime)
                .last("LIMIT 1");
        PmsPaymentRecord paymentRecord = getOne(wrapper);
        if (paymentRecord == null) {
            return null;
        }

        redisUtil.set(PAYMENT_STATUS_PREFIX + orderId, paymentRecord.getPayStatus(),
                STATUS_EXPIRE_MINUTES, TimeUnit.MINUTES);

        return paymentRecord.getPayStatus();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closePay(Long orderId) {
        LambdaQueryWrapper<PmsPaymentRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsPaymentRecord::getOrderId, orderId)
                .eq(PmsPaymentRecord::getPayStatus, PayStatusEnum.PENDING.getCode());
        PmsPaymentRecord paymentRecord = getOne(wrapper);
        if (paymentRecord != null) {
            paymentRecord.setPayStatus(PayStatusEnum.CLOSED.getCode());
            updateById(paymentRecord);
            redisUtil.set(PAYMENT_STATUS_PREFIX + orderId, PayStatusEnum.CLOSED.getCode(),
                    STATUS_EXPIRE_MINUTES, TimeUnit.MINUTES);
        }
    }

    @Override
    public IPage<PaymentRecordVO> listPaymentRecords(ReconciliationQueryDTO dto, Integer pageNum, Integer pageSize) {
        Page<PmsPaymentRecord> page = new Page<>(pageNum, pageSize);
        IPage<PaymentRecordVO> result = baseMapper.selectPaymentRecordPage(page, dto);
        for (PaymentRecordVO vo : result.getRecords()) {
            vo.setPayTypeName(PayTypeEnum.getDescByCode(vo.getPayType()));
            vo.setPayStatusName(PayStatusEnum.getDescByCode(vo.getPayStatus()));
        }
        return result;
    }

    @Override
    public List<ReconciliationVO> dailyReconciliation(LocalDate date) {
        String cacheKey = RECONCILIATION_PREFIX + date;
        Object cachedData = redisUtil.get(cacheKey);
        if (cachedData != null) {
            return (List<ReconciliationVO>) cachedData;
        }

        List<ReconciliationVO> reconciliationList = baseMapper.selectDailyReconciliation(date);

        for (ReconciliationVO vo : reconciliationList) {
            Long refundCount = refundRecordMapper.selectSuccessCountByDate(vo.getDate());
            BigDecimal refundAmount = refundRecordMapper.selectSuccessAmountByDate(vo.getDate());
            vo.setRefundCount(refundCount != null ? refundCount.intValue() : 0);
            vo.setRefundAmount(refundAmount != null ? refundAmount : BigDecimal.ZERO);
            vo.setNetAmount(vo.getPaymentAmount().subtract(vo.getRefundAmount()));
        }

        redisUtil.set(cacheKey, reconciliationList, RECONCILIATION_EXPIRE_HOURS, TimeUnit.HOURS);

        return reconciliationList;
    }

    @Override
    public void confirmReconciliation(LocalDate date) {
        String cacheKey = RECONCILIATION_PREFIX + date + ":confirmed";
        redisUtil.set(cacheKey, 1, RECONCILIATION_EXPIRE_HOURS, TimeUnit.HOURS);
        log.info("人工对账确认，date: {}", date);
    }

    @Override
    public byte[] exportPaymentRecords(ReconciliationQueryDTO dto) {
        Page<PmsPaymentRecord> page = new Page<>(1, Integer.MAX_VALUE);
        IPage<PaymentRecordVO> result = baseMapper.selectPaymentRecordPage(page, dto);
        
        List<PaymentRecordVO> recordList = result.getRecords();
        for (PaymentRecordVO record : recordList) {
            record.setPayTypeName(PayTypeEnum.getDescByCode(record.getPayType()));
            record.setPayStatusName(PayStatusEnum.getDescByCode(record.getPayStatus()));
        }

        ExcelWriter writer = ExcelUtil.getWriter(true);

        writer.writeRow(Arrays.asList("支付ID", "支付编号", "订单编号", "用户ID", "支付金额", "支付方式", 
                "支付状态", "第三方交易号", "支付时间", "创建时间", "商品名称"));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        for (PaymentRecordVO record : recordList) {
            writer.writeRow(Arrays.asList(
                    record.getId(),
                    record.getPaymentNo() != null ? record.getPaymentNo() : "",
                    record.getOrderNo() != null ? record.getOrderNo() : "",
                    record.getUserId() != null ? record.getUserId() : "",
                    record.getPayAmount() != null ? record.getPayAmount().doubleValue() : 0,
                    record.getPayTypeName() != null ? record.getPayTypeName() : "",
                    record.getPayStatusName() != null ? record.getPayStatusName() : "",
                    record.getThirdPartyTradeNo() != null ? record.getThirdPartyTradeNo() : "",
                    record.getPayTime() != null ? record.getPayTime().format(formatter) : "",
                    record.getCreateTime() != null ? record.getCreateTime().format(formatter) : "",
                    record.getSubject() != null ? record.getSubject() : ""
            ));
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        writer.flush(outputStream);
        writer.close();
        return outputStream.toByteArray();
    }

    private PayOrderVO buildPayOrderVO(PmsPaymentRecord record) {
        PayOrderVO vo = new PayOrderVO();
        BeanUtils.copyProperties(record, vo);
        vo.setExpireTime(LocalDateTime.now().plusHours(PAYMENT_EXPIRE_HOURS));

        PaymentChannel channel = channelMap.get(record.getPayType());
        if (channel != null) {
            Map<String, Object> payParams = channel.createPayOrder(record);
            vo.setPayParams(payParams);
            if (payParams != null) {
                vo.setPayUrl((String) payParams.get("payUrl"));
                vo.setQrCodeUrl((String) payParams.get("qrCodeUrl"));
            }
        }

        return vo;
    }

    private void updateOrderStatus(PmsPaymentRecord paymentRecord) {
        try {
            OmsOrder order = omsOrderMapper.selectById(paymentRecord.getOrderId());
            if (order != null && order.getStatus() == 0) {
                order.setStatus(1);
                order.setPayType(paymentRecord.getPayType());
                order.setPayTime(paymentRecord.getPayTime());
                omsOrderMapper.updateById(order);
                log.info("订单状态更新成功，orderId: {}", paymentRecord.getOrderId());
            }
        } catch (Exception e) {
            log.error("更新订单状态失败，orderId: {}", paymentRecord.getOrderId(), e);
        }
    }

    @Async
    public void sendPaySuccessNotify(PmsPaymentRecord paymentRecord) {
        try {
            log.info("发送支付成功通知，orderId: {}, paymentNo: {}",
                    paymentRecord.getOrderId(), paymentRecord.getPaymentNo());
            Thread.sleep(100);
        } catch (Exception e) {
            log.error("发送支付成功通知失败", e);
        }
    }

    @Async
    public void preAggregateFinanceData(PmsPaymentRecord paymentRecord) {
        try {
            LocalDate date = LocalDate.now();
            String countKey = RECONCILIATION_PREFIX + date + ":count:" + paymentRecord.getPayType();
            String amountKey = RECONCILIATION_PREFIX + date + ":amount:" + paymentRecord.getPayType();

            redisUtil.incr(countKey, 1);
            redisUtil.hincr(RECONCILIATION_PREFIX + date + ":amount",
                    String.valueOf(paymentRecord.getPayType()),
                    paymentRecord.getPayAmount().doubleValue());

            log.info("财务数据预聚合成功，paymentNo: {}", paymentRecord.getPaymentNo());
        } catch (Exception e) {
            log.error("财务数据预聚合失败", e);
        }
    }
}
