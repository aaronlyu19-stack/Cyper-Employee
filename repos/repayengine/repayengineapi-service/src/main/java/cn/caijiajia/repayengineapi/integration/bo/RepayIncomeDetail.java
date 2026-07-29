package cn.caijiajia.repayengineapi.integration.bo;

import lombok.*;

import java.util.List;

/**
 * 入账明细
 * @description: 入账明细
 * @author: wuqingwu
 * @create: 2024/09/23 16:53
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayIncomeDetail {

    /**
     * 订单号
     */
    private String stageOrderNo;
    /**
     * 分期号
     */
    private String stagePlanNo;

    /**
     * 期数
     */
    private Integer stageNo;

    /**
     * 各成分金额明细
     */
    private List<PlanComponentInfo> planComponentInfoList;

    /**
     * 对应扣款单流水号
     */
    private String deductBillNo;

    /**
     * 订单对应业务类型
     */
    private String productCd;



}
