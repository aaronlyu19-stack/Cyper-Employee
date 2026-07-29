package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.heavy;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.campaignloan.common.resp.CommonResp;
import cn.caijiajia.campaignloan.common.resp.LoanPlanResp;
import cn.caijiajia.campaignloan.feignclient.CampaignLoanFeignClient;
import cn.caijiajia.lendengine.common.bo.LendRouteV2Bo;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.resp.LendRouteV2Resp;
import cn.caijiajia.lendengine.lendfront.domain.CustomerStrategy;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.AbstractLendRouteBizFlowService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.Map;
import java.util.Optional;

/**
 * 营销配置客群策略
 */
@Service(BizFlowConstants.H_CUSTOMER_STRATEGY)
@Slf4j
public class CustomerStrategyService extends AbstractLendRouteBizFlowService {


	public static final int SUCCESS = 200;
	public static final int FAIL_WITHOUT_STRATEGY = 2001;
	public static final int FAIL_NO_LIMIT = 2002;
	public static final int FAIL_NO_CONFIG = 2003;


	@Autowired
	private CampaignLoanFeignClient planMatchFeignClient;

	@Override
	public String getBizNodeName() {
		return BizFlowNodeEnum.H_CUSTOMER_STRATEGY.getBeanCode() + "-" + BizFlowNodeEnum.H_CUSTOMER_STRATEGY.getNodeDesc();
	}

	@Override
	public ProcessResult process(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		getCustomerStrategy(processContext, context);
		return createSuccessProcessResult();
	}

	/**
	 * 获取客群策略
	 *
	 * @param processContext
	 * @param context
	 */
	public void getCustomerStrategy(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		LendRouteV2Bo lendRouteV2Bo = context.getLendRouteV2Bo();
		Map<String, Object> facts = processContext.getFacts();
		//获取营销策略
		CommonResp commonResp = planMatchFeignClient.getUserLoanPlan(lendRouteV2Bo.getUid(),
				Integer.valueOf(AssetTypeEnum.HEAVY.getAssetType()),
				null, context.getLendRouteV2Bo().getBizType());
		if (commonResp.getCode() == SUCCESS & !ObjectUtils.isEmpty(commonResp.getData())) {
			JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(commonResp.getData(), SerializerFeature.DisableCircularReferenceDetect));
			LoanPlanResp loanPlanResp = JSON.toJavaObject(jsonObject,LoanPlanResp.class);
			CustomerStrategy customerStrategy = Optional.ofNullable(context.getCustomerStrategy())
					.orElseGet(CustomerStrategy::new);
			customerStrategy.setSourceLoanPlanResp(loanPlanResp);
			context.setCustomerStrategy(customerStrategy);
		}
		else if (commonResp.getCode() == FAIL_NO_LIMIT) {
			JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(commonResp.getData(), SerializerFeature.DisableCircularReferenceDetect));
			LoanPlanResp loanPlanResp = JSON.toJavaObject(jsonObject,LoanPlanResp.class);
			LendRouteV2Resp lendRouteV2Resp = new LendRouteV2Resp();
			lendRouteV2Resp.setMinLend(loanPlanResp.getMinLoanAmount().intValue());
			context.setLendRouteResp(lendRouteV2Resp);
			throwErrorException(context, ErrorRspCode.USER_AMOUNT_UNDER_LIMIT);
		}
		else if(commonResp.getCode() == FAIL_NO_CONFIG){
			throwErrorException(context, ErrorRspCode.CUSTOMER_USER_NO_CONFIG);
		}
		else {
			CustomerStrategy strategy = new CustomerStrategy();
			context.setCustomerStrategy(strategy);
		}
	}


}
