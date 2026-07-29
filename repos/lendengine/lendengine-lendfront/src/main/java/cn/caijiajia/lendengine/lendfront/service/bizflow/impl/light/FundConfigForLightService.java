package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.light;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.lendengine.common.bo.LendRouteV2Bo;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendfront.configuration.LFConfigs;
import cn.caijiajia.lendengine.lendfront.domain.FundInfo;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.AbstractLendRouteBizFlowService;
import cn.caijiajia.lendengine.lendfront.util.LFExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

/**
 * 获取资金配置
 */
@Service(BizFlowConstants.L_FUND_CONFIG)
@Slf4j
public class FundConfigForLightService extends AbstractLendRouteBizFlowService {

	@Autowired
	private LFConfigs LFConfigs;

	@Override
	public String getBizNodeName() {
		return BizFlowNodeEnum.L_FUND_CONFIG.getBeanCode() + "-" + BizFlowNodeEnum.L_FUND_CONFIG.getNodeDesc();
	}

	/**
	 * 填充资方信息
	 *
	 * @param processContext
	 * @param context
	 * @return
	 */
	@Override
	public ProcessResult process(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		return createSuccessProcessResult();
	}

	@Override
	public void initContext(LendRouteContext context) {
		LendRouteV2Bo lendRouteV2Bo = context.getLendRouteV2Bo();

		//lendRule信息
		Optional<Map<String, LendRule>> optionalLendRuleMap = Optional.ofNullable(LFConfigs.getFundsLendRule());

		FundInfo fundInfo = Optional.ofNullable(context.getFundInfo()).orElseGet(FundInfo::new);

		fundInfo.setSourceLendRuleMap(optionalLendRuleMap.
				orElseThrow(() -> LFExceptionUtils.newClientException(ErrorRspCode.FUNDS_CONFIG_INFO)));

		//资产类型,轻重资产
		fundInfo.setSourceAssetType(lendRouteV2Bo.getAssetType());

		context.setFundInfo(fundInfo);

	}
}
