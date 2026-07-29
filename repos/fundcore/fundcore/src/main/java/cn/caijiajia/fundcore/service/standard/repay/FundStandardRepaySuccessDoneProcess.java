package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.RepayResultHandlerFactory;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 还款成功后续操作
 *
 * @author zengxiaojie
 */
@Service
public class FundStandardRepaySuccessDoneProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private RepayResultHandlerFactory repayResultHandlerFactory;

    @Autowired
    private TransLogService transLogService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        RepayResult result = repayTransBo.getRepayResult();
        if (result == null) {
            TransLog transLog = new TransLog();
            transLog.setResult(TransResultStatus.SUCCESS.toString());
            transLogService.updateTransLogByBizSerial(transLog, repayTransBo.getBizSerial());
        } else {
            // 纪录还款日志
            repayResultHandlerFactory.getRepayResultService(repayTransBo).recordRepayLog(processContext, repayTransBo);

        }

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
