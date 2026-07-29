package cn.caijiajia.lendengine.service.lend.light.v2.p030ad;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.constant.LightFundRouteStepEnum;
import cn.caijiajia.lendengine.constant.LightRouteFilterReasonEnum;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.lend.light.LightLendParamService;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.light.bizflow.AbstractBizFlowLendService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.lendengine.common.constant.BizFlowConstants.FACTS_ADMISSION_LIST;
import static cn.caijiajia.lendengine.common.constant.BizFlowConstants.HAS_LIGHT_ACCOUNT;

/**
 * 轻资产路由准入前置节点
 *
 * @author 付晓飞
 * @date 2022/10/10 10:09 上午
 */
@Slf4j
@Service
public class LightAdPreProcessService extends AbstractBizFlowLendService {

    @Autowired
    private Configs configs;

    @Autowired
    private LightLendParamService lightLendParamService;

    @Autowired
    private FundConfigService fundConfigService;

    @Override
    public String getBizNodeName() {
        return "轻资产路由准入前置节点";
    }

    @Override
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LIGHT_AD_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult doProcessAction(ProcessContext<LightLendRouteContext> processContext, @FlowNodeBizData(type = ContextBizDataType.PROXY) LightLendRouteContext context) {
        processContext.getFacts().put(HAS_LIGHT_ACCOUNT, context.getLendRouteReq().isHasLightAccount());
        // 1. 获取资金配置中心规则
        Map<String, String> fundsAssetBankMap = context.getFundsAssetBankMap();
        List<String> afterTcAssetIds = context.getLightFundInfo().getBaseAssertIds();
        // 预借款不构建准入资方
        if (LendTypeCode.isLightPreLoan(context.getLendRouteReq().getLendType())
                || Boolean.FALSE.equals(context.getLendRouteReq().isHasLightAccount())) {
            processContext.getFacts().put(FACTS_ADMISSION_LIST, new ArrayList<>());
            return createSuccessProcessResult();
        }
        // 2. 遍历基础资金池，构建准入策略、用信策略(预留)的输入项[by资方] [过滤预留]
        List<Map<String, Object>> adBankAssets = new ArrayList<>();
        afterTcAssetIds
                .forEach(assertId -> {
                    String bank = fundsAssetBankMap.get(assertId);
                    FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(bank, assertId);
                    if (preAdFilter(lendConfig, assertId, context, processContext)) {
                        Map<String, Object> map = Maps.newHashMap();
                        map.put(BizFlowConstants.FACTS_ASSET_ID, assertId);
                        safePutSpStrategyKey(assertId, lendConfig, map);
                        safePutSpStrategyUserCreditKey(assertId, lendConfig, map);
                        adBankAssets.add(map);
                    }
                });

        processContext.getFacts().put(FACTS_ADMISSION_LIST, adBankAssets);
        log.info("轻资产路由准入前置节点: 流水-{},参数-{}", context.getLendRouteReq().getBizSerial(), JSON.toJSON(adBankAssets));

        // 【20240927】LE透传参数至交易策略
        if (StringUtils.isBlank(ParameterThreadLocal.getUid())) {
            ParameterThreadLocal.setUid(context.getLendRouteReq().getUid());
        }
        lightLendParamService.dealAllBanksInfoParam(processContext, adBankAssets, fundsAssetBankMap);

        // 3. 返回成功
        return createSuccessProcessResult();
    }


    private void safePutSpStrategyKey(String assetId, FundConfigLendConfig rule, Map<String, Object> map) {
        try {
            map.put(BizFlowConstants.FACTS_SP_STRATEGY, rule.getLendSparklingModule().getSparkingStrategyKey());
        } catch (Exception e) {
            log.warn("bank do not have spStrategy key,{}", assetId, e);
        }
    }

    private void safePutSpStrategyUserCreditKey(String assetId, FundConfigLendConfig rule, Map<String, Object> map) {
        try {
            map.put(BizFlowConstants.FACTS_SP_STRATEGY_USER_CREDIT_KEY, rule.getLendSparklingModule().getSparkingCreditKey());
        } catch (Exception e) {
            log.warn("bank do not have decisionRouteKey,{}", assetId, e);
        }
    }

    /**
     * 准入前过滤资金包
     *
     * @param lendConfig     资金配置中心配置的规则
     * @param assertId 资金包
     * @param context  轻资产借款路由上下文
     * @return 当前资金包是否被保留 true保留/false 剔除
     */
    private boolean preAdFilter(FundConfigLendConfig lendConfig, String assertId, LightLendRouteContext context, ProcessContext<LightLendRouteContext> processContext) {

        // 剔除准入策略配置为空的资金包
        if (lendConfig.getLendSparklingModule() == null
                || StringUtils.isBlank(lendConfig.getLendSparklingModule().getSparkingCreditKey())) {
            context.getLightFundInfo().addFilterLog(LightFundRouteStepEnum.AD, LightRouteFilterReasonEnum.LOAN_SPARKING_STRATEGY_EMPTY.getDecs(), assertId);
            return false;
        }

        // 剔除已经轮询过的资方
        try {
            Object pollingBanks = processContext.getFacts().get(BizFlowConstants.LIGHT_RE_ROUTE_POLLING_BANK);
            if (pollingBanks != null && ((List<String>) pollingBanks).contains(assertId)) {
                context.getLightFundInfo().addFilterLog(LightFundRouteStepEnum.AD, LightRouteFilterReasonEnum.POLLING_BANK.getDecs(), assertId);
                return false;
            }
        } catch (Exception e) {
            log.warn("轻资产路由准入前置节点:剔除资方异常-{}", assertId, e);
        }

        // 剔除不在前筛结果列表的资方
        if (CollectionUtils.isNotEmpty(context.getLightFundInfo().getProcessAfterPreFilter()) && !context.getLightFundInfo().getProcessAfterPreFilter().contains(assertId)) {
            context.getLightFundInfo().addFilterLog(LightFundRouteStepEnum.AD, LightRouteFilterReasonEnum.PRE_FILTER_RESULT_ABSENCE.getDecs(), assertId);
            return false;
        }
        return true;
    }


}
