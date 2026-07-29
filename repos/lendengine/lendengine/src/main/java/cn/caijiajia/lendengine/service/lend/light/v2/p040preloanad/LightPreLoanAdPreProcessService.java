package cn.caijiajia.lendengine.service.lend.light.v2.p040preloanad;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.constant.LightFundRouteStepEnum;
import cn.caijiajia.lendengine.constant.LightRouteFilterReasonEnum;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.light.bizflow.AbstractBizFlowLendService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.lendengine.common.constant.BizFlowConstants.FACTS_PRE_LOAN_ADMISSION_LIST;

/**
 * 轻资产路由预借款准入策略前置节点
 *
 * @author 付晓飞
 * @date 2022/10/10 10:09 上午
 */
@Slf4j
@Service
public class LightPreLoanAdPreProcessService extends AbstractBizFlowLendService {

    @Autowired
    private FlowTraceProxyUtil flowTraceProxyUtil;

    @Autowired
    private FundConfigService fundConfigService;

    @Override
    public String getBizNodeName() {
        return "轻资产路由预借款准入策略前置节点";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LightLendRouteContext> processContext, LightLendRouteContext context) {
        // 若不支持预借款流程，则构建输入项不支持预借款
        if (context.getLendRouteReq().getAllowPreLoan() != 1) {
            processContext.getFacts().put(BizFlowConstants.ALLOW_PRE_LOAN, false);
            return createSuccessProcessResult();
        }
        flowTraceProxyUtil.getBean(this.getClass()).preLoanFilter(processContext, context);
        // 3. 返回成功
        return createSuccessProcessResult();
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LIGHT_PRELOAN_ROUTE_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void preLoanFilter(ProcessContext<LightLendRouteContext> processContext, @FlowNodeBizData(type = ContextBizDataType.PROXY) LightLendRouteContext context) {
        // 1. 获取资金配置中心规则
        Map<String, String> fundsAssetBankMap = context.getFundsAssetBankMap();
        List<String> afterTcAssetIds = context.getLightFundInfo().getBaseAssertIds();
        // 2. 遍历基础资金池，构建预借款准入策略、用信策略(预留)的输入项[by资方] [过滤预留]
        List<Map<String, Object>> preLoanAdBankAssets = new ArrayList<>();
        afterTcAssetIds
                .forEach(assertId -> {
                    String bank = fundsAssetBankMap.get(assertId);
                    FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(bank, assertId);
                    if (preLoanPreAdFilter(assertId, lendConfig, context, processContext)) {
                        Map<String, Object> map = Maps.newHashMap();
                        map.put(BizFlowConstants.FACTS_ASSET_ID, assertId);
                        safePutPreLoanSpStrategyKey(assertId, lendConfig, map);
                        preLoanAdBankAssets.add(map);
                    }
                });

        processContext.getFacts().put(FACTS_PRE_LOAN_ADMISSION_LIST, preLoanAdBankAssets);
        log.info("轻资产路由预借款准入策略前置节点: 流水-{},参数-{}", context.getLendRouteReq().getBizSerial(), JSON.toJSON(preLoanAdBankAssets));
    }

    private void safePutPreLoanSpStrategyKey(String assetId, FundConfigLendConfig rule, Map<String, Object> map) {
        try {
            // 预借款策略暂时使用蚁盾策略key[商务确认]
            map.put(BizFlowConstants.FACTS_SP_STRATEGY, rule.getLendSparklingModule().getSparkingLoanKey());
        } catch (Exception e) {
            log.warn("bank do not have spStrategy key,{}", assetId, e);
        }
    }

    /**
     * 预借款准入策略前置过滤
     *
     * @param assertId 资方id
     * @param lendConfig 资方配置
     * @param context 上下文
     * @param processContext 流程上下文
     * @return 是否通过
     */
    private boolean preLoanPreAdFilter(String assertId, FundConfigLendConfig lendConfig, LightLendRouteContext context, ProcessContext<LightLendRouteContext> processContext) {
        if (lendConfig.getLendSparklingModule() == null
                || StringUtils.isBlank(lendConfig.getLendSparklingModule().getSparkingLoanKey())) {
            context.getLightFundInfo().addFilterLog(LightFundRouteStepEnum.PRE_LOAN_AD, LightRouteFilterReasonEnum.PER_LOAN_SPARKING_STRATEGY_EMPTY.getDecs(), assertId);
            return false;
        }

        // 剔除已经轮询过的资方
        try {
            Object pollingBanks = processContext.getFacts().get(BizFlowConstants.LIGHT_RE_ROUTE_POLLING_BANK);
            if (pollingBanks != null && ((List<String>) pollingBanks).contains(assertId)) {
                context.getLightFundInfo().addFilterLog(LightFundRouteStepEnum.PRE_LOAN_AD, LightRouteFilterReasonEnum.POLLING_BANK.getDecs(), assertId);
                return false;
            }
        } catch (Exception e) {
            log.warn("轻资产路由预借款准入策略前置节点:剔除资方异常-{}", assertId, e);
        }
        return true;
    }

}
