package cn.caijiajia.fundcore.service.fundcore.credit.check.bank;

import cn.caijiajia.bankgateway.common.constant.ValidationLogStatus;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.lend.FundLendOrderResp;
import cn.caijiajia.fundcore.configuration.SrcBankConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.IPreCreditChecker;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SrcBankPreCreditChecker implements IPreCreditChecker {

    @Autowired
    private SrcBankConfigs srcBankConfigs;
    @Autowired
    private ValidationLogService validationLogService;

    @Override
    public boolean ifCondition(String bank) {
        return BankEnum.SRCBANK.name().equals(bank);
    }

    @Override
    public Tuple<YesNoEnum, CreditStatusEnum> creditCheck(ProcessContext<LendTransBo> context,LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        if (srcBankConfigs.getOldAssetId().contains(lendForm.getAssetId())) {
            return null;
        }
        ValidationLog validationLog = validationLogService.queryValidationLog(lendForm.getUid(), lendForm.getDebitCardNo());
        if (validationLog ==null || !ValidationLogStatus.SUCCESS.toString().equals(validationLog.getStatus())) {
            context.addFact(DecisionInputConstant.FACT_CHECK_BIND_CARD_RESULT, StatusEnum.FAIL);
            FundLendOrderResp fundLendOrderResp = new FundLendOrderResp();
            fundLendOrderResp.setRetCode(String.valueOf(ErrorResponse.NOT_FUND_BIND_CARD_CODE));
            fundLendOrderResp.setRetMsg(ErrorResponse.NOT_FUND_BIND_CARD_MSG);
            lendTransBo.getLendProcess().setFundLendOrderResp(fundLendOrderResp);
            return new Tuple<>(YesNoEnum.YES, CreditStatusEnum.FAILURE);
        }
        return null;
    }
}
