package cn.caijiajia.repayengine.domain.bill.repayment;

import lombok.*;

import java.util.List;

/**
 * @description: 入账单下对应订单信息
 * @author: wuqingwu
 * @create: 2024/04/09 20:11
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IncomeBillOrderInfo {

    private String orderNo;

    private List<IncomeBillPlanInfo> planInfoList;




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

