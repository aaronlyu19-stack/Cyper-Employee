package cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider.light;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider.base.AbstractSimpleLendApplyReselectBankDecider;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideInput;
import cn.caijiajia.lendengine.lendapply.util.MonitorAdaptorUtils;
import cn.caijiajia.lendengine.util.DateUtil;
import cn.caijiajia.lendengine.util.LEUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Date;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 轻资产 - 超时校验
 *
 * @author gyk
 * @date 2024/5/16 3:08 PM
 */
@Slf4j
@Service
public class LendLightOverTimeReselectBankDecider extends AbstractSimpleLendApplyReselectBankDecider {

    private static final int ONE_HOUR_MINUTES = 60;
    @Autowired
    private Configs configs;

    @Override
    public SimpleLendApplyPredicateOutput verify(SimpleLendApplyReselectBankDecideInput input) {
        log.info("轻资产超时校验开始:input-{}", JSON.toJSONString(input));
        int hours = LEUtils.nvl(configs.getLendLightPollInterval(), 168);
        Date launchTime = input.getCommonInput().getApplyTime();
        Duration duration = DateUtil.durationBetweenNow(launchTime);
        if (DateUtil.overtime(duration, hours * ONE_HOUR_MINUTES)) {
            log.info("借款发起时间超时:超时时间-{},业务流水号-{}", duration.toHours(), input.getCommonInput().getBizSerial());
            return LendApplyPredicateOutputBuilder.buildPredicateOutputForBlocked(
                    MonitorAdaptorUtils.createBlockScenePayloadWithSeqNo(ErrorRspCode.LEND_TIME_OVER_TIME, "超时 " + duration.toHours() + " 小时")
            );
        }
        return buildPredicateOutputForPass();
    }
}
