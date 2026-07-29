package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.heavy;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.lendfront.configuration.LFConfigs;
import cn.caijiajia.lendengine.lendfront.domain.CustomerStrategy;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.AbstractLendRouteBizFlowService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.Map;

/**
 * @author caochen
 */
@Service(BizFlowConstants.H_FRONT_CUSTOMER_STRATEGY)
public class FrontCustomerStrategyService extends AbstractLendRouteBizFlowService {
	@Autowired
	LFConfigs configs;

	@Override
	public String getBizNodeName() {
		return BizFlowNodeEnum.H_FRONT_CUSTOMER_STRATEGY.getBeanCode() + "-" + BizFlowNodeEnum.H_FRONT_CUSTOMER_STRATEGY.getNodeDesc();
	}

	@Override
	public ProcessResult process(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		Map<String, Object> facts = processContext.getFacts();
		if (ObjectUtils.isEmpty(context.getCustomerStrategy())) {
			context.setCustomerStrategy(new CustomerStrategy());
		}
		//如果是轮询进入就不需要进行客群策略获取 直接走资金的撮合逻辑与忽略掉营销资金降级逻辑一致
		if (StringUtils.equals(context.getLendRouteV2Bo().getLendRouteWay(), LendRouteWayEnum.POLL.name())) {
			facts.put(BizFlowConstants.BIZ_FLOW_SWITCH_ROUTE_WAY, LendRouteWayEnum.POLL.name());
		}
		//结果集降级
		if (configs.getDowngradeMap().get(BizFlowConstants.USE_SAFE_PROCESS_FLAG_KEY)) {
			facts.put(BizFlowConstants.BIZ_FLOW_SWITCH_DOWN_GRADE, true);
		}
		return createSuccessProcessResult();
	}
}
