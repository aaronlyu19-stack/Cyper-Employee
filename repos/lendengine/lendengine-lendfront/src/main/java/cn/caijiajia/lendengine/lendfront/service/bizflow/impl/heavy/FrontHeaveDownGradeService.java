package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.heavy;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.lendfront.configuration.LFConfigs;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.AbstractLendRouteBizFlowService;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;


/**
 * 撮合降级前置
 *
 * @author caochen
 */
@Service(BizFlowConstants.H_FRONT_DOWN_GRADE_LOGIC)
public class FrontHeaveDownGradeService extends AbstractLendRouteBizFlowService {

	@Autowired
	private LFConfigs configs;

	@Override
	public String getBizNodeName() {
		return BizFlowNodeEnum.H_FRONT_DOWN_GRADE_LOGIC.getBeanCode() + "-" + BizFlowNodeEnum.H_FRONT_DOWN_GRADE_LOGIC.getNodeDesc();
	}

	/**
	 * downGradeWay = true 进入此流程
	 *
	 * @param processContext
	 * @param context
	 * @return
	 */
	@Override
	public ProcessResult process(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		//非轮询进入的时候判断降级 轮询的时候直接走资金撮合逻辑
		if (StringUtils.equals(context.getLendRouteV2Bo().getLendRouteWay(), LendRouteWayEnum.POLL.name())) {
			return createSuccessProcessResult();
		}
		//支持部分降级 当通过营销撮合无方案时候的降级 部分降级逻辑不完善等待进一步升级 暂时关闭所有部分降级
		if (configs.getDowngradeMap().get(BizFlowConstants.USE_PART_PROCESS_FLAG_KEY)) {
			processContext.getFacts().put(BizFlowConstants.BIZ_FLOW_SWITCH_PART_DOWN_GRADE, true);
			if(CollectionUtils.isNotEmpty(context.getFundInfo().getProcessHitList())){
				context.getFundInfo().getProcessHitList().clear();
			}
			return createSuccessProcessResult();
		}
		//如果走资金的降级逻辑开关没有打开 那么前置会抛出异常
		if (!configs.getDowngradeMap().get(BizFlowConstants.USE_SAFE_PROCESS_FLAG_KEY)) {
			// CustomerStrategyService-> 客群策略异常
			if (ObjectUtils.isEmpty(context.getCustomerStrategy()) ||
					CollectionUtils.isEmpty(context.getCustomerStrategy().getSourceRepaymentMethodRespList())) {
				throwErrorException(context, ErrorRspCode.CUSTOMER_STRATEGY_NOT_EXITS);
			}
			// NarrowFundService -> 无资方异常
			if (CollectionUtils.isEmpty(context.getFundInfo().getProcessHitList())) {
				throwErrorException(context, ErrorRspCode.NO_HIT_SORT_LIST);
			}
		}
		if (!context.isNarrowFlag()) {
			processContext.getFacts().put(BizFlowConstants.BIZ_FLOW_SWITCH_PASS_BU, false);
		}
		return createSuccessProcessResult();
	}
}
