package cn.caijiajia.channelcore.service.common.repay;

import cn.caijiajia.channelcore.enums.RepayModeEnum;
import cn.caijiajia.channelcore.service.Repay;
import cn.caijiajia.channelcore.service.bo.repay.RepaySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;

public interface IRepaySubmitService extends Repay {
    String repaySubmit(RepaySubmitReq repaySubmitReq);

    RepayModeEnum repayMode();

    RepayTrialResp repayTrial(RepaySubmitReq repaySubmitReq);

    void repaySubmit(RepaySubmitReq repaySubmitReq,RepayTrialResp repayTrialResp);


}
