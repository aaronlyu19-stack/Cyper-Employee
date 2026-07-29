package cn.caijiajia.feecalculator.service.v4.stmt;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v4.bo.StmtRepayBizFlowContextV4;
import cn.caijiajia.feecalculator.service.repaytrial.RepayTrialService;
import cn.caijiajia.feecalculator.service.v4.BaseRepayTrialBizFlowProcess;
import cn.caijiajia.feecalculator.service.v4.RepayProcessBeanNameV4;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * desc:账期制前置校验
 *
 * @author 1+7
 * @date 2024/4/8 4:01 PM
 */
@Service("stmt10000PreCheck")
public class StmtRepayProcess10000PreCheck extends BaseRepayTrialBizFlowProcess<StmtRepayBizFlowContextV4> {
    @Autowired
    private RepayTrialService repayTrialService;

    @Override
    protected ProcessResult process(ProcessContext<StmtRepayBizFlowContextV4> contextV4ProcessContext, StmtRepayBizFlowContextV4 repayBizFlowContext) {
        BillRepaymentTrialReq req = repayBizFlowContext.getRepaymentTrialReqV3();
        repayTrialService.checkParam(req.getTrialType(), req.getTrialDeducts(), req.getRepayAmount(), req.getTrialScene(), req.getOrderList());
        //还款时间转换为日期
        Date repayDay = new DateTime(req.getRepayDate()).withTimeAtStartOfDay().toDate();
        req.setRepayDate(repayDay);
        repayBizFlowContext.setRepayDate(repayDay);
        repayBizFlowContext.setExtraInfo(req.getExtraInfo());
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return RepayProcessBeanNameV4.STMT_10000_PRE_CHECK.getDesc();
    }

}
