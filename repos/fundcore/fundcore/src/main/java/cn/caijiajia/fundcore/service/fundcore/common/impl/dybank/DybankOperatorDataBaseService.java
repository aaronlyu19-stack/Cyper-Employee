package cn.caijiajia.fundcore.service.fundcore.common.impl.dybank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.creditlimit.CreditLimitAccountantContext;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.fundcore.service.standard.creditlimit.CreditLimitAccountantHandler;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DybankOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private CreditLimitAccountantHandler creditLimitAccountantHandler;

    @Override
    public String getBank() {
        return BankEnum.DYBANK.toString();
    }


    @Override
    public void doAfterLendSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        creditLimitAccountantHandler.handle(CreditLimitAccountantContext.builder().assetId(lendTransBo.getAssetId()).mBank(lendTransBo.getBank()).mUid(lendTransBo.getUid()).build());
    }

    @Override
    public void doAfterRepayOver(ProcessContext context) {
        RepayTransBo repayTransBo = (RepayTransBo) context.getRequestParam();
        RepayResult result = repayTransBo.getRepayResult();
        if (result.getStatus() == StatusEnum.SUCCESS) {
            creditLimitAccountantHandler.handle(CreditLimitAccountantContext.builder().assetId(repayTransBo.getAssetId()).mBank(repayTransBo.getBank()).mUid(repayTransBo.getUid()).build());

        }
    }

    @Override
    public void doAfterCreditSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
        if (StatusEnum.SUCCESS.equals(creditResult.getStatus())) {
            creditLimitAccountantHandler.handle(CreditLimitAccountantContext.builder().assetId(lendTransBo.getAssetId()).mBank(lendTransBo.getBank()).mUid(lendTransBo.getUid()).build());
        }
    }

}
