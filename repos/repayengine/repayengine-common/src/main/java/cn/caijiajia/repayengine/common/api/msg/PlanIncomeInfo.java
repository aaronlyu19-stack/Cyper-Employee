package cn.caijiajia.repayengine.common.api.msg;

import cn.caijiajia.loancore.common.type.TermComponentType;
import lombok.*;

import java.util.List;

/**
 * 分期入账明细
 * @description: 分期入账明细
 * @author: wuqingwu
 * @create: 2024/09/24 17:44
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlanIncomeInfo {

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
    private List<PlanComponentDetail> planComponentDetailList;

    /**
     * 对应扣款单流水号
     */
    private String deductBillNo;

    /**
     * 订单对应业务类型
     */
    private String businessType;


    /**
     * 各成分明细
     */
    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PlanComponentDetail{
        /**
         * 还款成分
         */
        private TermComponentType componentsEnum;

        /**
         * 本次还款金额
         */
        private Integer repayAmount;

    }
}
