package cn.caijiajia.fundcore.service.fundcore.common.impl.dyccb;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.creditlimit.CreditLimitAccountantContext;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.fundcore.service.standard.creditlimit.CreditLimitAccountantHandler;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DyccbOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private CreditLimitAccountantHandler creditLimitAccountantHandler;

    @Override
    public String getBank() {
        return BankEnum.DYCCB.toString();
    }


    @Override
    public void doAfterRepayOver(ProcessContext context) {
        RepayTransBo repayTransBo = (RepayTransBo) context.getRequestParam();
        RepayResult result = repayTransBo.getRepayResult();
        if (result.getStatus() == StatusEnum.SUCCESS) {
             creditLimitAccountantHandler.handle(CreditLimitAccountantContext.builder().assetId(repayTransBo.getAssetId()).mBank(repayTransBo.getBank()).mUid(repayTransBo.getUid()).build());

        }
    }

}
