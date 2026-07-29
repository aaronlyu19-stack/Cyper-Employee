package cn.caijiajia.repayengineapi.integration.bo;

import lombok.*;

import java.util.List;

/**
 * 入账订单明细
 *
 * @author: wuqingwu
 * @create: 2025/05/30 17:51
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncomeOrderDetail {

    /**
     * 订单号
     */
    private String stageOrderNo;
    /**
     * 是否为联合贷
     * Y/N
     */
    private String jointLoan;
    /**
     * 各分期金额明细
     */
    private List<IncomePlanDetail> planDetailList;

    /**
     * 对应扣款单流水号
     */
    private String deductBillNo;

    /**
     * 订单对应业务类型
     */
    private String productCd;

    /**
     * 各分期金额明细
     */
    private List<IncomeSubOrderDetail> subOrderDetailList;

}
