package com.ecommerce.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.dto.ReconciliationQueryDTO;
import com.ecommerce.entity.PmsPaymentRecord;
import com.ecommerce.vo.PaymentRecordVO;
import com.ecommerce.vo.ReconciliationVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface PmsPaymentRecordMapper extends BaseMapper<PmsPaymentRecord> {

    IPage<PaymentRecordVO> selectPaymentRecordPage(Page<PmsPaymentRecord> page, @Param("query") ReconciliationQueryDTO query);

    List<ReconciliationVO> selectDailyReconciliation(@Param("date") LocalDate date);

    Long selectSuccessCountByDate(@Param("date") LocalDate date, @Param("payType") Integer payType);

    java.math.BigDecimal selectSuccessAmountByDate(@Param("date") LocalDate date, @Param("payType") Integer payType);
}
