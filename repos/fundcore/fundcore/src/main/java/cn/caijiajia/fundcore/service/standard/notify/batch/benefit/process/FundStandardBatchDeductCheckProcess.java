package cn.caijiajia.fundcore.service.standard.notify.batch.benefit.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.bo.NotifyCheckResultBo;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.fundcore.service.standard.notify.check.DefaultNotifyCheckService;
import cn.caijiajia.fundcore.service.standard.notify.check.INotifyCheckService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 批扣回调校验
 *
 * @author zengxiaojie
 */
@Service
public class FundStandardBatchDeductCheckProcess extends AbstractStandardBizFlowProcess<NotifyResultBo> {

    @Autowired
    private List<INotifyCheckService> notifyCheckServices;

    @Autowired
    private DefaultNotifyCheckService defaultNotifyCheckService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<NotifyResultBo> processContext, NotifyResultBo notifyResult) {
        INotifyCheckService notifyCheckService = ServiceSupportUtils.getAnalysisService(notifyCheckServices, BankEnum.valueOf(notifyResult.getBank()), defaultNotifyCheckService);
        NotifyCheckResultBo check = notifyCheckService.check(notifyResult);
        processContext.addFact(DecisionInputConstant.FACT_FUND_STANDARD_NOTIFY_CHECK_RESULT, check.isResult() ? StatusEnum.SUCCESS : StatusEnum.FAIL);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
