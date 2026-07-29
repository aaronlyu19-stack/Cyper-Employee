package cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider.base.AbstractSimpleLendApplyReselectBankDecider;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideInput;
import cn.caijiajia.lendengine.lendapply.util.MonitorAdaptorUtils;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.util.DateUtil;
import cn.caijiajia.lendengine.util.LEUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Date;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * @author limingliang
 */
@Service
public class LendOverTimeReselectBankDecider extends AbstractSimpleLendApplyReselectBankDecider {

    private static final int ONE_HOUR_MINUTES = 60;
    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public SimpleLendApplyPredicateOutput verify(SimpleLendApplyReselectBankDecideInput input) {
        int hours = LEUtils.nvl(configFunctions.lendPollInterval(), 72);
        Date launchTime = input.getCommonInput().getApplyTime();
        Duration duration = DateUtil.durationBetweenNow(launchTime);
        if (DateUtil.overtime(duration, hours * ONE_HOUR_MINUTES)) {
            return LendApplyPredicateOutputBuilder.buildPredicateOutputForBlocked(
                    MonitorAdaptorUtils.createBlockScenePayloadWithSeqNo(ErrorRspCode.LEND_TIME_OVER_TIME, "超时 " + duration.toHours() + " 小时")
            );
        }
        return buildPredicateOutputForPass();
    }
}
