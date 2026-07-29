package cn.caijiajia.repayengine.domain.bill.trial;

import cn.caijiajia.feecalculator.common.resp.repay.RepaymentTrialResp;
import cn.caijiajia.feecalculator.common.v2.bo.RepayTrialConfigsV2;
import cn.caijiajia.repayengine.common.resp.RepayTrialPlanListComponentVo;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * @desc:新老试算封装门面类，兼容新老核心算费的返回对象
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2020/8/18 15:55
 **/
@Getter
@Setter
public class RepayTrialResult extends RepaymentTrialResp {
    /**
     * 还款试算结果 By 订单
     */
    private Map<String, RepayTrialConfigsV2> repayTrialConfig;


    /**
     * 按照bank-assetId拆分完整的「还款明细」
     * Map<couponId, Map<AssetBank-AssetId, Object>>
     * 账期制专用
     */
    private Map<String, Map<String, RepayTrialPlanListComponentVo>> repayTrialPlanListComponentMap;

    /**
     * 还款试算后结清违约金 By 订单
     */
    private Map<String, Integer> realTotEarlySettleFeeMap;


    /**
     * 还款试算后优惠券调减金额 By 订单
     */
    private Map<String, Integer> realTotCouponDownAmtMap;
}
