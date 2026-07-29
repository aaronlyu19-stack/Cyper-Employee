package cn.caijiajia.fundcore.service.standard.bindcard.individuation;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.AccountStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.FirstLoanTagService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 小赢扩展处理类
 */
@Slf4j
@Service
public class XyFundOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private FirstLoanTagService firstLoanTagService;


    @Override
    public void doAfterCreditSuccess(ProcessContext context) {
    }

    @Override
    public void doAfterLendSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        LendForm lendForm = lendTransBo.getLendForm();
        firstLoanTagService.pasteFirstLoanTag(lendForm.getBank(), lendForm.getUid(), lendForm.getStageOrderNo());
    }

    @Override
    public void doBeforeTryBindCard(ProcessContext context) {
        context.addFact(DecisionInputConstant.FACT_FUND_STANDARD_RE_TRY_BIND_CARD, Boolean.TRUE);

    }

    @Override
    public String getBank() {
        return BankEnum.XYFUND.name();
    }
}
