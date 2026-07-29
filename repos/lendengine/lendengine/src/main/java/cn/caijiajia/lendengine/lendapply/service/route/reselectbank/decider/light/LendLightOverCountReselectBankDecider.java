package cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider.light;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider.base.AbstractSimpleLendApplyReselectBankDecider;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideInput;
import cn.caijiajia.lendengine.lendapply.util.MonitorAdaptorUtils;
import cn.caijiajia.lendengine.util.LEUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 轻资产 - 上限次数校验
 *
 * @author gyk
 * @date 2024/5/16 3:08 PM
 */
@Slf4j
@Service
public class LendLightOverCountReselectBankDecider extends AbstractSimpleLendApplyReselectBankDecider {

    @Autowired
    private Configs configs;

    @Override
    public SimpleLendApplyPredicateOutput verify(SimpleLendApplyReselectBankDecideInput input) {
        log.info("轻资产上限次数校验开始:input-{}", JSON.toJSONString(input));
        int configCount = LEUtils.nvl(configs.getLendLightPollCount(), 10);
        int currentCount = LEUtils.nvl(input.getCommonInput().getReSelectBankCount(), 0);
        if (currentCount >= configCount) {
            log.info("资方重路由次数超出上限:当前次数-{},配置上限次数-{}", currentCount, configCount);
            return LendApplyPredicateOutputBuilder.buildPredicateOutputForBlocked(
                    MonitorAdaptorUtils.createBlockScenePayloadWithSeqNo(ErrorRspCode.LEND_RE_SELECT_BANK_OVER_COUNT, "当前次数 " + currentCount)
            );
        }
        return buildPredicateOutputForPass();
    }
}
