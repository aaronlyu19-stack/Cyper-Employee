package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.reselectbankextend.resolver.input;

import cn.caijiajia.lendengine.bo.RepayCardChannelBo;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.constants.BizDecisionBankRouteElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.reselectbankextend.api.IBizDecisionReselectBankExtendInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.reselectbankextend.dto.BizDecisionReselectBankExtendReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.RepayCardChannelReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author handian
 * @Date 2022/5/10 16:44
 * @Description:
 */
@Service
@Slf4j
public class BizDecisionReselectBankExtendInputRepayCardNoChannelResolver implements IBizDecisionReselectBankExtendInputResolver {


    private static String ERR_DEFAULT_VALUE = "D#999";
    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Override
    public String resolve(BizDecisionReselectBankExtendReq req) {
        LendApplyCommitInput input = req.getInput();
        LendApplyBo lendApplyBo = req.getLendApplyBo();

        List<RepayCardChannelBo> repayCardChannelBos;
        try {

            repayCardChannelBos = lendBizCacheProxyService.repayCardChannels(input.getBizSerial(),
                    RepayCardChannelReq.builder()
                            .repayCardId(lendApplyBo.getLendRecordDataBo().getRepayCardId())
                            .build(), LendBizCacheFetchStrategyEnum.ONLY_FETCH_REMOTE).orElse(null);
        } catch (Exception e) {
            LELog.warn(log, e, () -> "获取还款卡支持渠道异常,默认上送：D#999");
            return ERR_DEFAULT_VALUE;
        }
        if (CollectionUtils.isEmpty(repayCardChannelBos)) {
            return StringUtils.EMPTY;
        }
        return repayCardChannelBos.stream().map(RepayCardChannelBo::getChannel).collect(Collectors.joining(","));
    }

    @Override
    public IElementProvided elementProvided() {
        return BizDecisionBankRouteElementEnum.REPAY_CARD_NO_SIGN_CHANNELS;
    }
}
