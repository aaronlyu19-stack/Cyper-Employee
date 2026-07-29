package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.multiRepayAdvance.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductEarlyRepayMultiCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.multiRepayAdvance.IMultiRepayAdvanceCheck;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;

/**
 * Created by huangshimin on 2024/2/23.
 * <p>
 * 资方是否支持：提前还多期, 一般默认配置“不支持”
 */
@Service
public class MultiRepayAdvanceCheck implements IMultiRepayAdvanceCheck {

    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductEarlyRepayMultiCheckModule fundDeductEarlyRepayMultiCheckModule) {

        if (BooleanUtils.isFalse(fundDeductEarlyRepayMultiCheckModule.getSupportEarlyRepayMultiPeriod())) {
            throw CommonExceptionFactory.multiStageRepayException;
        }

        context.getResultMap().put(RepayCheckEnum.MULTI_STAGE.name(), 1);
    }

    @Override
    public MultiRepayAdvanceSceneType scene() {
        return MultiRepayAdvanceSceneType.MULTI_REPAY_NOT_CONTAIN_EXCEED;
    }
}
