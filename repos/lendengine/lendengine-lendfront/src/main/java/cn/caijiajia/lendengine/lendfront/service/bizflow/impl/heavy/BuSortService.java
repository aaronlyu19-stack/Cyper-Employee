package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.heavy;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendfront.domain.FundInfo;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.AbstractLendRouteBizFlowService;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * bu排序
 */
@Service(BizFlowConstants.H_BU_SORT)
public class BuSortService extends AbstractLendRouteBizFlowService {

	@Override
	public String getBizNodeName() {
		return BizFlowNodeEnum.H_BU_SORT.getBeanCode() + "-" + BizFlowNodeEnum.H_BU_SORT.getNodeDesc();
	}

	@Override
	public ProcessResult process(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		getBuSortFormSubProcess(processContext, context);
		return createSuccessProcessResult();
	}

	/**
	 * 将准入返回信息设置到context
	 */
	private void getBuSortFormSubProcess(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		FundInfo fundInfo = context.getFundInfo();
		Map<String, Object> facts = processContext.getFacts();
		List<Map<String, Object>> resultList = (List<Map<String, Object>>) facts.get(BizFlowConstants.FACTS_RESULT_LIST);
		if (ObjectUtils.isEmpty(facts.get(BizFlowConstants.FACTS_RESULT_LIST))
		&& !StringUtils.isEmpty(context.getCustomerStrategy().getStrategyKey())
		&& context.isNarrowFlag()
		) {
			throwErrorException(context, ErrorRspCode.NO_HIT_SORT_LIST);
		}

		if (!CollectionUtils.isEmpty(resultList)) {
			List sortAfterBu = resultList.stream()
					.map(map -> ((Map) map.get(BizFlowConstants.FACTS_RISK_DEAD_KEY))
							.get(BizFlowConstants.FACTS_BANK_ASSET)).collect(Collectors.toList());
			context.getCustomerStrategy().setSourceResultList(resultList);
			fundInfo.setProcessSortAfterBu(sortAfterBu);
		}
	}
}
