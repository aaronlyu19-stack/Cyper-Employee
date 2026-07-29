package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.anyRepay.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductFlexibleRepayCheckModule;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.anyRepay.IAnyRepayCheck;
import cn.caijiajia.fundcore.util.MoneyUtil;
import org.springframework.stereotype.Service;

/**
 * Created by huangshimin on 2024/2/26.
 * <p>
 * 针对开放灵活还款的资金包配置，资方是否要求本次灵活还款提交的金额大于等于多少。无要求时默认选“大于0.01元”。
 */
@Service
public class FlexibleRepayMinAmountCheck implements IAnyRepayCheck {



    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductFlexibleRepayCheckModule fundDeductFlexibleRepayCheckModule) {
        String flexibleRepayMinRepayAmount = fundDeductFlexibleRepayCheckModule.getFlexibleRepayMinRepayAmount();
        RepayReq repayReq = repayTransBo.getRepayReq();

        if (repayReq.getRepayTotal() != null && repayReq.getRepayTotal() < MoneyUtil.yuan2Fen(flexibleRepayMinRepayAmount)) {
            throw CommonExceptionFactory.flexibleRepayMinRepayAmountException;
        }
    }

    @Override
    public AnyRepaySceneType scene() {
        return AnyRepaySceneType.FLEXIBLE_REPAY_MIN_AMOUNT;
    }
}
