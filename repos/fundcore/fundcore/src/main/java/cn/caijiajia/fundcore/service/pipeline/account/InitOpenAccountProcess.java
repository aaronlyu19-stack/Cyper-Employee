package cn.caijiajia.fundcore.service.pipeline.account;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.account.PreAccountResult;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.domain.Bank2Account;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.Bank2AcctService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import org.springframework.beans.factory.annotation.Autowired;

public class InitOpenAccountProcess extends AutoNameProcess<BindCardBo> {
    @Autowired
    private Bank2AcctService bank2AcctService;
    @Override
    protected ProcessResult doProcess(ProcessContext<BindCardBo> context, BindCardBo requestParam) {
        PreAccountResult preAccountResult=new PreAccountResult();
        Bank2Account bank2Account=new Bank2Account();
        bank2Account.setMessage(requestParam.getTryBindCardReq().getCardNo());
        bank2Account.setStatus(StatusEnum.INIT.toString());
        LendForm lendForm=new LendForm();
        lendForm.setUid(requestParam.getTryBindCardReq().getUid());
        lendForm.setCustName(requestParam.getTryBindCardReq().getUserName());
        preAccountResult.setBank2Account(bank2Account);
        bank2AcctService.insertBank2AccountOrUpdate(lendForm,preAccountResult);
        return next();
    }
}
