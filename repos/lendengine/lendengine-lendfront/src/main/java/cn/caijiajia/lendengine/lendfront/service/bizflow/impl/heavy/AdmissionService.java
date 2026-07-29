package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.heavy;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.FundsPriorityGroup;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.PeriodAmountMapping;
import cn.caijiajia.lendengine.common.bo.LendRouteV2Bo;
import cn.caijiajia.lendengine.common.bo.RepayTypeBo;
import cn.caijiajia.lendengine.common.bo.StageBoV2;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import cn.caijiajia.lendengine.lendfront.constants.LFConstants;
import cn.caijiajia.lendengine.lendfront.domain.FundInfo;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.AbstractLendRouteBizFlowService;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 接准入结果
 */
@Service(BizFlowConstants.H_ADMISSION)
public class AdmissionService extends AbstractLendRouteBizFlowService {
	Logger logger = LoggerFactory.getLogger(AdmissionService.class);

	@Override
	public String getBizNodeName() {
		return BizFlowNodeEnum.H_ADMISSION.getBeanCode() + "-" + BizFlowNodeEnum.H_ADMISSION.getNodeDesc();
	}

	@Override
	public ProcessResult process(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		getAdmissionFormSubProcess(processContext, context);
		setAdmissionAsset(context);
		parseAdmission(context);
		return createSuccessProcessResult();
	}

	/**
	 * 将准入返回信息设置到context
	 */
	private void getAdmissionFormSubProcess(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		FundInfo fundInfo = context.getFundInfo();
		if (ObjectUtils.isEmpty(processContext.getFacts().get(BizFlowConstants.FACTS_ADMISSION_RESULT))) {
			warn(context);
			throwErrorException(context, ErrorRspCode.ADMISSION_RESULT_EMPTY);
		}
		List<Map<String, Object>> resultList = (List<Map<String, Object>>) processContext.getFacts().get(BizFlowConstants.FACTS_ADMISSION_RESULT);
		if (CollectionUtils.isEmpty(resultList)) {
			warn(context);
			throwErrorException(context, ErrorRspCode.ADMISSION_RESULT_EMPTY);
		}
		List listPassAdmission = resultList.stream().
				map(x -> ((Map<String,Object>) x.get(BizFlowConstants.FACTS_RISK_DEAD_KEY))
						.get(BizFlowConstants.FACTS_BANK_ASSET)).collect(Collectors.toList());
		fundInfo.setProcessAfterAdmission(listPassAdmission);
	}

	private void warn(LendRouteContext context) {
		logWarn(BizFlowConstants.WARN_AD_BIZ_KEY, () -> {
			Map<String, String> jsonMap = new HashMap<>();
			jsonMap.put("bizType", Optional.ofNullable(context.getLendRouteV2Bo()).map(LendRouteV2Bo::getBizType).orElse(null));
			jsonMap.put("warnType", "准入为空");
			return jsonMap;
		});
	}


	/**
	 * 承接准入结果
	 * 准入的入参过滤集合来自过滤后头寸的结果
	 *
	 * @param context
	 */
	private void setAdmissionAsset(LendRouteContext context) {

		FundInfo fundInfo = context.getFundInfo();
		//经过头寸的资方
		Map<String, FundsPriorityGroup> processAfterTcFilterBanks = fundInfo.getProcessAfterTcFilterBanks();
		//经过准入后的资方
		List<String> afterAdmissionList = fundInfo.getProcessAfterAdmission();
		//将经过准入的数据再次过滤
		//这里排除轮询过的资方
		List<String> withOutLendRules = new ArrayList<>();
		Set<String> keySet = context.getFundInfo().getSourceLendRuleMap().keySet();

		Map<String, FundsPriorityGroup> afterAdmissionMap = processAfterTcFilterBanks.keySet().stream()
				.filter(key -> afterAdmissionList.contains(key)
						&& validateLendRule(withOutLendRules, key, keySet))
				.collect(Collectors.toMap(key -> key, processAfterTcFilterBanks::get, (v1, v2) -> v2));

		if (CollectionUtils.isEmpty(afterAdmissionMap)) {
			warn(context);
			throwErrorException(context, ErrorRspCode.NO_ADMISSION_BANK_EXITS);
		}
		//头寸过滤后的资方
		fundInfo.setProcessAfterAdmissionBanks(afterAdmissionMap);
	}

	/**
	 * 资方信息构造
	 *
	 * @param context 上下文
	 */
	private void parseAdmission(LendRouteContext context) {
		FundInfo fundInfo = context.getFundInfo();
		Set<Integer> fundMinLendAmount = new HashSet<>(256);
		Set<Integer> fundMaxLendAmount = new HashSet<>(256);
		LinkedHashSet<StageBoV2> fundStages = new LinkedHashSet<>(16);
		List<RepayTypeBo> fundRepayTypes = new ArrayList<>(64);
		//todo 这里要改成conf plus 备注
		RepayTypeBo planRepayBo = new RepayTypeBo();
		planRepayBo.setRepayTypCode(RepaymentEnum.PLAN_REPAY.name());
		planRepayBo.setRepayTypName(RepaymentEnum.PLAN_REPAY.getCaption());
		planRepayBo.setStageBoV2List(new ArrayList<>());
		RepayTypeBo anyRepayBo = new RepayTypeBo();
		anyRepayBo.setRepayTypCode(RepaymentEnum.ANY_REPAY.name());
		anyRepayBo.setRepayTypName(RepaymentEnum.ANY_REPAY.getCaption());
		anyRepayBo.setStageBoV2List(new ArrayList<>());

		fundRepayTypes.add(planRepayBo);
		fundRepayTypes.add(anyRepayBo);

		fundInfo.getProcessAfterAdmissionBanks().keySet().stream().forEach(key -> {
			LendRule lendRule = context.getFundInfo().getSourceLendRuleMap().get(key);
			if (ObjectUtils.isEmpty(lendRule)) {
				//throw LFExceptionUtils.newClientException(ErrorRspCode.LEND_RULE_BANK_NOT_EXITS, key);
			} else {
				lendRule.getPeriodAmountMapping().forEach(period -> {
					if (!ObjectUtils.isEmpty(period.getMinAmt())) {
						fundMinLendAmount.add(period.getMinAmt().intValue() * LFConstants.MULTIPLE_BAI);
					}
					if (!ObjectUtils.isEmpty(period.getMaxAmt())) {
						fundMaxLendAmount.add(period.getMaxAmt().intValue() * LFConstants.MULTIPLE_BAI);
					}
				});
				List<StageBoV2> stageList = lendRule.getPeriodAmountMapping().stream()
						.filter(period -> filterBySortBank(key, period, context))
						.map(this::transToStageV2).collect(Collectors.toList());
				planRepayBo.getStageBoV2List().addAll(stageList);
				if (Optional.ofNullable(lendRule.getSupportLoanAndPay()).orElse(Boolean.FALSE)) {
					anyRepayBo.getStageBoV2List().addAll(stageList);
				}
				fundStages.addAll(stageList);
			}
		});
		if (!CollectionUtils.isEmpty(fundMaxLendAmount)) {
			fundInfo.setAssetMaxLendLimit(fundMaxLendAmount.stream().max(Integer::compareTo).get());
		}
		if (!CollectionUtils.isEmpty(fundMinLendAmount)) {
			fundInfo.setAssetMinLendLimit(fundMinLendAmount.stream().min(Integer::compareTo).get());
		}
		fundInfo.setAssetRepayTypes(new ArrayList<>(fundRepayTypes));
		fundInfo.setAssetStages(new ArrayList<>(fundStages));

	}


	/**
	 * 有种情况 举例资方支持3期 但是3期不配置在资方初始排序列表中
	 * 	 * 那么这个资方的3期不应该出现在期数列表中
	 * @param key 资方
	 * @param period 资方期数信息
	 * @param context 上下文
	 * @return
	 */
	private boolean filterBySortBank(String key,PeriodAmountMapping period,LendRouteContext context){
		Map<String,List<String>> processPrioryList = context.getFundInfo().getProcessPrioryList();
		Map<String, List<String>> logStageFilter = context.getFundInfo().getLogStageFilter();
		if (MapUtils.isEmpty(logStageFilter)) {
			logStageFilter = new HashMap<>(64);
			context.getFundInfo().setLogStageFilter(logStageFilter);
		}
		String bizTypeCode  = context.getLendRouteV2Bo().getBizType();
		//原始资方池不会为空 除非配置
		if(MapUtils.isNotEmpty(processPrioryList)){
			String sortKey = bizTypeCode + "-" + period.getPeriod();
			List<String> bankList = processPrioryList.get(sortKey);
			List<String> logList = logStageFilter.get(sortKey);

			if (CollectionUtils.isEmpty(logList)) {
				logList = new ArrayList<>();
				logStageFilter.put(sortKey, logList);
			}

			if (org.apache.commons.collections.CollectionUtils.isEmpty(bankList)){
				logList.add("资方排序列表" + sortKey + "为空");
				return false;
			}
			if (!bankList.contains(key)) {
				logList.add("资方排序列表"+sortKey+"不包含资方"+key);
				return false;
			}
		}
		return true;

	}

	/**
	 * 转bo
	 *
	 * @param period 借款金额
	 * @return
	 */
	private StageBoV2 transToStageV2(PeriodAmountMapping period) {
		StageBoV2 stageBoV2 = new StageBoV2();
		stageBoV2.setStage(period.getPeriod());
		stageBoV2.setMin(period.getMinAmt().intValue() * LFConstants.MULTIPLE_BAI);
		stageBoV2.setMax(period.getMaxAmt().intValue() * LFConstants.MULTIPLE_BAI);
		return stageBoV2;
	}


	/**
	 * 校验LendRule
	 *
	 * @param withOutLendRules
	 * @param key
	 * @param
	 * @return
	 */
	private boolean validateLendRule(List<String> withOutLendRules, String key, Set<String> keySet) {
		if (keySet.contains(key)) {
			return true;
		}
		withOutLendRules.add(key);
		return false;
	}

}
