package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.heavy;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.client.delegator.FeatureQueryServiceDelegator;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum;
import cn.caijiajia.lendengine.common.constant.MagicQueryConstants;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.AbstractLendRouteBizFlowService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;

@Service(BizFlowConstants.H_BU_STRATEGY)
@Slf4j
public class BuStrategyService extends AbstractLendRouteBizFlowService {

	@Autowired
	private FeatureQueryServiceDelegator featureQueryServiceDelegator;

	@Override
	public String getBizNodeName() {
		return BizFlowNodeEnum.H_BU_STRATEGY.getBeanCode() + "-" + BizFlowNodeEnum.H_BU_STRATEGY.getNodeDesc();
	}

	@Override
	public ProcessResult process(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		String key = getCustomerStrategyKey(context);
		context.getCustomerStrategy().setStrategyKey(key);
		List<String> processHitList = context.getFundInfo().getProcessHitList();
		Map<String, Object> facts = Optional.ofNullable(processContext.getFacts()).orElse(new HashMap<>());
		//如果有策略key 一定有排序结果
		if (StringUtils.isEmpty(key)) {
			facts.put(BizFlowConstants.BIZ_FLOW_SWITCH_PASS_BU, false);
			if (!CollectionUtils.isEmpty(processHitList)) {
				context.getFundInfo().setProcessSortAfterBu(processHitList);
			}
		} else {
			facts.put(BizFlowConstants.BIZ_FLOW_SWITCH_PASS_BU, true);
			if (context.isNarrowFlag()) {
				facts.put(BizFlowConstants.FACTS_UID, context.getLendRouteV2Bo().getUid());
				facts.put(BizFlowConstants.FACTS_STRATEGY, key);
				List<Map<String, String>> bankAssetList = buildStrategyPara(processHitList);
				facts.put(BizFlowConstants.FACTS_BANK_ASSET_LIST, bankAssetList);
			}
		}
		return createSuccessProcessResult();
	}

	/**
	 * 构建入参
	 *
	 * @param processHitList
	 * @return
	 */
	private List<Map<String, String>> buildStrategyPara(List<String> processHitList) {
		List<Map<String, String>> bankAssetList = new ArrayList<>();
		processHitList.stream().forEach(x -> {
			Map<String, String> bankMap = new HashMap<>();
			String[] bankAsset = x.split("-");
			bankMap.put(BizFlowConstants.FACTS_BANK, bankAsset[0]);
			bankMap.put(BizFlowConstants.FACTS_BANK_CODE, bankAsset[0]);
			bankMap.put(BizFlowConstants.FACTS_ASSET_ID, bankAsset[1]);
			bankMap.put(BizFlowConstants.FACTS_BANK_ASSET, x);
			bankAssetList.add(bankMap);
		});
		return bankAssetList;
	}


	/**
	 * 获取客群bu魔方策略key
	 */
	private String getCustomerStrategyKey(LendRouteContext context) {
		String uid = context.getLendRouteV2Bo().getUid();
		Map<String, Object> map = new HashMap<>();
		map.put("uid", uid);
		JSONObject jsonObject = featureQueryServiceDelegator.getFeatureValue(uid, MagicQueryConstants.MAGIC_QUERY_FLOW_CUSTOMER_STRATEGY, map);
		if (jsonObject == null) {
			return null;
		}
		return jsonObject.getString(MagicQueryConstants.DATA_KEY);
	}
}
