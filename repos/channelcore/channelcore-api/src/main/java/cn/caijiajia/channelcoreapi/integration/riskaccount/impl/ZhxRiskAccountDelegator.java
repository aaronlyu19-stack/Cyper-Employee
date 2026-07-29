package cn.caijiajia.channelcoreapi.integration.riskaccount.impl;

import java.util.List;
import java.util.stream.Collectors;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.RiskAccountMapping;
import cn.caijiajia.channelcoreapi.domain.riskaccount.LimitRecoverBO;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.riskaccountengine.common.req.UpdateAvailableReq;
import cn.caijiajia.riskaccountengine.common.req.standard.GetLimitsByNodeCodeReq;
import cn.caijiajia.riskaccountengine.common.resp.standard.GetLimitV2Resp;
import cn.caijiajia.riskaccountengine.feignclient.LimitFeignClient;
import cn.caijiajia.riskaccountengine.sdk.NodeCodeUtil;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import cn.caijiajia.channelcoreapi.constants.ApiProductCdEnum;
import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.caijiajia.channelcoreapi.integration.BaseZhxDelegator;
import cn.caijiajia.channelcoreapi.integration.riskaccount.IRiskAccountDelegator;

@Component
public class ZhxRiskAccountDelegator extends BaseZhxDelegator implements IRiskAccountDelegator{
	@Autowired
	private NodeCodeUtil nodeCodeUtil;
	@Autowired
	private LimitFeignClient limitFeignClient;

	@Override
	public List<RiskAccountLimitBO> listLimitsV1(String uid, String channel) {
		String heavyNodeCode = nodeCodeUtil.getHeavyNodeCode(ApiProductCdEnum.API_CREDIT_GUARANTEE.name(), channel);
		ValidateUtil.checkArgument(StringUtils.isNotBlank(heavyNodeCode), ResponseEnum.PARAM_ERROR, "查询额度节点产品码非空");
		GetLimitsByNodeCodeReq getLimitsByNodeCodeReq = getGetLimitsByNodeCodeReq(uid, Lists.newArrayList(heavyNodeCode));
		List<GetLimitV2Resp> getLimitV2Resp = limitFeignClient.listLimitsNodeCodes(getLimitsByNodeCodeReq);
        return convertRiskAccountLimitBO(getLimitV2Resp);
	}

	private List<RiskAccountLimitBO> convertRiskAccountLimitBO(List<GetLimitV2Resp> getLimitV2Resp) {
		if (CollectionUtils.isEmpty(getLimitV2Resp)) {
			return Lists.newArrayList();
		}
		return getLimitV2Resp.stream().map(RiskAccountMapping.INSTANCE::convertZHXAccountLimitBO).collect(Collectors.toList());
	}



	public GetLimitsByNodeCodeReq getGetLimitsByNodeCodeReq(String uid, List<String> nodeList) {
		GetLimitsByNodeCodeReq getLimitsByNodeCodeReq = new GetLimitsByNodeCodeReq();
		getLimitsByNodeCodeReq.setUid(uid);
		getLimitsByNodeCodeReq.setNodeCodes(nodeList);
		return getLimitsByNodeCodeReq;
	}
	@Override
	public List<RiskAccountBlockCodeBO> queryBlockCodes(String uid) {
		// zhx环境下没有管制码
		return null;
	}

	@Override
	public void limitRecover(LimitRecoverBO limitRecoverBO) {
		ParameterThreadLocal.setRequestChannel(limitRecoverBO.getChannel());
		final UpdateAvailableReq updateAvailableReq = RiskAccountMapping.INSTANCE.convertLimitRecover(limitRecoverBO);
		limitFeignClient.repay(updateAvailableReq);
	}

	@Override
	protected String callError() {
		return CallError.CALL_RISK_ACCOUNT_ERROR.getMsg();
	}
}
