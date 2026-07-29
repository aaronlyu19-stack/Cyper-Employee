package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICommonRepayCheckServiceV2;
import cn.caijiajia.fundcore.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 配置 NOT_PERIOD_MIX
 * 说明：禁止超过宽限期的分期与未超过的一起还
 */

@Service
public class CheckPeriodAndOtherService implements ICommonRepayCheckServiceV2 {

    @Autowired
    private Configs configs;

    @Override
    public void checkRepay(String bank, List<String> checkItems, List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans, Map<String, Integer> resultMap, RepayReq repayReq) {

        if (checkItems.contains(RepayCheckEnum.NOT_PERIOD_MIX.toString())) {
            //宽限期
            Integer integer = Optional.ofNullable(configs.getFundcoreRepayGracePeriod().get(bank)).orElse(0);

            long count = stagePlans.stream().filter(stagePlan -> new Date().after(DateUtils.addDay(stagePlan.getRepayDate(), integer + 1))).count();
            if (count > 0 && count != stagePlans.size()) {
                throw CommonExceptionFactory.NOT_PERIOD_MIX_EXCEPTION;
            }
        }

    }

}
