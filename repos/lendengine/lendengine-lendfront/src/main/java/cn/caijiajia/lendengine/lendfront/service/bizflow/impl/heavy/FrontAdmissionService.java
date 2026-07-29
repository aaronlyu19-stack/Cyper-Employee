package cn.caijiajia.lendengine.lendfront.service.bizflow.impl.heavy;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.FundsPriorityGroup;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RiskControlRule;
import cn.caijiajia.lendengine.common.bo.LendRouteV2Bo;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.BizFlowNodeEnum;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.input.InputKeysService;
import cn.caijiajia.lendengine.lendfront.configuration.LFConfigs;
import cn.caijiajia.lendengine.lendfront.domain.FundInfo;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.impl.AbstractLendRouteBizFlowService;
import cn.caijiajia.lendengine.lendfront.util.LFExceptionUtils;
import com.google.common.collect.Lists;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 准入前置
 */
@Service(BizFlowConstants.H_FRONT_ADMISSION)
public class FrontAdmissionService extends AbstractLendRouteBizFlowService {

	Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private LFConfigs configs;

	@Autowired
	AdmissionInputService admissionInputService;

	@Autowired
	private InputKeysService inputKeysService;


	@Override
	public String getBizNodeName() {
		return BizFlowNodeEnum.H_FRONT_ADMISSION.getBeanCode() + "-" + BizFlowNodeEnum.H_FRONT_ADMISSION.getNodeDesc();
	}

	@Override
	public ProcessResult process(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		frontAdmission(processContext, context);
		return createSuccessProcessResult();
	}

	/**
	 * 准入前置
	 *
	 * @param processContext
	 * @param context
	 */
	private void frontAdmission(ProcessContext<LendRouteContext> processContext, LendRouteContext context) {
		FundInfo fundInfo = context.getFundInfo();
		Map<String, RiskControlRule> riskControlRuleMap = configs.getRiskControlRuleMap();
		if (CollectionUtils.isEmpty(riskControlRuleMap)) {
			throw LFExceptionUtils.newClientException(ErrorRspCode.GET_FUND_STRATEGY);
		}
		fundInfo.setSourceRiskControlRuleMap(riskControlRuleMap);
		Map<String, Object> facts = processContext.getFacts();
		//构建准入前置数据
		List<Map<String, Object>> bankParaList = new ArrayList<>();
		Map<String, FundsPriorityGroup> processBeginBank = fundInfo.getProcessBeginBank();
		Map<String, LendRule> lendRuleMap = context.getFundInfo().getSourceLendRuleMap();
		//轮询集合
		List<String> excludePollBank = excludePollBank(context.getLendRouteV2Bo());
		//准入前置过滤日志
		LinkedHashMap<String, List<String>> frontAdmissionLogMap = new LinkedHashMap<>();
		//设置熔断输入项
		setFundFuseInfo(context);
		processBeginBank.keySet().forEach(bankAsset ->
				buildAdmissionPara(context, bankParaList, processBeginBank, lendRuleMap, bankAsset, excludePollBank, frontAdmissionLogMap)
		);
		facts.put(BizFlowConstants.FACTS_ADMISSION_LIST, bankParaList);
		fundInfo.setFrontAdmissionLogMap(frontAdmissionLogMap);
		//le自产路由输入项
		buildAdmissionFacts(facts, context);
		// LE调用loan获取输入项
		admissionInputService.getRouteInputKeys(facts, context);
	}


	/**
	 * 准入前置过滤逻辑
	 *
	 * @param context
	 * @param bankListMap
	 * @param processBeginBank
	 * @param lendRuleMap
	 * @param bankAsset
	 * @param excludePollBank
	 * @param frontAdmissionLogMap
	 */
	private void buildAdmissionPara(LendRouteContext context,
	                                List<Map<String, Object>> bankListMap,
	                                Map<String, FundsPriorityGroup> processBeginBank,
	                                Map<String, LendRule> lendRuleMap,
	                                String bankAsset, List<String> excludePollBank,
	                                Map<String, List<String>> frontAdmissionLogMap
	) {
		RiskControlRule riskControlRule = configs.getRiskControlRuleMap().get(bankAsset);
		LendRule lendRule = lendRuleMap.get(bankAsset);

		if (!ObjectUtils.isEmpty(riskControlRule) && !ObjectUtils.isEmpty(lendRule)) {
			if (frontFilter(context, lendRule, excludePollBank, bankAsset, frontAdmissionLogMap)) {
				FundsPriorityGroup fundsPriorityGroup = processBeginBank.get(bankAsset);
				Map<String, Object> map = new HashMap<>();
				map.put(BizFlowConstants.FACTS_BANK, fundsPriorityGroup.getBankCode());
				map.put(BizFlowConstants.FACTS_BANK_CODE, fundsPriorityGroup.getBankCode());
				map.put(BizFlowConstants.FACTS_ASSET_ID, fundsPriorityGroup.getAssetId());
				map.put(BizFlowConstants.FACTS_BANK_ASSET, bankAsset);
				map.put(BizFlowConstants.FACTS_STRATEGY, riskControlRule.getStrategyKey());
				//放款成功率
				map.put(BizFlowConstants.FACTS_LOAN_SUCCESS_RATE, lendRule.getLoanSuccessRate());
				//放款时效
				map.put(BizFlowConstants.FACTS_LOAN_AGING, lendRule.getLendingAging());
				bankListMap.add(map);
			}
		} else {
			recordWarn(lendRule, context, bankAsset, riskControlRule);

		}
	}

	/**
	 * 准入前置过滤
	 *
	 * @param context
	 * @param lendRule
	 * @param excludePollBank
	 * @param bankAsset
	 * @return
	 */
	private boolean frontFilter(LendRouteContext context, LendRule lendRule, List excludePollBank, String bankAsset,
	                            Map<String, List<String>> frontAdmissionLogMap) {

		boolean isExcluded = isExcluded(context, lendRule, bankAsset, frontAdmissionLogMap);
		if (!isExcluded) {
			return false;
		}

		boolean isCanLendAmountLimit = isCanLendAmountLimit(context, lendRule, bankAsset, frontAdmissionLogMap);
		if (!isCanLendAmountLimit) {
			return false;
		}
		boolean isSupportPoll = isSupportPoll(context, excludePollBank, bankAsset, lendRule, frontAdmissionLogMap);
		if (!isSupportPoll) {
			return false;
		}
		boolean isCouponSupport = isCouponSupport(context, lendRule, bankAsset, frontAdmissionLogMap);
		if (!isCouponSupport) {
			return false;
		}

		boolean isFuse = isFuse(context, lendRule, bankAsset, frontAdmissionLogMap);
		if (!isFuse) {
			return false;
		}
		return true;
	}

	/**
	 * 是否熔断
	 * @param context
	 * @param lendRule
	 * @param bankAsset
	 * @param frontAdmissionLogMap
	 * true 等于熔断
	 */
	private boolean isFuse(LendRouteContext context, LendRule lendRule, String bankAsset, Map<String, List<String>> frontAdmissionLogMap) {
		if (MapUtils.isEmpty(context.getFundInfo().getFuseMap())) {
			logger.warn(ErrorRspCode.GET_FUND_FUSE_EMPTY_ERROR.getMsg());
			//忽略过滤效果
			return true;
		}
		Boolean isFuse;
		if(ObjectUtils.isEmpty(isFuse = context.getFundInfo().getFuseMap().get(bankAsset))){
			logger.warn("{}-{}",bankAsset,ErrorRspCode.GET_FUND_FUSE_ASSET_NOT_EXISTS.getMsg());
			//忽略过滤效果
			return true;
		}
		if (isFuse) {
			logFilterInfo(frontAdmissionLogMap, "熔断过滤", bankAsset + "-" + "熔断取值为 false");
		}
		return !isFuse;
	}

	/**
	 * 前端传入过滤
	 *
	 * @param context
	 * @param lendRule
	 * @param bankAsset
	 * @param frontAdmissionLogMap
	 * @return
	 */
	private boolean isExcluded(LendRouteContext context, LendRule lendRule, String bankAsset,
	                           Map<String, List<String>> frontAdmissionLogMap) {
		FundsPriorityGroup fundsPriorityGroup = context.getFundInfo().getProcessBeginBank().get(bankAsset);
		List<String> excludeList = context.getLendRouteV2Bo().getExcludeBanks();
		if (!CollectionUtils.isEmpty(excludeList) && excludeList.contains(fundsPriorityGroup.getBankCode())) {
			if (MapUtils.isNotEmpty(configs.getSpecialExclude())) {
				if (!ObjectUtils.isEmpty(fundsPriorityGroup)) {
					if (!CollectionUtils.isEmpty(configs.getSpecialExclude().get(fundsPriorityGroup.getBankCode()))) {
						if (configs.getSpecialExclude().get(fundsPriorityGroup.getBankCode()).contains(bankAsset)) {
							logFilterInfo(frontAdmissionLogMap, "前置排除过滤(指定过滤)", bankAsset);
							return false;
						}
					} else {
						if (context.getFundInfo().getProcessBankMap().get(fundsPriorityGroup.getBankCode()).contains(bankAsset)) {
							logFilterInfo(frontAdmissionLogMap, "前置排除过滤(全部过滤)", bankAsset);
							return false;
						}

					}
				}
			}
		}
		return true;
	}


	/**
	 * 优惠券是否支持
	 *
	 * @param context
	 * @param lendRule
	 * @param bankAsset
	 * @param frontAdmissionLogMap
	 * @return
	 */
	private boolean isCouponSupport(LendRouteContext context, LendRule lendRule, String bankAsset,
	                                Map<String, List<String>> frontAdmissionLogMap) {
		//如果没有用券
		String couponType = admissionInputService.getUseCouponType(context);
		if (StringUtils.isEmpty(couponType)) {
			return true;
		}

		String supportCoupons = lendRule.getCouponType();
		//如果当前资方什么券都不支持
		if (StringUtils.isEmpty(supportCoupons)) {
			logFilterInfo(frontAdmissionLogMap, "优惠券过滤", bankAsset + "-" + "优惠券配置为空");
			return false;
		}
		String[] couponTypes = supportCoupons.split(",");
		if (!Arrays.asList(couponTypes).contains(couponType)) {
			logFilterInfo(frontAdmissionLogMap, "优惠券过滤", bankAsset + "-" + "不支持优惠券类型" + couponType);
			return false;
		}
		return true;
	}


	/**
	 * 记录配置丢失日志
	 *
	 * @param lendRule
	 * @param context
	 * @param key
	 * @param riskControlRule
	 */
	private void recordWarn(LendRule lendRule, LendRouteContext context, String key, RiskControlRule riskControlRule) {
		if (ObjectUtils.isEmpty(lendRule)) {
			List<String> listWarnLendRule = Optional.ofNullable(context.getFundInfo().getWarnLendRule()).orElse(new ArrayList<>());
			if (CollectionUtils.isEmpty(listWarnLendRule)) {
				context.getFundInfo().setWarnLendRule(listWarnLendRule);
			}
			context.getFundInfo().getWarnLendRule().add(key);
		}
		if (ObjectUtils.isEmpty(riskControlRule)) {
			List<String> warnStrategyList = Optional.ofNullable(context.getFundInfo().getWarnStrategyList()).orElse(new ArrayList<>());
			if (CollectionUtils.isEmpty(warnStrategyList)) {
				context.getFundInfo().setWarnStrategyList(warnStrategyList);
			}
			context.getFundInfo().getWarnStrategyList().add(key);
		}
	}


	/**
	 * 借款金额是否支持
	 *
	 * @param
	 * @param lendRule
	 * @return
	 */
	private boolean isCanLendAmountLimit(LendRouteContext context, LendRule lendRule,
	                                     String bankAsset, Map<String, List<String>> frontAdmissionLogMap) {
		if (ObjectUtils.isEmpty(context.getLendRouteV2Bo().getLendAmount())) {
			return true;
		}
		Map<String, Integer> unitMap = configs.getLendAmountUnitMap();
		Integer unit = unitMap.get(lendRule.getBorrowingAmountLimit());
		if (ObjectUtils.isEmpty(unit)) {
			logFilterInfo(frontAdmissionLogMap, "金额颗粒度", bankAsset + "设置为空");
			return false;
		}
		boolean flag = context.getLendRouteV2Bo().getLendAmount() % unit == 0;
		if (!flag) {
			logFilterInfo(frontAdmissionLogMap, "金额颗粒度",
					bankAsset + ":" + lendRule.getBorrowingAmountLimit());
		}
		return flag;

	}

	private void logFilterInfo(Map<String, List<String>> frontAdmissionLogMap, String key, String value) {
		if (ObjectUtils.isEmpty(frontAdmissionLogMap.get(key))) {
			List<String> list = Lists.newArrayList();
			frontAdmissionLogMap.put(key, list);
		}
		frontAdmissionLogMap.get(key).add(value);
	}


	/**
	 * 轮询排序资方
	 *
	 * @param lendRouteV2Bo
	 * @return
	 */
	private List<String> excludePollBank(LendRouteV2Bo lendRouteV2Bo) {
		List<String> list = new ArrayList<>();
		if (!StringUtils.isEmpty(lendRouteV2Bo.getExcludePollBank())) {
			list = Stream.of(lendRouteV2Bo.getExcludePollBank().split(",")).collect(Collectors.toList());
		}
		return list;
	}

	/**
	 * 是否使用轮询
	 *
	 * @param excludeBanks
	 * @param bankAsset
	 * @return
	 */
	private boolean isSupportPoll(LendRouteContext context,
	                              List<String> excludeBanks,
	                              String bankAsset, LendRule lendRule,
	                              Map<String, List<String>> frontAdmissionLogMap) {
		if (StringUtils.equals(context.getLendRouteV2Bo().getLendRouteWay(), LendRouteWayEnum.POLL.name())) {
			if (!CollectionUtils.isEmpty(excludeBanks)) {
				if (excludeBanks.contains(bankAsset)) {
					logFilterInfo(frontAdmissionLogMap, "轮询过滤", bankAsset + "-" + "轮询过排除");
					return false;
				}

			}
			if (!lendRule.getSupportPolling()) {
				logFilterInfo(frontAdmissionLogMap, "轮询过滤", bankAsset + "-" + "不支持轮询");
				return false;
			}

		}
		return true;
	}


	/**
	 * 准入输入项 自取
	 *
	 * @param facts
	 */
	public void buildAdmissionFacts(Map<String, Object> facts, LendRouteContext context) {
		facts.put("businessType", context.getLendRouteV2Bo().getBizType());
		facts.put("hourOfDay", new DateTime().getHourOfDay());
		facts.put("lendSource", context.getLendRouteV2Bo().getLendSource());
		facts.put("weekDay", new DateTime().getDayOfWeek());
		facts.put("principle", context.getLendRouteV2Bo().getLendAmount());
		facts.put("iv", ParameterThreadLocal.getIv());
		facts.put("os", ParameterThreadLocal.getOs());
		facts.put("uid", context.getLendRouteV2Bo().getUid());
		//此处对应的魔方key是常规准入 轮询=true --> 对应常规准入false 生效
		facts.put("lendRouteWay", StringUtils.equals(context.getLendRouteV2Bo().getLendRouteWay(),
				LendRouteWayEnum.POLL.name()) ? true : false);
	}

	private void setFundFuseInfo(LendRouteContext context){
		try {
			Map<String,Boolean> mapFuse = inputKeysService.getFusingKeysByBankAndAssetId();
			context.getFundInfo().setFuseMap(mapFuse);
		} catch (Exception e) {
			logger.warn(ErrorRspCode.GET_FUND_FUSE_ERROR.getMsg(),e);
		}

	}


}
