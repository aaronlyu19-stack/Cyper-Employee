package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.heavy;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundconfig.common.util.CalculateLendingLevel;
import cn.caijiajia.fundconfig.common.util.LendingKey;
import cn.caijiajia.fundconfig.common.util.SupplyStateEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.FundsPriorityGroup;
import cn.caijiajia.lendengine.common.bo.LendRouteV2Bo;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendfront.domain.FundInfo;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.AbstractLendRouteBizFlowService;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 头寸过滤
 */
@Service(BizFlowConstants.H_TC_FILTER_FUND)
@Slf4j
public class TcFilterFundService extends AbstractLendRouteBizFlowService {
	@Autowired
	private CalculateLendingLevel calculateLendingLevel;

	@Override
	public String getBizNodeName() {
		return BizFlowNodeEnum.H_TC_FILTER_FUND.getBeanCode() + "-" + BizFlowNodeEnum.H_TC_FILTER_FUND.getNodeDesc();
	}

	@Override
	public ProcessResult process(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		findTcLimit(context);
		filterOutAmount(context);
		return createSuccessProcessResult();
	}

	/**
	 * 过滤掉无额度资方
	 *
	 * @param context
	 */
	private void filterOutAmount(LendRouteContext context) {
		FundInfo fundInfo = context.getFundInfo();
		//头寸使用情况
		Map<String, String> underBizTypeTcMap = fundInfo.getProcessTcResultMap();
		Map<String, FundsPriorityGroup> processFundsPriorityGroup = fundInfo.getProcessBeginBank();
		//过滤资方头寸+资方在排序列表中
		Map<String, FundsPriorityGroup> afterLimitAsset = processFundsPriorityGroup.keySet().stream()
				.filter(key -> underBizTypeTcMap.containsKey(key) && isCanLend(underBizTypeTcMap, key))
				.collect(Collectors.toMap(key -> key, processFundsPriorityGroup::get, (v1, v2) -> v2));
		if (MapUtils.isEmpty(afterLimitAsset)) {
			warn(context);
			throwErrorException(context, ErrorRspCode.ASSET_FILTER_LIMIT);
		}
		//头寸过滤后的资方
		fundInfo.setProcessAfterTcFilterBanks(afterLimitAsset);
	}

	private boolean isCanLend(Map<String, String> underBizTypeTcMap, String key) {
		return !(StringUtils.equals(underBizTypeTcMap.get(key), SupplyStateEnum.MORE_THAN_MAX.getState()) ||
				StringUtils.equals(underBizTypeTcMap.get(key), SupplyStateEnum.EQUAL_MAX.getState()) ||
				StringUtils.equals(underBizTypeTcMap.get(key), SupplyStateEnum.UNKNOW_STATE.getState()) ||
				StringUtils.equals(underBizTypeTcMap.get(key), SupplyStateEnum.UNUSABLE.getState())
		);
	}

	/**
	 * 获取资金组 资方额度使用情况
	 * 根据bizType维度
	 *
	 * @param context
	 */
	private void findTcLimit(LendRouteContext context) {
		FundInfo fundInfo = context.getFundInfo();
		//todo 资方新接口返回资方资金情况 需要要接口
		List<LendingKey> lendingKeys = new ArrayList<>();
		fundInfo.getProcessBeginBank().keySet().forEach(key -> {
			LendingKey lendingKey = new LendingKey();
			String[] bankAssertIds = key.split("-");
			lendingKey.setAssetId(bankAssertIds[1]);
			lendingKey.setBankcode(bankAssertIds[0]);
			lendingKey.setFinancialProducts(context.getLendRouteV2Bo().getBizType());
			lendingKeys.add(lendingKey);
		});
		//资方额度使用情况
		Map<String, Map<String, String>> sourceTcLimitMap = calculateLendingLevel.compareLevel(lendingKeys);
		if (MapUtils.isEmpty(sourceTcLimitMap.get(context.getLendRouteV2Bo().getBizType()))) {
			warn(context);
			throwErrorException(context, ErrorRspCode.NO_HIT_SORT_LIST.getCode(), "产品" + context.getLendRouteV2Bo().getBizType() + "头寸实时额度信息为空");
		}
		fundInfo.setProcessTcResultMap(sourceTcLimitMap.get(context.getLendRouteV2Bo().getBizType()));
		fundInfo.setSourceTcLimitMap(sourceTcLimitMap);
	}

	private void warn(LendRouteContext context) {
		logWarn(BizFlowConstants.WARN_TC_BIZ_KEY, () -> {
			Map<String, String> jsonMap = new HashMap<>();
			jsonMap.put("bizType", Optional.ofNullable(context.getLendRouteV2Bo()).map(LendRouteV2Bo::getBizType).orElse(null));
			jsonMap.put("warnType", "头寸为空");
			return jsonMap;
		});
	}


}

