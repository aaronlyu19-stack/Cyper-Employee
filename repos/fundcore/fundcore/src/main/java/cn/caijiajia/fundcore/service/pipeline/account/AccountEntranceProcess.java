package cn.caijiajia.fundcore.service.pipeline.account;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.Bank2Account;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.Bank2AcctService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import org.springframework.beans.factory.annotation.Autowired;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_BANK_2_STATUS;

public class AccountEntranceProcess  extends AutoNameProcess<LendTransBo>{
    @Autowired
    private Bank2AcctService bank2AcctService;
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        Bank2Account bank2AccountByUid = bank2AcctService.getBank2AccountByUid(lendTransBo.getLendForm().getUid());
        if(bank2AccountByUid!=null){
            processContext.addFact(FACT_BANK_2_STATUS, bank2AccountByUid.getStatus());
            if(bank2AccountByUid.getStatus().equals(StatusEnum.FAIL.toString())){
                LendProcessParam lendProcess = lendTransBo.getLendProcess();
                if(lendProcess==null){
                    lendProcess=new LendProcessParam();
                }
                lendProcess.setLendResult(QuotaHandleResult.builder().status(StatusEnum.FAIL).retMsg(bank2AccountByUid.getMessage()).build());
                lendTransBo.setLendProcess(lendProcess);
            }

        }else {
            processContext.addFact(FACT_BANK_2_STATUS, StatusEnum.NOT_EXIST);
        }
        return next();
    }
}
