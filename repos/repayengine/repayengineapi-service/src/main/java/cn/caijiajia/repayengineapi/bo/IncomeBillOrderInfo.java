package cn.caijiajia.repayengineapi.bo;

import lombok.*;

import java.util.List;

/**
 * 入账单对应的订单信息
 * @description:
 * @author: wuqingwu
 * @create: 2024/09/25 16:01
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IncomeBillOrderInfo {

    private String orderNo;

    private List<IncomeBillPlanInfo> planInfoList;


    /**
     * 分期明细
     */
    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class IncomeBillPlanInfo{

        /**
         * 分期号
         */
        private String planNo;

    }
}
