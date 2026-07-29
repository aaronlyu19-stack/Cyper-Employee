package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.light;

import cn.caijiajia.accountbalance.common.util.BusinessTypeBindUtil;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.LendRouteV2Bo;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum;
import cn.caijiajia.lendengine.lendfront.configuration.LFConfigs;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.AbstractLendRouteBizFlowService;
import cn.caijiajia.riskaccountengine.common.req.NotifySyncLightAssetsLimitsReq;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

/**
 * 同步请资产额度
 */
@Service(BizFlowConstants.L_SYNC_LIGHT_AVAILABLE_LIMIT)
@Slf4j
public class SyncLightAvailableLimitService extends AbstractLendRouteBizFlowService {


	@Autowired
	private LFConfigs lfConfigs;

	@Autowired
	private BankGatewayProxyService bankGatewayProxyService;

	@Autowired
	private CreditAccountFeignClient creditAccountFeignClient;

	@Autowired
	@Qualifier("asyncThreadPoolTaskExecutor")
	private ThreadPoolTaskExecutor threadPoolTaskExecutor;

	@Autowired
	private BusinessTypeBindUtil businessTypeBindUtil;

	@Override
	public String getBizNodeName() {
		return BizFlowNodeEnum.L_SYNC_LIGHT_AVAILABLE_LIMIT.getBeanCode() + "-" + BizFlowNodeEnum.L_SYNC_LIGHT_AVAILABLE_LIMIT.getNodeDesc();
	}

	@Override
	public ProcessResult process(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {

		LendRouteV2Bo lendRouteV2Bo = context.getLendRouteV2Bo();

		boolean syncLightLimitFlag = !Strings.isNullOrEmpty(lendRouteV2Bo.getBank()) && !Strings.isNullOrEmpty(lendRouteV2Bo.getAssetId());
		if (lfConfigs.getSyncLightAssetLimit() == null || lfConfigs.getSyncLightAssetLimit() == 0 || !syncLightLimitFlag) {
			return createSuccessProcessResult();
		}

		threadPoolTaskExecutor.execute(() -> {
			// 查询docking轻资产额度
			try {
				creditAccountFeignClient.notifySyncLightAssetsLimits(NotifySyncLightAssetsLimitsReq
						.builder().uid(lendRouteV2Bo.getUid())
						.bank(lendRouteV2Bo.getBank())
						.assetId(lendRouteV2Bo.getAssetId())
						.isSync(Boolean.TRUE)
						.build());
			} catch (Exception e) {
				log.warn("uid {} query bankGateway credit info error.", lendRouteV2Bo.getUid(), e);
			}
		});


		return createSuccessProcessResult();
	}



}
