package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.normalRepay.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductNormalRepayCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.normalRepay.INormalRepayCheck;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;

/**
 * Created by huangshimin on 2024/2/23.
 * <p>
 * 资方是否支持：还款日当天还款（单期）
 */
@Service
public class RepayOnBillingDateCheck implements INormalRepayCheck {

    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductNormalRepayCheckModule fundDeductNormalRepayCheckModule) {
        if (BooleanUtils.isFalse(fundDeductNormalRepayCheckModule.getSupportRepayOnBillingDate())) {
            throw CommonExceptionFactory.dueRepayException;
        }

        context.getResultMap().put(NormalRepaySceneType.REPAY_ON_BILLING_DATE.name(), 1);
    }

    @Override
    public NormalRepaySceneType scene() {
        return NormalRepaySceneType.REPAY_ON_BILLING_DATE;
    }
}
