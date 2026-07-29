package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;

public class SingleCreditCheckProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private CreditInfoService creditInfoService;
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(lendTransBo.getCreditInfoCondition());
        if(creditInfo==null){
            processContext.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.NOT_EXIST);

        }else {
            if(creditInfo.getCreditStatus().equals(CreditStatusEnum.DENIED.toString())){
                LendProcessParam lendProcess = lendTransBo.getLendProcess();
                if(lendProcess==null){
                    lendProcess=new LendProcessParam();
                }
                lendProcess.setLendResult(QuotaHandleResult.builder().status(StatusEnum.FAIL).retMsg(creditInfo.getResponseInfo()).build());
                lendTransBo.setLendProcess(lendProcess);
            }
            processContext.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, creditInfo.getCreditStatus());
        }
        return next();
    }
}
