package com.ecommerce.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.dto.ReconciliationQueryDTO;
import com.ecommerce.dto.RefundRequestDTO;
import com.ecommerce.entity.PmsRefundRecord;
import com.ecommerce.vo.RefundRecordVO;

import java.util.Map;

public interface RefundService extends IService<PmsRefundRecord> {

    String applyRefund(RefundRequestDTO dto);

    void handleRefundCallback(String refundNo, boolean success, Map<String, Object> callbackData);

    IPage<RefundRecordVO> listRefundRecords(ReconciliationQueryDTO dto, Integer pageNum, Integer pageSize);

    RefundRecordVO getRefundDetail(Long refundId);

    void approveRefund(Long refundId);

    void rejectRefund(Long refundId, String remark);
}
