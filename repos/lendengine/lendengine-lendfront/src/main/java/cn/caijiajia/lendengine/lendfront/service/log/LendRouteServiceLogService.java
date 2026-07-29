package cn.caijiajia.lendengine.lendfront.service.log;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.bo.LendRouteV2Bo;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.lendfront.configuration.LFConfigs;
import cn.caijiajia.lendengine.lendfront.constants.LFConstants;
import cn.caijiajia.lendengine.lendfront.domain.CustomerStrategy;
import cn.caijiajia.lendengine.lendfront.domain.FundInfo;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.lendengine.lendfront.domain.TLendRouteLogWithBLOBs;
import cn.caijiajia.lendengine.lendfront.mapper.TLendRouteLogMapper;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service("lendRouteServiceLogService")
public class LendRouteServiceLogService {

	Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	LFConfigs configs;

	@Autowired
	TLendRouteLogMapper tLendRouteLogMapper;


	@Autowired
	@Qualifier("asyncLogThreadPoolTaskExecutor")
	ThreadPoolTaskExecutor executor;


	public void insertRouteLogSync(LendRouteContext context, Map<String, Object> facts) {
		executor.execute(() -> {
			long start = System.currentTimeMillis();
			try {
				insertRouteLog(context, facts);
			} catch (Exception e) {
				logger.warn(context.getLendRouteV2Bo().getUid() + "路由异步日志入库异常", e);
			}
			finally {
				logger.info(MDC.get(LFConstants.TRACE_ID) + "-" + context.getLendRouteV2Bo().getUid() + "入库总消耗:" + (System.currentTimeMillis() - start) + "ms");
			}
		});

	}


	/**
	 * 入库日志数据
	 * 采用异步方式
	 *
	 * @param context
	 */
	public void insertRouteLog(LendRouteContext context, Map<String, Object> facts) {
		FundInfo fundInfo = Optional.ofNullable(context.getFundInfo()).orElse(new FundInfo());
		CustomerStrategy customerStrategy = Optional.ofNullable(context.getCustomerStrategy()).orElse(new CustomerStrategy());
		LendRouteV2Bo lendRouteV2Bo = Optional.ofNullable(context.getLendRouteV2Bo()).orElse(new LendRouteV2Bo());

		try {
			TLendRouteLogWithBLOBs tLendRouteLog = new TLendRouteLogWithBLOBs();
			tLendRouteLog.setUid(context.getLendRouteV2Bo().getUid());
			tLendRouteLog.setFacts(getNeedFacts(facts, customerStrategy));
			tLendRouteLog.setRequestId(ParameterThreadLocal.getRequestId());
			tLendRouteLog.setTraceId(MDC.get(LFConstants.TRACE_ID));
			tLendRouteLog.setLendRouteWay(lendRouteV2Bo.getLendRouteWay());
			tLendRouteLog.setTcFundLimitInfo(JSON.toJSONString(fundInfo.getSourceTcLimitMap()));
			tLendRouteLog.setCustomerStrategyInfo(JSON.toJSONString(customerStrategy.getSourceRepaymentMethodRespList()));
			tLendRouteLog.setCustomerStrategy(customerStrategy.getStrategyKey());
			tLendRouteLog.setCustomerMaxLend(customerStrategy.getMaxLendAmount());
			tLendRouteLog.setCustomerMinLend(customerStrategy.getMinLendAmount());
			tLendRouteLog.setFundMaxLend(fundInfo.getAssetMaxLendLimit());
			tLendRouteLog.setFundMinLend(fundInfo.getAssetMinLendLimit());
			tLendRouteLog.setFundSortInfo(getFundSourceSortByBizType(lendRouteV2Bo.getBizType(), fundInfo));
			tLendRouteLog.setAfterTcList(JSON.toJSONString(fundInfo.getProcessAfterTcFilterBanks()));
			tLendRouteLog.setFilterTcInfo(JSON.toJSONString(fundInfo.getFrontAdmissionLogMap()));
			tLendRouteLog.setAfterAdmissionList(JSON.toJSONString(fundInfo.getProcessAfterAdmissionBanks()));
			tLendRouteLog.setHitInfo(lendRouteV2Bo.getBizType() + "-" + fundInfo.getStage() + "-" + fundInfo.getCurRepayType());
			tLendRouteLog.setHitSortList(JSON.toJSONString(fundInfo.getProcessHitList()));
			tLendRouteLog.setHitFilterInfo(JSON.toJSONString(fundInfo.getFilterLogicLog()));
			tLendRouteLog.setBuSortList(JSON.toJSONString(fundInfo.getProcessSortAfterBu()));
			tLendRouteLog.setFinalSortList(JSON.toJSONString(fundInfo.getProcessSortFinal()));
			tLendRouteLog.setCreatedAt(new Date());
			tLendRouteLog.setUpdatedAt(new Date());
			tLendRouteLogMapper.insert(tLendRouteLog);

		} catch (Exception e) {
			logger.warn(context.getLendRouteV2Bo().getUid() + "路由日志入库异常", e);
		}

	}




	private String getFundSourceSortByBizType(String bizTypeCode, FundInfo fundInfo) {
		if (MapUtils.isNotEmpty(fundInfo.getProcessPrioryList())) {
			Map<String, List<String>> tcPool = fundInfo.getProcessPrioryList().keySet().stream().filter(bizType_stage -> {
				String[] keys = bizType_stage.split("-");
				if (ArrayUtils.isNotEmpty(keys)) {
					return StringUtils.equals(keys[0], bizTypeCode);
				}
				return false;
			}).collect(Collectors.toMap(key -> key, key -> fundInfo.getProcessPrioryList().get(key), (v1, v2) -> v2));
			if (MapUtils.isNotEmpty(tcPool)) {
				return JSON.toJSONString(tcPool);
			}
		}
		return null;
	}


	private String getNeedFacts(Map<String, Object> facts, CustomerStrategy customerStrategy) {
		Map<String, Object> newFacts = Maps.newHashMap();
		newFacts.put(BizFlowConstants.FACTS_OS, ParameterThreadLocal.getOs());
		newFacts.put(BizFlowConstants.FACTS_IV, ParameterThreadLocal.getIv());
		newFacts.put(BizFlowConstants.FACTS_BANK_ASSET_LIST, facts.get(BizFlowConstants.FACTS_BANK_ASSET_LIST));
		newFacts.put(BizFlowConstants.FACTS_RESULT_LIST, facts.get(BizFlowConstants.FACTS_RESULT_LIST));
		newFacts.put(BizFlowConstants.FACTS_AVAILABLE_LIMIT, customerStrategy.getSourceAvailableLimit());
		if (MapUtils.isNotEmpty(configs.getDowngradeMap())) {
			newFacts.put(BizFlowConstants.USE_SAFE_PROCESS_FLAG_KEY, configs.getDowngradeMap().get(BizFlowConstants.USE_SAFE_PROCESS_FLAG_KEY));
		}
		return JSON.toJSONString(newFacts);
	}


}
