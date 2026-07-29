package cn.caijiajia.fundcore.service.pipeline.v2.repay.srcb;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.SrcBankConfigs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class SrcbRepayNotifyChannelProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private SrcBankConfigs srcBankConfigs;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> context, RepayTransBo repayTransBo) {

        //资方扣款流程
        JSONObject ext = repayTransBo.getRepayReq().getExt();
        if (srcBankConfigs.getNewAssetId().contains(repayTransBo.getAssetId())) {
            context.addFact(DecisionInputConstant.REPAY_NOTIFY_CHANNEL, "V2");
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
