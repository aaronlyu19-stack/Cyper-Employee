package cn.caijiajia.channelcore.service.common.repay;

import cn.caijiajia.channelcore.enums.RepayModeEnum;
import cn.caijiajia.channelcore.service.Repay;
import cn.caijiajia.channelcore.service.bo.repay.RepayTrialReq;
import cn.caijiajia.channelcore.service.bo.repay.RepayTrialTotalResp;

public interface IRepayTrialService extends Repay {
    RepayTrialTotalResp repayTrial(RepayTrialReq repayTrialReq);

    RepayModeEnum repayMode();


}

