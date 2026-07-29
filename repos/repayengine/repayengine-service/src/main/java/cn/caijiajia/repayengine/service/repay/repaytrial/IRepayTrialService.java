package cn.caijiajia.repayengine.service.repay.repaytrial;


import cn.caijiajia.repayengine.common.req.RepayTrialCalculationReq;
import cn.caijiajia.repayengine.common.req.RepayTrialReqV3;
import cn.caijiajia.repayengine.common.resp.RepayTrialCalculationResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialRespV3;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBoV3;

public interface IRepayTrialService {

    /**
     * 还款试算 1.0 头条使用
     */
    @Deprecated
    RepayTrialCalculationResp repayTrial(RepayTrialCalculationReq req);

    /**
     * 还款试算 3.0 统一入口，支持账期制与分期制
     */
    RepayTrialRespV3 repayTrialV3(RepayTrialReqV3 req);
    /**
     * 还款试算 V3.0.0 账期制试算入口
     *
     * @param repayTrialBo 还款试算请求对象
     * @return 还款试算结果
     */
    RepayTrialRespV3 repayTrial4Bill(RepayTrialBoV3 repayTrialBo);
}
