package cn.caijiajia.lendengine.lendfront.service.bizflow.impl;

import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.PeriodAmountMapping;
import cn.caijiajia.lendengine.common.bo.PeriodBo;
import cn.caijiajia.lendengine.common.bo.RepayTypeBo;
import cn.caijiajia.lendengine.common.bo.StageBoV2;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import cn.caijiajia.lendengine.lendfront.constants.LFConstants;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author caochen
 */
public abstract class AbstractLendRouteBizService extends AbstractLendRouteBizFlowService {

	/**
	 * 获取资金配置的lendRule对象
	 *
	 * @param context
	 * @param bankKey
	 * @return
	 */
	protected LendRule getLendRule(LendRouteContext context, String bankKey) {
		Map<String, LendRule> lendRuleMap = context.getFundInfo().getSourceLendRuleMap();
		return lendRuleMap.get(bankKey);
	}

	/**
	 * 借款金额是否支持
	 *
	 * @param context
	 * @param periodBo
	 * @param bankAsset
	 * @return
	 */
	protected boolean isCanLend(LendRouteContext context, PeriodBo periodBo,
	                            String bankAsset,
	                            LinkedHashMap<String, Object> logMap) {
		PeriodAmountMapping fundBo = getBankLimitConfiguration(context, bankAsset, periodBo.getPeriodCode());
		try {
			if (ObjectUtils.isEmpty(fundBo)) {
				logMap.put(bankAsset, "未找到资方配置");
				return false;
			}
			Integer fundMin = fundBo.getMinAmt().intValue() * LFConstants.MULTIPLE_BAI;
			Integer fundMax = fundBo.getMaxAmt().intValue() * LFConstants.MULTIPLE_BAI;
			Integer minAmt = Math.max(fundMin, periodBo.getLoanAmountLimitMin());
			Integer maxAmt = Math.min(fundMax, periodBo.getLoanAmountLimitMax());
			Integer lendAmount = context.getFundInfo().getLendAmount();
			boolean flag = !(lendAmount > maxAmt || lendAmount < minAmt);
			if (!flag) {
				LinkedHashMap map = new LinkedHashMap();
				map.put("客群", periodBo.getLoanAmountLimitMin() + "-" + periodBo.getLoanAmountLimitMax());
				map.put("资方", fundMin + "-" + fundMax);
				logMap.put("借款金额过滤", map);
			}
			return flag;
		} catch (Exception e) {
			logMap.put("借款金额异常", e.getMessage());
			return false;
		}
	}

	/**
	 * 获取资金配置的额度信息
	 */
	protected PeriodAmountMapping getBankLimitConfiguration(LendRouteContext context, String bankAsset, Integer stage) {
		LendRule lendRule = getLendRule(context, bankAsset);
		if (CollectionUtils.isEmpty(lendRule.getPeriodAmountMapping())) {
			return null;
		}
		Optional<PeriodAmountMapping> optionalPeriodAmountMapping = lendRule.getPeriodAmountMapping().stream()
				.filter(periodAmountMapping -> periodAmountMapping.getPeriod().equals(stage))
				.findFirst();
		return optionalPeriodAmountMapping.orElse(null);
	}

	/**
	 * 区分主选备选方案
	 *
	 * @return
	 */
	protected LinkedHashMap<Integer, List<PeriodBo>> distinguishMap(Integer stage, List<PeriodBo> periodBoList) {
		LinkedHashMap<Integer, List<PeriodBo>> linkedHashMap = new LinkedHashMap<>();
		if (!ObjectUtils.isEmpty(stage)) {
			periodBoList.stream()
					.filter(periodResp -> periodResp.getPeriodCode() == stage)
					.sorted(Comparator.comparing(PeriodBo::getPriority))
					.forEach(periodResp -> putPeriodInMap(linkedHashMap, periodResp));
		} else {
			periodBoList.stream()
					.sorted(Comparator.comparing(PeriodBo::getPriority))
					.forEach(periodResp -> putPeriodInMap(linkedHashMap, periodResp));
		}
		return linkedHashMap;
	}

	/**
	 * @param linkedHashMap
	 * @param periodBo
	 */
	private void putPeriodInMap(LinkedHashMap<Integer, List<PeriodBo>> linkedHashMap, PeriodBo periodBo) {
		//推荐方案
		Integer key = periodBo.getPattern();
		if (!linkedHashMap.containsKey(key)) {
			List<PeriodBo> list = new ArrayList<>();
			list.add(periodBo);
			linkedHashMap.put(key, list);
		}
		linkedHashMap.get(key).add(periodBo);
	}

	/**
	 * 还款方式是否支持
	 *
	 * @return
	 */
	protected boolean isRepayTypeCanSupport(LendRule lendRule, String repayType) {
		//只是校验随借随还
		boolean flag = true;
		//如果是随借随还 需要校验
		if (RepaymentEnum.isRepayAny(repayType)) {
			flag = Optional.ofNullable(lendRule.getSupportLoanAndPay()).orElse(false);
		}
		return flag;

	}


	/**
	 * 构建logMap
	 *
	 * @param context
	 * @param repayType
	 * @param stage
	 */
	protected LinkedHashMap<String, Object> buildLogMap(LendRouteContext context, String repayType, Integer stage, String narrowType) {
		String repay_stage = narrowType + "-" + repayType + "-" + stage;
		LinkedHashMap<String, LinkedHashMap<String, Object>> logMap = context.getFundInfo().getFilterLogicLog();
		if (org.springframework.util.CollectionUtils.isEmpty(logMap)) {
			logMap = new LinkedHashMap<>();
			context.getFundInfo().setFilterLogicLog(logMap);
		}
		LinkedHashMap<String, Object> detailMap = logMap.get(repay_stage);
		if (org.springframework.util.CollectionUtils.isEmpty(detailMap)) {
			detailMap = new LinkedHashMap<>();
			logMap.put(repay_stage, detailMap);
		}
		return detailMap;
	}

	/**
	 * 准入过滤
	 *
	 * @param context
	 * @param bankAsset
	 * @return
	 */
	protected boolean isAfterAdmission(LendRouteContext context, String bankAsset) {
		return context.getFundInfo().getProcessAfterAdmissionBanks()
				.keySet().contains(bankAsset);

	}



	protected void setBank(LendRouteContext context) {
		//最终排序
		List<String> finalAssetBanList = context.getFundInfo().getProcessSortFinal();
		if (!org.apache.commons.collections.CollectionUtils.isEmpty(finalAssetBanList)) {
			String[] bankAsset = finalAssetBanList.get(0).split("-");
			context.getLendRouteResp().setAssetBank(bankAsset[0]);
			context.getLendRouteResp().setAssetProductId(bankAsset[1]);
		} else {
			context.getLendRouteResp().setAssetBank(null);
			context.getLendRouteResp().setAssetProductId(null);
		}
	}

	protected void putStage(LendRouteContext context,
	                      StageBoV2 stageBoV2,
	                      LinkedHashMap<Integer, StageBoV2> map,
	                      LinkedHashSet<Integer> stageSet) {
		if (context.isNarrowFlag()) {
			if (context.getLendRouteV2Bo().getLendAmount() > stageBoV2.getMax()
					|| context.getLendRouteV2Bo().getLendAmount() < stageBoV2.getMin()) {
				return;
			}
		}
		if (ObjectUtils.isEmpty(map.get(stageBoV2.getStage()))) {
			map.put(stageBoV2.getStage(), stageBoV2);
		}
		StageBoV2 inStage = map.get(stageBoV2.getStage());
		inStage.setMin(Math.min(inStage.getMin(), stageBoV2.getMin()));
		inStage.setMax(Math.max(inStage.getMax(), stageBoV2.getMax()));
		stageSet.add(inStage.getStage());


	}


	protected void putRepayType(RepayTypeBo repayTypeBo, LinkedHashMap<String, RepayTypeBo> map) {
		if (ObjectUtils.isEmpty(map.get(repayTypeBo.getRepayTypCode()))) {
			map.put(repayTypeBo.getRepayTypCode(), repayTypeBo);
		}

	}


	/**
	 * 通过还款方式设置返回值
	 *
	 * @param context
	 * @param repayTypeBos
	 */
	protected void setCoreReturnByRepay(LendRouteContext context, List<RepayTypeBo> repayTypeBos) {
		LinkedHashMap<Integer, StageBoV2> stageBoV2Map = new LinkedHashMap<>();
		List<RepayTypeBo> repayTypeBoList = Lists.newArrayList();
		boolean repayFlag = false;
		boolean stageFlag = false;
		Integer lendAmountMax = null;
		Integer lendAmountMin = null;
		for (RepayTypeBo repayTypeBo : repayTypeBos) {
			if (org.apache.commons.collections.CollectionUtils.isNotEmpty(repayTypeBo.getStageBoV2List())) {
				if (context.isNarrowFlag()) {
					if (StringUtils.equals(repayTypeBo.getRepayTypCode(), context.getFundInfo().getCurRepayType())) {
						repayTypeBo.setDefaultRepay(true);
					}
				} else {
					if (!repayFlag) {
						repayFlag = true;
						repayTypeBo.setDefaultRepay(true);
					}
				}
				for (StageBoV2 stageBoV2 : repayTypeBo.getStageBoV2List()) {
					StageBoV2 stageBo = stageBoV2Map.get(stageBoV2.getStage());
					if (ObjectUtils.isEmpty(stageBo)) {
						stageBo = stageBoV2;
						stageBoV2Map.put(stageBoV2.getStage(), stageBo);
					}
					stageBo.setEnable(true);
					if (context.isNarrowFlag()) {
						if (stageBo.getStage().equals(context.getFundInfo().getStage()) ) {
							stageBo.setDefaultStage(true);
						}
					} else {
						if (!stageFlag) {
							stageFlag = true;
							stageBo.setDefaultStage(true);
						}
					}
					if (ObjectUtils.isEmpty(lendAmountMax)) {
						lendAmountMax = stageBoV2.getMax();
					}
					if (ObjectUtils.isEmpty(lendAmountMin)) {
						lendAmountMin = stageBoV2.getMin();
					}
					lendAmountMax = Math.max(lendAmountMax, stageBoV2.getMax());
					lendAmountMin = Math.min(lendAmountMin, stageBoV2.getMin());
					stageBo.setMax(Math.max(stageBo.getMax(), stageBoV2.getMax()));
					stageBo.setMin(Math.min(stageBo.getMin(), stageBoV2.getMin()));
				}
				repayTypeBo.setEnable(true);
				repayTypeBo.setStageBoV2List(null);
			}
			repayTypeBoList.add(repayTypeBo);
		}
		context.getLendRouteResp().setRepayTypList(repayTypeBoList);
		if (org.apache.commons.collections.CollectionUtils.isEmpty(stageBoV2Map.values())) {
			throwErrorException(context, ErrorRspCode.NO_RETAIN_STAGE_ERROR);
		}
		context.getLendRouteResp().setStageList(stageBoV2Map.values().stream()
				.sorted(Comparator.comparing(StageBoV2::getStage)).collect(Collectors.toList()));
		context.getLendRouteResp().setMaxLend(lendAmountMax);
		context.getLendRouteResp().setMinLend(lendAmountMin);
	}



}
