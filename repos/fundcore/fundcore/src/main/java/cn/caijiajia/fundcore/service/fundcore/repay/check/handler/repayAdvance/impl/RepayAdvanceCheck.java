package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayAdvance.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductEarlyRepayCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayAdvance.IRepayAdvanceCheck;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;

/**
 * Created by huangshimin on 2024/2/20.
 * <p>
 * 资方是否支持：提前还当期
 */
@Service
public class RepayAdvanceCheck implements IRepayAdvanceCheck {


    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductEarlyRepayCheckModule fundDeductEarlyRepayCheckModule) {
        if (BooleanUtils.isFalse(fundDeductEarlyRepayCheckModule.getSupportRepayAdvance())) {
            throw CommonExceptionFactory.repayAdvanceException;
        }
        context.getResultMap().put(RepayCheckEnum.REPAY_ADVANCE.name(), 1);
    }

    @Override
    public RepayAdvanceSceneType scene() {
        return RepayAdvanceSceneType.REPAY_ADVANCE;
    }
}
