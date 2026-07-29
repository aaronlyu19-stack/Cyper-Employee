package cn.caijiajia.hbloandeal.common.resp.enjoypay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillAmountInfo {
    /**本金*/
    Integer principle;
    /**剩余待还*/
    Integer leftAmount;
    /**已还*/
    Integer repaidAmount;
    /**退款*/
    Integer refundAmount;
    /**利息*/
    Integer fee;
    /**退款*/
    Integer lateFee;
    /**罚息*/
    Integer interest;
    /**还款处理中*/
    Integer payingAmount;
    /**逾期数*/
    Integer exccedCount;

    List<String> billCycleList;
}

