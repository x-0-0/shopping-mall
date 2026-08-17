package com.ecommerce.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.dto.ReconciliationQueryDTO;
import com.ecommerce.entity.PmsRefundRecord;
import com.ecommerce.vo.RefundRecordVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.math.BigDecimal;

@Mapper
public interface PmsRefundRecordMapper extends BaseMapper<PmsRefundRecord> {

    IPage<RefundRecordVO> selectRefundRecordPage(Page<PmsRefundRecord> page, @Param("query") ReconciliationQueryDTO query);

    Long selectSuccessCountByDate(@Param("date") LocalDate date);

    BigDecimal selectSuccessAmountByDate(@Param("date") LocalDate date);
}
