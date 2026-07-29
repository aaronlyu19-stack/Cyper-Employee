package cn.caijiajia.lendengine.lendfront.service.bizflow.impl;

import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.lendengine.common.bo.LendRouteV2Bo;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.common.req.LendRouteV2Req;
import cn.caijiajia.lendengine.common.resp.LendRouteV2Resp;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FunctionService;
import cn.caijiajia.lendengine.lendfront.configuration.LFConfigs;
import cn.caijiajia.lendengine.lendfront.constants.LFConstants;
import cn.caijiajia.lendengine.lendfront.domain.CustomerStrategy;
import cn.caijiajia.lendengine.lendfront.domain.FundInfo;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.service.bizflow.LFunctionService;
import cn.caijiajia.lendengine.lendfront.service.bizflow.LendRouteService;
import cn.caijiajia.lendengine.lendfront.service.log.LendRouteServiceLogService;
import cn.caijiajia.lendengine.lendfront.util.BizFLowUtils;
import cn.caijiajia.lendengine.lendfront.util.LFRespUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.StringUtils;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Service("lendRouteV2Service")
@Slf4j
public class LendRouteServiceImpl implements LendRouteService {

	Logger logger = LoggerFactory.getLogger(LendRouteServiceImpl.class);

	@Autowired
	BizFlowStatelessClient bizFlowStatelessClient;

	@Autowired
	LFunctionService lFunctionService;

	@Autowired
	LendRouteServiceLogService lendRouteServiceLogService;

	@Autowired
	LFConfigs configs;

	@Autowired
	private FunctionService functionService;

	/**
	 * 路由req入口
	 *
	 * @param lendRouteV2Req
	 * @return
	 */
	@Override
	public LendRouteV2Resp lendRoute(LendRouteV2Req lendRouteV2Req) {
		LendRouteV2Bo lendRouteV2Bo = transReqToBo(lendRouteV2Req);
		return this.lendRoute(lendRouteV2Bo);
	}

	/**
	 * 路由bo入口
	 *
	 * @param lendRouteV2Bo
	 * @return
	 */
	@Override
	public LendRouteV2Resp lendRoute(LendRouteV2Bo lendRouteV2Bo) {
		long start = System.currentTimeMillis();
		LendRouteContext context = new LendRouteContext();
		context.setLendRouteV2Bo(lendRouteV2Bo);
		setNarrowFlag(lendRouteV2Bo, context);
		Map<String, Object> facts = Maps.newHashMap();
		//启动工作流
		try {
			BizflowResp bizflowResp = bizFlowStatelessClient.runBizFlow(buildBizFlowReq(lendRouteV2Bo, context));
			facts = MapUtils.isNotEmpty((bizflowResp.getFacts())) ? bizflowResp.getFacts() : Maps.newHashMap();
			if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
				logger.info(MDC.get(LFConstants.TRACE_ID) + "-" + lendRouteV2Bo.getUid() + "路由总消耗:" + (System.currentTimeMillis() - start) + "ms");
				return LFRespUtil.respFail(lendRouteV2Bo, context, bizflowResp.getMessage());
			}
			logger.info(MDC.get(LFConstants.TRACE_ID) + "-" + lendRouteV2Bo.getUid() + "路由总消耗:" + (System.currentTimeMillis() - start) + "ms");
			context.getLendRouteResp().setProduct(functionService.getProductFormTagPlatform(lendRouteV2Bo.getUid(), lendRouteV2Bo.getBizType()));
			return LFRespUtil.respSuccess(context.getLendRouteResp());
		} finally {
			log(context, facts);
		}
	}

	/**
	 * 设置有参路由标记
	 *
	 * @param lendRouteV2Bo
	 * @param context
	 */
	private void setNarrowFlag(LendRouteV2Bo lendRouteV2Bo, LendRouteContext context) {
		if (!ObjectUtils.isEmpty(lendRouteV2Bo.getStage())
				&& !ObjectUtils.isEmpty(lendRouteV2Bo.getLendAmount())
				&& org.apache.commons.lang3.StringUtils.isNotEmpty(lendRouteV2Bo.getRepayType())) {
			context.setNarrowFlag(true);
		} else {
			context.setNarrowFlag(false);
		}
	}

	/**
	 * 转换Bo
	 *
	 * @param lendRouteV2Req
	 * @return
	 */
	private LendRouteV2Bo transReqToBo(LendRouteV2Req lendRouteV2Req) {
		LendRouteV2Bo lendRouteV2Bo = BizFLowUtils.transLendReqToBo(lendRouteV2Req);

		// 判断是否在灰度内，并对其lendSource做转换
		lendRouteV2Bo.setLendSource(LEGraySwitchUtil.convertLendSource(lendRouteV2Bo.getLendSource(), lendRouteV2Bo.getUid(), configs.getFunGraySwitch()));

		String realBizType = lFunctionService.calcActualAccType(lendRouteV2Bo.getUid(), lendRouteV2Bo.getBizType(),
				lendRouteV2Bo.getBank(), lendRouteV2Bo.getAssetId());
		lendRouteV2Bo.setLendRouteWay(LendRouteWayEnum.OUT.name());
		lendRouteV2Bo.setBizType(realBizType);
		return lendRouteV2Bo;
	}

	/**
	 * 工作流入参
	 *
	 * @param lendRouteV2Bo
	 * @param context
	 * @return
	 */
	private BizFlowReq buildBizFlowReq(LendRouteV2Bo lendRouteV2Bo, LendRouteContext context) {
		BizFlowReq executeReq = new BizFlowReq<>();
		if ((StringUtils.equals(lendRouteV2Bo.getAssetType(), AssetTypeEnum.HEAVY.name()))) {
			executeReq.setBizKey(BizFlowConstants.H_LEND_ROUTE_MAIN_KEY);
		} else {
			executeReq.setBizKey(BizFlowConstants.L_LEND_ROUTE_MAIN_KEY);
		}
		executeReq.setBizSerial(lendRouteV2Bo.getBizSerial());
		executeReq.setRequestParam(context);
		//init 初始化默认值
		Map<String, Object> facts = new HashMap<>();
		facts.put(BizFlowConstants.BIZ_FLOW_SWITCH_DOWN_GRADE, false);
		facts.put(BizFlowConstants.BIZ_FLOW_SWITCH_PART_DOWN_GRADE, false);
		facts.put(BizFlowConstants.BIZ_IS_NARROW_FLAG, context.isNarrowFlag());
		executeReq.setFacts(facts);


		return executeReq;
	}

	/**
	 * 打印日志
	 *
	 * @param context
	 * @param facts
	 */
	private void log(LendRouteContext context, Map<String, Object> facts) {
		//打印日志
		LinkedHashMap<String, Object> logMap = new LinkedHashMap<>();
		if (StringUtils.equals(context.getLendRouteV2Bo().getAssetType(), AssetTypeEnum.HEAVY.name())) {
			if (context.isNarrowFlag()) {
				//忽略日志插入 功能要转为 flink
		//		lendRouteServiceLogService.insertRouteLogSync(context, facts);
			}
			heavyLog(context, facts, logMap);
		}
		if (StringUtils.equals(context.getLendRouteV2Bo().getAssetType(), AssetTypeEnum.LIGHT.name())) {
			lightLog(context, logMap);
		}
		logger.info(JSON.toJSONString(logMap, SerializerFeature.WriteMapNullValue));

	}

	private void heavyLog(LendRouteContext context, Map<String, Object> facts, LinkedHashMap<String, Object> logMap) {
		logMap.put("重资产入参", context.getLendRouteV2Bo());
		FundInfo fundInfo = Optional.ofNullable(context.getFundInfo()).orElse(new FundInfo());
		CustomerStrategy customerStrategy = Optional.ofNullable(context.getCustomerStrategy()).orElse(new CustomerStrategy());
		LendRouteV2Bo lendRouteV2Bo = Optional.ofNullable(context.getLendRouteV2Bo()).orElse(new LendRouteV2Bo());
		logMap.put("调用来源", lendRouteV2Bo.getLendRouteWay());
		logMap.put("facts", facts);
		//todo 原始数据
		//logMap.put("资方配置原始排序", fundInfo.getSourcePrioryMap());
		logMap.put("资方配置原始排序", fundInfo.getProcessPrioryList());
		//logMap.put("资方配置lendRule", fundInfo.getSourceLendRuleMap());
		logMap.put("资方配置策略", fundInfo.getSourceRiskControlRuleMap());
		logMap.put("资方配置头寸", fundInfo.getSourceTcLimitMap());
		logMap.put("当前选中的头寸", fundInfo.getProcessTcResultMap());


		logMap.put("策略原始返回", customerStrategy.getSourceLoanPlanResp());
		logMap.put("策略推荐额度", customerStrategy.getSourceAvailableLimit());
		logMap.put("策略推荐方案", customerStrategy.getSourceRepaymentMethodRespList());


		logMap.put("策略下限", customerStrategy.getMinLendAmount());
		logMap.put("策略上线", customerStrategy.getMaxLendAmount());
		logMap.put("资方下限", fundInfo.getAssetMinLendLimit());
		logMap.put("资方上限", fundInfo.getAssetMaxLendLimit());


		logMap.put("轮询过滤资方", lendRouteV2Bo.getExcludePollBank());
		logMap.put("业务类型资方排序告警", fundInfo.getWarnBizTypeBankList());
		logMap.put("资金额度不明告警", fundInfo.getWarnUnKnowAmountStatus());
		logMap.put("资金额度资方缺失告警", fundInfo.getWarnMissBankLimit());
		logMap.put("lendRule不存在过滤", fundInfo.getWarnLendRule());
		logMap.put("原始排序资方不配置期数过滤",fundInfo.getLogStageFilter());

		logMap.put("bu排序策略key", customerStrategy.getStrategyKey());
		logMap.put("bu排序返回结果", customerStrategy.getSourceResultList());

		logMap.put("1-->原始候选资方池", fundInfo.getProcessBeginBank());
		logMap.put("2-->头寸后资方池", fundInfo.getProcessAfterTcFilterBanks());
		logMap.put("准入前置过滤日志", fundInfo.getFrontAdmissionLogMap());
		logMap.put("3-->准入之后的过滤资方池", fundInfo.getProcessAfterAdmissionBanks());
		logMap.put("击中业务类型-击中期数-还款类型", lendRouteV2Bo.getBizType() + "-" + fundInfo.getStage() + "-" + fundInfo.getCurRepayType());
		logMap.put("4-->路由击中排序列表", fundInfo.getProcessHitList());
		logMap.put("过滤日志", fundInfo.getFilterLogicLog());
		logMap.put("5-->bu排序列表", fundInfo.getProcessSortAfterBu());
		if(!CollectionUtils.isEmpty(fundInfo.getBeforePostprocessSortFinal())){
			logMap.put("5.5-->后置前排序结果", fundInfo.getBeforePostprocessSortFinal());
		}
		logMap.put("6-->最终排序结果", fundInfo.getProcessSortFinal());
	}

	private void lightLog(LendRouteContext context, LinkedHashMap<String, Object> logMap) {
		logMap.put("轻资产入参", context.getLendRouteV2Bo());
		FundInfo fundInfo = Optional.ofNullable(context.getFundInfo()).orElse(new FundInfo());
		CustomerStrategy customerStrategy = Optional.ofNullable(context.getCustomerStrategy()).orElse(new CustomerStrategy());
		LendRouteV2Bo lendRouteV2Bo = Optional.ofNullable(context.getLendRouteV2Bo()).orElse(new LendRouteV2Bo());
		logMap.put("用户ID", lendRouteV2Bo.getUid());
		logMap.put("轻资产营销", customerStrategy.getSourceLoanPlanResp());
		logMap.put("当前资方配置", fundInfo.getSourceLendRule());

		logMap.put("轻资产营销和资金首次撮合结果", fundInfo.getLightCampaignFundLoanData());
		logMap.put("轻资产影响和资金首次撮合还款方式", fundInfo.getLightCampaignFundRepayTypes());
		logMap.put("轻资产营销和资金撮合且聚合后结果", fundInfo.getLightGroupCampaignFundAssemblyData());

		logMap.put("轻资产影响和资金撮合结果", fundInfo.getLightLastAssemblyData());
	}

}
