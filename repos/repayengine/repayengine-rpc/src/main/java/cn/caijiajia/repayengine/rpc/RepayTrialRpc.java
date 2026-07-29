package cn.caijiajia.repayengine.rpc;

import cn.caijiajia.framework.rpc.BaseRpc;
import cn.caijiajia.repayengine.domain.req.RepayTrialCalculationReq;
import cn.caijiajia.repayengine.domain.resp.RepayTrialCalculationResp;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.validation.Valid;

@Service
public class RepayTrialRpc extends BaseRpc {
    private static final String URL_REPAY_TRIAL = "/repay_trial";

    @Value("${url.repayengine}")
    private String repayengine;

    /**
     * 还款申请提交
     */
    public RepayTrialCalculationResp repayApplySubmit(@Valid RepayTrialCalculationReq req) {
        String rtnMsg = this.getHttpClient().doPost(repayengine + URL_REPAY_TRIAL, req);
        if (StringUtils.isBlank(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, RepayTrialCalculationResp.class);
    }
}
