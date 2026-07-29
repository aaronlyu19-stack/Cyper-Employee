package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.heavy;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundconfig.common.req.ProductConfigReq;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.FundsPriorityGroup;
import cn.caijiajia.lendengine.common.bo.LendRouteV2Bo;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendfront.configuration.LFConfigs;
import cn.caijiajia.lendengine.lendfront.domain.FundInfo;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.AbstractLendRouteBizFlowService;
import cn.caijiajia.lendengine.lendfront.util.LFExceptionUtils;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 获取资金配置
 */
@Service(BizFlowConstants.H_FUND_CONFIG)
@Slf4j
public class FundConfigService extends AbstractLendRouteBizFlowService {

	Logger logger = LoggerFactory.getLogger(FundConfigService.class);

	@Autowired
	private LFConfigs LFConfigs;

	@Override
	public String getBizNodeName() {
		return BizFlowNodeEnum.H_FUND_CONFIG.getBeanCode() + "-" + BizFlowNodeEnum.H_FUND_CONFIG.getNodeDesc();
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
		getFundConfig(processContext, context);
		parseParaFundConfig(context);
		return createSuccessProcessResult();
	}


	/**
	 * 获取资金数据
	 *
	 * @param processContext
	 * @param context
	 */
	private void getFundConfig(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		LendRouteV2Bo lendRouteV2Req = context.getLendRouteV2Bo();
		FundInfo fundInfo = Optional.ofNullable(context.getFundInfo()).orElseGet(() -> new FundInfo());
		//设置lendRule
		fundInfo.setSourceLendRuleMap(Optional.ofNullable(LFConfigs.getFundsLendRule())
				.orElseThrow(() -> LFExceptionUtils.newClientException(ErrorRspCode.FUNDS_CONFIG_INFO)));
		Map<String, ProductConfigReq> bankPrioryMap = LFConfigs.getBankPrioryMap();
		if (MapUtils.isEmpty(bankPrioryMap)) {
			throw LFExceptionUtils.newClientException(ErrorRspCode.BANK_SORT_NOT_EXISTS);
		}
		fundInfo.setSourcePrioryMap(bankPrioryMap);
		//todo 上线之后可以去掉 方便测试日志查询问题
		buildProcessPriority(fundInfo, bankPrioryMap);
		Map<String, List<FundsPriorityGroup>> priorityMap = getPriorityMap(bankPrioryMap);
		fundInfo.setProcessBankPriorityMap(priorityMap);
		fundInfo.setSourceAssetType(lendRouteV2Req.getAssetType());
		context.setFundInfo(fundInfo);
	}

	/**
	 * 转换数据 构建排序列表
	 *
	 * @param fundInfo
	 * @param bankPrioryMap
	 */
	private void buildProcessPriority(FundInfo fundInfo, Map<String, ProductConfigReq> bankPrioryMap) {
		Map<String, List<String>> prioryMap = bankPrioryMap.keySet().stream()
				.collect(Collectors.toMap(x -> x, x -> bankPrioryMap.get(x).getPriorityGroups().stream().map(s -> s.getBankCode() + "-" + s.getAssetId())
						.collect(Collectors.toList()), (v1, v2) -> v2));
		fundInfo.setProcessPrioryList(prioryMap);
	}

	/**
	 * 构建排序
	 *
	 * @param bankPrioryMap
	 * @return
	 */
	private Map<String, List<FundsPriorityGroup>> getPriorityMap(Map<String, ProductConfigReq> bankPrioryMap) {
		Map<String, List<FundsPriorityGroup>> priorityMap = new HashMap<>(256);
		bankPrioryMap.keySet().forEach(key -> {
			if (!ObjectUtils.isEmpty(bankPrioryMap.get(key)) &&
					!CollectionUtils.isEmpty(bankPrioryMap.get(key).getPriorityGroups()))
				//设置资方排序信息
				priorityMap.put(key, bankPrioryMap.get(key).getPriorityGroups());
		});
		return priorityMap;
	}


	/**
	 * 解析指定类型的资方
	 *
	 * @param context
	 */
	private void parseParaFundConfig(LendRouteContext context) {
		FundInfo fundInfo = context.getFundInfo();
		Set<FundsPriorityGroup> fundsPriorityGroupSet = fundInfo.getProcessBankPriorityMap().keySet().stream().filter(
				bizType_stage -> {
					try {
						String[] values = bizType_stage.split("-");
						if (ArrayUtils.isEmpty(values)) {
							logger.warn(context.getLendRouteV2Bo().getBizType() + "业务类型异常");
							return false;
						}
						return StringUtils.equals(values[0], context.getLendRouteV2Bo().getBizType());
					} catch (Exception e) {
						logger.warn("资方配置解析异常", e);
						return false;
					}

				}).flatMap(bizType_stage -> fundInfo.getProcessBankPriorityMap().get(bizType_stage).stream())
				.collect(Collectors.toSet());
		Map<String, FundsPriorityGroup> bankDict = fundsPriorityGroupSet.stream()
				.collect(Collectors.toMap(x -> x.getBankCode() + "-" + x.getAssetId(), x -> x, (v1, v2) -> v2));
		Map<String, List<String>> bankMap = fundsPriorityGroupSet.stream()
				.collect(Collectors.groupingBy(FundsPriorityGroup::getBankCode,
						Collectors.mapping(x->x.getBankCode()+"-" +x.getAssetId(),Collectors.toList())));
		fundInfo.setProcessBeginBank(bankDict);
		fundInfo.setProcessBankMap(bankMap);
	}
}
