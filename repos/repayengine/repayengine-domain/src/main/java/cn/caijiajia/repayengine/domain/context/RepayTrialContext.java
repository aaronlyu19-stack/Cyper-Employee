package cn.caijiajia.repayengine.domain.context;

import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * @desc:
 * @date: 2019-08-20 16:12
 * @author: lizhenjie
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class RepayTrialContext extends RepayContext {
    /**
     * 还款原始请求信息
     */
    private RepayTrialReq req;

    /**
     * 还款原始响应信息
     */
    private RepayTrialResp resp;

    /**
     * 调用还款分配对象
     */
    private RepayTrialBo bo;

    /**
     * 已选择的优惠券的Id
     */
    private String selectedCouponId;

    /**
     * 已指定的溢缴款金额
     */
    private Integer selectedOverPayAmount;

    /**
     * 原始请求参数 还款渠道 repayWay,目前试算灰度用，后期灰度结束，可下掉
     */
    private RepayWay repayWay;

    /**
     * 原始请求参数 还款类型 repayType,目前试算灰度用，后期灰度结束，可下掉
     */
    private RepayType repayType;

}
