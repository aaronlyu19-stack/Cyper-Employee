package cn.caijiajia.fundcore.bo.clearing;

import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import lombok.*;

/**
 * @author MJC
 * @create 2021/7/13
 * @desc 二清 还款计划变更上下文
 **/
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ClearingRepayPlanChangeContext extends ClearingContext {

    /**
     * 资方
     */
    private String bank;

    /**
     * assetId
     */
    private String assetId;

    /**
     * uid
     */
    private String uid;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 资方还款计划
     */
    private RepayPlanStoreResult repayPlanStoreResult;

}
