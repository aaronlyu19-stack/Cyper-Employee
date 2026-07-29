package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils;
import com.google.common.base.Enums;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Optional;


/**
 * @author limingliang
 * 该节点替换执行蚁盾。@Deprecated
 */
@Slf4j
@Builder
@Getter
@Setter
@Deprecated
public class RepayRouteP040027ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_ROUTE_PROCESS_NODE_P040027;
    }

    @Override
    public void destroy() {

    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        Map<String, Object> routeFacts = calcRouteFactMap(processContext.getFacts());
        Optional<String> repayChannel = resolveRepayChannel(routeFacts);
//        processContext.addFact(RouteFactConstants.RESULT_RESOLVED_REPAY_CHANNEL, repayChannel.orElse(null));
    }

    private Optional<String> resolveRepayChannel(Map<String, Object> routeFacts) {
        String assetBank = RouteConvertUtils.toStr(routeFacts.get(RouteFactConstants.ASSET_BANK));
        String assetId = RouteConvertUtils.toStr(routeFacts.get(RouteFactConstants.ASSET_ID));
        Boolean claimed = RouteConvertUtils.toBoolean(routeFacts.get(RouteFactConstants.DEDUCT_CHANNEL_IS_CLAIMED));
        Boolean partRepayByPlanAmount = RouteConvertUtils.toBoolean(routeFacts.get(RouteFactConstants.DEDUCT_CHANNEL_IS_ALL_AMOUNT_REPAY));
        Boolean downAmountByPlanComponents = RouteConvertUtils.toBoolean(routeFacts.get(RouteFactConstants.DEDUCT_CHANNEL_IS_DOWN_BY_PLAN_COMPONENTS));

        if (!resolveByRoute(assetBank, assetId)) {
            return Optional.empty();
        }

        if (BooleanUtils.isTrue(claimed)) {
            return Optional.of(CommonConst.PAYMENT);
        }

        if (BooleanUtils.isTrue(partRepayByPlanAmount) || BooleanUtils.isTrue(downAmountByPlanComponents)) {
            return Optional.of(CommonConst.PAYMENT);
        } else {
            return Optional.of(CommonConst.DOCKING);
        }
    }

    private boolean resolveByRoute(String assetBank, String assetId) {
        return configFunctions.repayChannelByRoute(Enums.getIfPresent(BankEnum.class, assetBank).orNull(), assetId);
    }

    private Map<String, Object> calcRouteFactMap(Map<String, Object> facts) {
        Map<String, Object> routeFacts = Maps.newHashMap();
        transfer(facts, routeFacts, RouteFactConstants.ASSET_BANK);
        transfer(facts, routeFacts, RouteFactConstants.ASSET_ID);
        transfer(facts, routeFacts, RouteFactConstants.DEDUCT_CHANNEL_IS_CLAIMED);
        transfer(facts, routeFacts, RouteFactConstants.DEDUCT_CHANNEL_IS_DOWN_BY_PLAN_COMPONENTS);
        transfer(facts, routeFacts, RouteFactConstants.DEDUCT_CHANNEL_IS_ALL_AMOUNT_REPAY);
        return routeFacts;
    }

    private void transfer(Map<String, Object> source, Map<String, Object> target, String key) {
        target.put(key, source.get(key));
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
