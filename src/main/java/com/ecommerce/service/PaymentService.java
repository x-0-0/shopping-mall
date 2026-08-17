package com.ecommerce.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.dto.PayCallbackDTO;
import com.ecommerce.dto.PayRequestDTO;
import com.ecommerce.dto.ReconciliationQueryDTO;
import com.ecommerce.entity.PmsPaymentRecord;
import com.ecommerce.vo.PayOrderVO;
import com.ecommerce.vo.PaymentRecordVO;
import com.ecommerce.vo.ReconciliationVO;

import java.time.LocalDate;
import java.util.List;

public interface PaymentService extends IService<PmsPaymentRecord> {

    PayOrderVO createPayOrder(PayRequestDTO dto);

    String handlePayCallback(PayCallbackDTO dto, Integer payType);

    Integer queryPayStatus(Long orderId);

    void closePay(Long orderId);

    IPage<PaymentRecordVO> listPaymentRecords(ReconciliationQueryDTO dto, Integer pageNum, Integer pageSize);

    List<ReconciliationVO> dailyReconciliation(LocalDate date);

    void confirmReconciliation(LocalDate date);

    byte[] exportPaymentRecords(ReconciliationQueryDTO dto);
}
