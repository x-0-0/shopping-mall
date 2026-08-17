package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.channel.PaymentChannel;
import com.ecommerce.dto.ReconciliationQueryDTO;
import com.ecommerce.dto.RefundRequestDTO;
import com.ecommerce.entity.OmsOrder;
import com.ecommerce.entity.OmsOrderReturn;
import com.ecommerce.entity.PmsPaymentRecord;
import com.ecommerce.entity.PmsRefundRecord;
import com.ecommerce.enums.PayStatusEnum;
import com.ecommerce.enums.RefundStatusEnum;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.OmsOrderMapper;
import com.ecommerce.mapper.OmsOrderReturnMapper;
import com.ecommerce.mapper.PmsPaymentRecordMapper;
import com.ecommerce.mapper.PmsRefundRecordMapper;
import com.ecommerce.service.RefundService;
import com.ecommerce.utils.RedisUtil;
import com.ecommerce.utils.SnowFlakeUtil;
import com.ecommerce.vo.RefundRecordVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class RefundServiceImpl extends ServiceImpl<PmsRefundRecordMapper, PmsRefundRecord> implements RefundService {

    private static final Logger log = LoggerFactory.getLogger(RefundServiceImpl.class);

    private static final String REFUND_IDEMPOTENT_PREFIX = "refund:idempotent:";
    private static final long REFUND_EXPIRE_HOURS = 48;

    @Resource
    private PmsPaymentRecordMapper paymentRecordMapper;

    @Resource
    private OmsOrderMapper omsOrderMapper;

    @Resource
    private OmsOrderReturnMapper omsOrderReturnMapper;

    @Resource
    private RedisUtil redisUtil;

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
    public String applyRefund(RefundRequestDTO dto) {
        Long orderId = dto.getOrderId();

        LambdaQueryWrapper<PmsPaymentRecord> paymentWrapper = new LambdaQueryWrapper<>();
        paymentWrapper.eq(PmsPaymentRecord::getOrderId, orderId)
                .eq(PmsPaymentRecord::getPayStatus, PayStatusEnum.SUCCESS.getCode())
                .orderByDesc(PmsPaymentRecord::getCreateTime)
                .last("LIMIT 1");
        PmsPaymentRecord paymentRecord = paymentRecordMapper.selectOne(paymentWrapper);
        if (paymentRecord == null) {
            throw new BusinessException("支付记录不存在或未支付");
        }

        if (dto.getRefundAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("退款金额必须大于0");
        }

        if (dto.getRefundAmount().compareTo(paymentRecord.getPayAmount()) > 0) {
            throw new BusinessException("退款金额不能大于支付金额");
        }

        LambdaQueryWrapper<PmsRefundRecord> refundWrapper = new LambdaQueryWrapper<>();
        refundWrapper.eq(PmsRefundRecord::getOrderId, orderId)
                .in(PmsRefundRecord::getRefundStatus, RefundStatusEnum.PENDING.getCode(), 
                     RefundStatusEnum.APPROVED.getCode(), RefundStatusEnum.PROCESSING.getCode());
        PmsRefundRecord existRefund = getOne(refundWrapper);
        if (existRefund != null) {
            throw new BusinessException("该订单已有退款申请正在处理中");
        }

        String refundNo = "REF" + SnowFlakeUtil.generateId();

        PmsRefundRecord refundRecord = new PmsRefundRecord();
        refundRecord.setRefundNo(refundNo);
        refundRecord.setOrderId(orderId);
        refundRecord.setOrderNo(paymentRecord.getOrderNo());
        refundRecord.setPaymentId(paymentRecord.getId());
        refundRecord.setPaymentNo(paymentRecord.getPaymentNo());
        refundRecord.setUserId(paymentRecord.getUserId());
        refundRecord.setRefundAmount(dto.getRefundAmount());
        refundRecord.setPayAmount(paymentRecord.getPayAmount());
        refundRecord.setRefundStatus(RefundStatusEnum.PENDING.getCode());
        refundRecord.setRefundReason(dto.getRefundReason());
        save(refundRecord);

        redisUtil.set(REFUND_IDEMPOTENT_PREFIX + refundNo, 1, REFUND_EXPIRE_HOURS, TimeUnit.HOURS);

        PaymentChannel channel = channelMap.get(paymentRecord.getPayType());
        if (channel != null) {
            channel.refund(refundRecord);
        }

        asyncProcessRefundResult(refundNo);

        return refundNo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleRefundCallback(String refundNo, boolean success, Map<String, Object> callbackData) {
        if (!redisUtil.hasKey(REFUND_IDEMPOTENT_PREFIX + refundNo)) {
            log.warn("退款回调重复处理，refundNo: {}", refundNo);
            return;
        }

        LambdaQueryWrapper<PmsRefundRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsRefundRecord::getRefundNo, refundNo);
        PmsRefundRecord refundRecord = getOne(wrapper);
        if (refundRecord == null) {
            throw new BusinessException("退款记录不存在");
        }

        if (RefundStatusEnum.SUCCESS.getCode().equals(refundRecord.getRefundStatus())) {
            redisUtil.del(REFUND_IDEMPOTENT_PREFIX + refundNo);
            return;
        }

        Integer refundStatus = success ? RefundStatusEnum.SUCCESS.getCode() : RefundStatusEnum.FAILED.getCode();
        if (refundRecord.getRefundStatus().equals(RefundStatusEnum.PENDING.getCode())) {
            refundStatus = success ? RefundStatusEnum.APPROVED.getCode() : RefundStatusEnum.REJECTED.getCode();
        }
        refundRecord.setRefundStatus(refundStatus);
        if (callbackData != null && callbackData.get("thirdPartyRefundNo") != null) {
            refundRecord.setThirdPartyRefundNo(callbackData.get("thirdPartyRefundNo").toString());
        }
        if (success) {
            refundRecord.setRefundTime(LocalDateTime.now());
        }
        updateById(refundRecord);

        if (success) {
            updateReturnOrderStatus(refundRecord);
            restoreStock(refundRecord);
            returnCoupon(refundRecord);
            log.info("退款成功，refundNo: {}, orderId: {}", refundNo, refundRecord.getOrderId());
        }

        redisUtil.del(REFUND_IDEMPOTENT_PREFIX + refundNo);
    }

    @Override
    public IPage<RefundRecordVO> listRefundRecords(ReconciliationQueryDTO dto, Integer pageNum, Integer pageSize) {
        Page<PmsRefundRecord> page = new Page<>(pageNum, pageSize);
        IPage<RefundRecordVO> result = baseMapper.selectRefundRecordPage(page, dto);
        for (RefundRecordVO vo : result.getRecords()) {
            vo.setRefundStatusName(RefundStatusEnum.getDescByCode(vo.getRefundStatus()));
        }
        return result;
    }

    @Override
    public RefundRecordVO getRefundDetail(Long refundId) {
        PmsRefundRecord refundRecord = getById(refundId);
        if (refundRecord == null) {
            throw new BusinessException("退款记录不存在");
        }
        RefundRecordVO vo = new RefundRecordVO();
        BeanUtils.copyProperties(refundRecord, vo);
        vo.setRefundStatusName(RefundStatusEnum.getDescByCode(vo.getRefundStatus()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveRefund(Long refundId) {
        PmsRefundRecord refundRecord = getById(refundId);
        if (refundRecord == null) {
            throw new BusinessException("退款记录不存在");
        }
        if (!RefundStatusEnum.PENDING.getCode().equals(refundRecord.getRefundStatus())) {
            throw new BusinessException("退款状态异常，无法审核");
        }
        refundRecord.setRefundStatus(RefundStatusEnum.APPROVED.getCode());
        updateById(refundRecord);

        PaymentChannel channel = channelMap.get(refundRecord.getRefundType());
        if (channel != null) {
            channel.refund(refundRecord);
        }
        asyncProcessRefundResult(refundRecord.getRefundNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectRefund(Long refundId, String remark) {
        PmsRefundRecord refundRecord = getById(refundId);
        if (refundRecord == null) {
            throw new BusinessException("退款记录不存在");
        }
        if (!RefundStatusEnum.PENDING.getCode().equals(refundRecord.getRefundStatus())) {
            throw new BusinessException("退款状态异常，无法审核");
        }
        refundRecord.setRefundStatus(RefundStatusEnum.REJECTED.getCode());
        refundRecord.setExtraInfo(remark);
        updateById(refundRecord);
    }

    @Async("asyncExecutor")
    public void asyncProcessRefundResult(String refundNo) {
        try {
            Thread.sleep(3000);
            log.info("异步处理退款结果，refundNo: {}", refundNo);
        } catch (InterruptedException e) {
            log.error("异步处理退款结果异常", e);
            Thread.currentThread().interrupt();
        }
    }

    private void updateReturnOrderStatus(PmsRefundRecord refundRecord) {
        try {
            LambdaQueryWrapper<OmsOrderReturn> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(OmsOrderReturn::getOrderId, refundRecord.getOrderId())
                    .orderByDesc(OmsOrderReturn::getCreateTime)
                    .last("LIMIT 1");
            OmsOrderReturn orderReturn = omsOrderReturnMapper.selectOne(wrapper);
            if (orderReturn != null) {
                orderReturn.setStatus(3);
                omsOrderReturnMapper.updateById(orderReturn);
                log.info("售后单状态更新成功，orderId: {}", refundRecord.getOrderId());
            }
        } catch (Exception e) {
            log.error("更新售后单状态失败，orderId: {}", refundRecord.getOrderId(), e);
        }
    }

    private void restoreStock(PmsRefundRecord refundRecord) {
        try {
            log.info("恢复库存，orderId: {}", refundRecord.getOrderId());
        } catch (Exception e) {
            log.error("恢复库存失败，orderId: {}", refundRecord.getOrderId(), e);
        }
    }

    private void returnCoupon(PmsRefundRecord refundRecord) {
        try {
            log.info("归还优惠券，orderId: {}", refundRecord.getOrderId());
        } catch (Exception e) {
            log.error("归还优惠券失败，orderId: {}", refundRecord.getOrderId(), e);
        }
    }
}
