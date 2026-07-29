package cn.caijiajia.fundcore.service.pipeline.bindcard;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.domain.Bank2Account;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.Bank2AcctService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import org.springframework.beans.factory.annotation.Autowired;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_BANK_2_STATUS;

public class AcctCheckCardProcess extends AutoNameProcess<BindCardBo> {
    @Autowired
    private Bank2AcctService bank2AcctService;
    @Override
    protected ProcessResult doProcess(ProcessContext<BindCardBo> processContext, BindCardBo bindCardBo) {
        Bank2Account bank2AccountByUid = bank2AcctService.getBank2AccountByUid(bindCardBo.getTryBindCardReq().getUid());
        if(bank2AccountByUid!=null){
            processContext.addFact(FACT_BANK_2_STATUS, bank2AccountByUid.getStatus());

        }else {
            processContext.addFact(FACT_BANK_2_STATUS, StatusEnum.NOT_EXIST);
        }
        return next();
    }
}
