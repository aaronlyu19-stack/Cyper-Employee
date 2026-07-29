package cn.caijiajia.fundcore.service.fundcore.lend.trial;

import cn.caijiajia.bankgateway.common.req.StageOrderTrialReq;
import cn.caijiajia.bankgateway.common.resp.StageOrderTrialResp;

/**
 * 放款服务-还款计划试算接口
 *
 * @Author wangjingyuan
 * @Date 2019-04-08 19:02
 * @Version 1.0
 **/
public interface ILendTrialService {
    /**
     * 还款计划试算
     *
     * @param trialReq 还款计划试算请求报文
     * @return 还款计划试算响应报文
     */
    StageOrderTrialResp makeStageOrderTrial(StageOrderTrialReq trialReq);


}
