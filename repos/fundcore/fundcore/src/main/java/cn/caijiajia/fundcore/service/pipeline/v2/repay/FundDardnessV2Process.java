package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.trans.IBankBizSupport;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import org.springframework.beans.factory.annotation.Autowired;

public class FundDardnessV2Process extends AutoNameProcess<IBankBizSupport> {
    @Autowired
    private CommonService commonService;

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    protected ProcessResult doProcess(ProcessContext<IBankBizSupport> processContext, IBankBizSupport bankBizSupport) {
        String bank = bankBizSupport.getBank();
        if (commonService.isDarkness(bank, bankBizSupport.getBizSupport().toString())) {
            return createPausedProcessResult(bank + "资方黑暗期，暂停业务");
        }
        return createSuccessProcessResult();
    }
}
