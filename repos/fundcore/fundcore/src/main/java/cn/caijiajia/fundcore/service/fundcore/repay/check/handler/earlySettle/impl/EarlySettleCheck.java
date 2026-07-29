package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.earlySettle.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductEarlySettleCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.earlySettle.ISettleRepayCheck;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;

/**
 * Created by huangshimin on 2024/2/26.
 *
 * 资方是否支持：提前结清（未逾期情况下）
 */
@Service
public class EarlySettleCheck implements ISettleRepayCheck {


    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductEarlySettleCheckModule fundDeductEarlySettleCheckModule) {
        if (BooleanUtils.isFalse(fundDeductEarlySettleCheckModule.getSupportEarlySettle())) {
            throw CommonExceptionFactory.settleAdvanceRepayException;
        }

        context.getResultMap().put(RepayCheckEnum.SETTLE_ADVANCE.name(), 1);
    }

    @Override
    public SettleRepaySceneType scene() {
        return SettleRepaySceneType.SETTLE_ADVANCE;
    }
}
