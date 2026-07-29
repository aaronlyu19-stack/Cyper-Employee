package cn.caijiajia.repayengine.service.repay.repaytrialformer;

import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;

public interface RepayTrialFormer {

    RepayTrialResp doRepayTrial(RepayTrialContext repayTrialContext);
}
