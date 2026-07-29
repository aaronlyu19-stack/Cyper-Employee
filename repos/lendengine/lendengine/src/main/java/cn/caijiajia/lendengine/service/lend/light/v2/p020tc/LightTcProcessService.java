package cn.caijiajia.lendengine.service.lend.light.v2.p020tc;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.lendengine.bo.BankParamBo;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.constant.LightFundRouteStepEnum;
import cn.caijiajia.lendengine.constant.LightRouteFilterReasonEnum;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.lendcommonservice.util.TraceNodeConstants;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.lend.light.LightLendFunctionService;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.light.LightRouteConstants;
import cn.caijiajia.lendengine.service.lend.light.bizflow.AbstractBizFlowLendService;
import cn.caijiajia.tradecommon.logmonitor.service.TraceMonitor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 轻资产路由头寸节点
 *
 * @author 付晓飞
 * @date 2022/10/10 10:10 上午
 */
@Slf4j
@Service
public class LightTcProcessService extends AbstractBizFlowLendService {

    @Autowired
    private LcConfigs lcConfigs;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private LightLendFunctionService lightLendFunctionService;

    @Override
    public String getBizNodeName() {
        return "轻资产路由头寸节点";
    }

    @Override
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LIGHT_TC_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult doProcessAction(ProcessContext<LightLendRouteContext> processContext, @FlowNodeBizData(type = ContextBizDataType.PROXY) LightLendRouteContext lightLendRouteContext) {
        Map<String, Object> facts = processContext.getFacts();
        // 基础资金池
        Map<String, FundsPartner> fundsPartnerConfig = lcConfigs.getFundsPartnerConfig();
        List<FundsPartner> fundsPartners = fundsPartnerConfig.values().stream()
                .filter(fundsPartner -> AssetAttributeEnum.LIGNT_ASSET.getCode().equals(fundsPartner.getAssetsAttribute()))
                .filter(FundsPartner::isTotalSwitch)
                .filter(fundsPartner -> {
                    FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(fundsPartner.getBankCode(), fundsPartner.getAssetId());
                    // 过滤资金配置中心用信策略/sparkling准入策略 为空的资方
                    return Optional.ofNullable(lendConfig).map(rule ->
                            preTcFilter(lendConfig, lightLendRouteContext, fundsPartner.getAssetId())
                    ).orElse(false);
                })
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(fundsPartners)) {
            logWarn(LightFundRouteStepEnum.TC, ErrorRspCode.LIGHT_ROUTE_BASE_FUND_EMPTY.getMsg(), lightLendRouteContext, true);
            processContext.getFacts().put(BizFlowConstants.BASE_FUNDS_EMPTY, true);
            return createSuccessProcessResult();
        }

        lightLendRouteContext.setOriginAvailableAssetIdAndBankMapping(fundsPartners.stream()
                .collect(Collectors.toMap(FundsPartner::getAssetId, Function.identity(), (x1, x2) -> x2)));
        // 头寸
        Map<String, Object> bankTcStatusMap = lightLendFunctionService.bankTcStatus(fundsPartners, lightLendRouteContext, facts);
        facts.putAll(bankTcStatusMap);

        //熔断输入项
        facts.putAll(lightLendFunctionService.getAssetIDFuseMap(fundsPartners));

        // 基础资金池
        lightLendRouteContext.getLightFundInfo().setBaseAssertIds(fundsPartners.stream().map(FundsPartner::getAssetId).collect(Collectors.toList()));

        // bank & assetId
        lightLendRouteContext.getLightFundInfo().setBaseBanks(fundsPartners.stream().map(fundsPartner ->
                        BankParamBo.builder().bank(fundsPartner.getBankCode()).assetId(fundsPartner.getAssetId()).build())
                .collect(Collectors.toList()));

        // 赋值基础资金池的资金配置
        Map<String, String> fundsAssetBankMap = new HashMap<>();
        lightLendRouteContext.setFundsAssetBankMap(fundsAssetBankMap);
        fundsPartners.forEach(
                fundsPartner -> fundsAssetBankMap.put(fundsPartner.getAssetId(), fundsPartner.getBankCode())
        );
        TraceMonitor.addStep(lightLendRouteContext.getLendRouteReq().getTraceSerial(), TraceNodeConstants.LIGHT_FUNDS_GET_TC);
        return createSuccessProcessResult();
    }

    /**
     * 头寸前过滤：是否可放款
     *
     * @return
     */
    private boolean preTcFilter(FundConfigLendConfig lendConfig, LightLendRouteContext context, String assertId) {
        if (!LightRouteConstants.LOAN_STATUS.equals(lendConfig.getFundBasicConfigModule().getLoanStatus())) {
            context.getLightFundInfo().addFilterLog(LightFundRouteStepEnum.TC, LightRouteFilterReasonEnum.BANK_LOAN_STATUS_FILTER.getDecs(), assertId);
            return false;
        }
        return true;
    }
}
