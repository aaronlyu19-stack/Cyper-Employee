package cn.caijiajia.fundcore.service.pipeline.lend.srcb;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.SrcBankConfigs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
/**
 * @author MJC
 * @create 2021/10/11
 * @desc 上农放款流程验证
 **/
@Service
public class SrcbLendFlowValidProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private SrcBankConfigs srcBankConfigs;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {

        // 资方扣款流程
        if (srcBankConfigs.getNewAssetId().contains(lendTransBo.getLendForm().getAssetId())) {
            context.addFact(DecisionInputConstant.LEND_FLOW_VALID, "V2");
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
