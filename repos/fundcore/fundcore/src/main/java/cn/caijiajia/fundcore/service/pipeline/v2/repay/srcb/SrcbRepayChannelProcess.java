package cn.caijiajia.fundcore.service.pipeline.v2.repay.srcb;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class SrcbRepayChannelProcess extends AutoNameProcess<RepayTransBo> {

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> context, RepayTransBo repayTransBo) {

        //资方扣款流程
        JSONObject ext = repayTransBo.getRepayReq().getExt();
        if (ext != null && (RepayChannelEnum.SRCBANK.name().equals(ext.getString("channel")) || "DOCKING".equalsIgnoreCase(ext.getString("channel")))) {
            context.addFact(DecisionInputConstant.FACT_REPAY_TYPE, "SRCBANK");
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
