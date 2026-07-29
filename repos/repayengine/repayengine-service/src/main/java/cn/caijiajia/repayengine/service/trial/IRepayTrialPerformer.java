package cn.caijiajia.repayengine.service.trial;

import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBoV3;

import java.util.Map;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2020/12/15 15:14
 **/
public interface IRepayTrialPerformer {

    /**
     * feecalculator 分期制还款试算接口
     */
    void repayTrial4Stage(RepayTrialBoV3 repayTrialBo);


    /**
     * feecalculator 账期制还款试算接口
     *
     * @param repayTrialBo
     * @return 试算结果BY 优惠券分组响应
     */
    Map<String, RepaymentTrialRespV3> repayTrial4Bill(RepayTrialBoV3 repayTrialBo);
}
