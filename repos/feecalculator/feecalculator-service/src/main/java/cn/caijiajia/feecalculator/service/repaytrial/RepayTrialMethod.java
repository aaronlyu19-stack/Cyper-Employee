package cn.caijiajia.feecalculator.service.repaytrial;

import cn.caijiajia.feecalculator.common.req.repay.RepayTrialReq;
import cn.caijiajia.feecalculator.common.resp.repay.RepayTrialResp;

/**
 * @author zhangxin
 * @date 2019-05-07 11:57
 */
public interface RepayTrialMethod {

    RepayTrialResp repayTrial(RepayTrialReq repayTrialReq);

}
