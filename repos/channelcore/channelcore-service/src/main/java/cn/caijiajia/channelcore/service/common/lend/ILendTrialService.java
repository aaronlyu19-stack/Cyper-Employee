package cn.caijiajia.channelcore.service.common.lend;

import cn.caijiajia.channelcore.service.Lend;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialReq;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;

public interface ILendTrialService extends Lend {

    /**
     * <strong> 借款试算 </strong>
     *
     * @param lendTrialReq    借款试算请求
     * @param userTradBusType 业务类型
     * @return LendTrialResp
     */
    LendTrialResp lendTrial(LendTrialReq lendTrialReq, UserTradBusineTypeOutBo userTradBusType);

    /**
     * <strong> 无uid借款试算 </strong>
     *
     * @param lendTrialReq        借款试算请求
     * @return LendTrialResp
     */
    LendTrialResp lendTrialWithoutUid(LendTrialReq lendTrialReq);
}
