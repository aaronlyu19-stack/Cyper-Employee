package cn.caijiajia.lendengine.client.delegator;

import cn.caijiajia.loan.common.req.loantrial.LendTrialReq;
import cn.caijiajia.loan.common.req.loantrial.LoanTrialReq;
import cn.caijiajia.loan.common.resp.loantrial.LendTrialResp;
import cn.caijiajia.loan.common.resp.loantrial.LoanTrialResp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Created by zengxiaojie on 2019/08/01.
 */
@Component
public class LoanRpc {

    @Autowired
    private LoanDelegator loanDelegator;

    /**
     * 最老版本的试算，代码已无用
     */
    @Deprecated
    public LoanTrialResp loanTrial(LoanTrialReq req) {
        return loanDelegator.loanTrial(req);
    }

    public LendTrialResp lendTrial(LendTrialReq req) {
        return loanDelegator.lendTrial(req);
    }

}
