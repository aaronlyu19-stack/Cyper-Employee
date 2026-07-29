package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayTrial.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductRepayTrialCheckModule;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayTrial.IRepayTrialCheck;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * Created by huangshimin on 2024/2/29.
 */
@Service
public class RepayTrialFailCheck implements IRepayTrialCheck {


    @Override
    public void repayCheck(RepayTransBo repayTransBo, FundDeductRepayTrialCheckModule fundDeductRepayTrialCheckModule) {
        Boolean asFailWhenRepayTrialError = fundDeductRepayTrialCheckModule.getAsFailWhenRepayTrialError();
        boolean repayTrialError = repayTransBo.getRepayTrialResp() == null || !Objects.equals(StatusEnum.SUCCESS, repayTransBo.getRepayTrialResp().getStatus());
        if (repayTrialError && BooleanUtils.isTrue(asFailWhenRepayTrialError)) {
            // 如果试算有返回结果，就拿试算返回的描述作为原因返回
            if (repayTransBo.getRepayTrialResp() != null && StringUtils.isNotBlank(repayTransBo.getRepayTrialResp().getRetMsg())) {
                throw new CjjClientException(ErrorResponse.REPAY_TRIAL_FAIL_CODE, repayTransBo.getRepayTrialResp().getRetMsg());
            }
            throw CommonExceptionFactory.repayTrialFailException;
        }
    }

    @Override
    public RepayTrialSceneType scene() {
        return RepayTrialSceneType.REPAY_TRIAL_FAIL;
    }
}
