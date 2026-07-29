package cn.caijiajia.lendengine.lendapply.service.route.selectbank.base;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.FlashRouteConfig;
import cn.caijiajia.lendengine.constant.CommonRequestParametersEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo.BankRoute.RouteBankInfo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.bizflowclient.impl.LendBizFlowClientImpl;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowBizPojoGetter;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutputWithTrace;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.ILendApplyDefenderForReselectBankService;
import cn.caijiajia.lendengine.lendapply.service.predicate.service.SelectBankPredicateService;
import cn.caijiajia.lendengine.lendapply.service.route.selectbank.dto.BankSelectedResult;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendapply.util.MonitorAdaptorUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoadInvoke;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3Service;
import cn.caijiajia.lendengine.service.route.ILendRouteService;
import cn.caijiajia.lendengine.service.route.bo.LendRouteInput;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.IDUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author limingliang
 */
@Slf4j
public abstract class SelectBankCommonService {

    @Autowired
    protected LendBizCacheProxyService lendBizCacheProxyService;

    @Autowired
    protected BizFlowBizPojoGetter bizFlowBizPojoGetter;

    @Autowired
    private LendRouteV3Service lendRouteV3Service;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private SelectBankPredicateService selectBankPredicateService;

    @Autowired
    private LoanMapService loanMapService;

    @Autowired
    private Configs configs;

    @Autowired
    private LendBizFlowClientImpl lendBizFlowClient;

    @Autowired
    private ILendRouteService lendRouteService;

    /**
     * 更新流程特殊的路由输入项
     */
    protected LendRouteInput assembleLendRouteInput(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        throw ExceptionUtils.newClientException(ErrorRspCode.LEND_TYPE_FLOW_NOT_SUPPORT, "借款路由v1");
    }

    protected LendRouteV3Bo assembleLendRouteInputV3(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        throw ExceptionUtils.newClientException(ErrorRspCode.LEND_TYPE_FLOW_NOT_SUPPORT, "借款路由v3");
    }

    public SimpleLendApplyPredicateOutputWithTrace selectBankDcp(LendApplyCommitInput input, LendApplyBo lendApplyBo, ProcessContext<?> processContext) {
        lendApplyBo.fetchBankRoute().setBankInfo(buildRouteBankInfoInit());
        LendRouteInput lendRouteInput = assembleLendRouteInput(input, lendApplyBo);
        String bankRouteKey = null;
        String uid = input.getUid();
        FlashRouteConfig flashRouteConfig = configs.getFlashRouteConfig();
        for (int i = 0; i < flashRouteConfig.getRetryTimes() + 1; i++) {
            // 若首次路由为空，则进行重试，重试次数为配置的次数
            BizflowResp<?> bizflowResp = executeFlashRouteHengine(processContext, lendRouteInput);
            bankRouteKey = (String) bizflowResp.getFacts().get(flashRouteConfig.getAssetIdFactKey());
            if (StringUtils.isNotBlank(bankRouteKey)) {
                break;
            }
        }
        log.info("还享花HEngine路由策略执行结果：{}", bankRouteKey);
        // 若路由为空，则使用配置的兜底
        if (StringUtils.isBlank(bankRouteKey)) {
            LELog.warn(log, null, () -> LogPayLoad.of("还享花HEngine路由资方校验异常：资金包为空", uid));
            bankRouteKey = flashRouteConfig.getBottomAssetId();
        }
        String finalBankRouteKey = bankRouteKey;
        LELog.debug(log, () -> LogPayLoadInvoke.of("测试用资方路由 V1", lendRouteInput, finalBankRouteKey));

        return precessForAfterRouteBankDcp(input, lendApplyBo, bankRouteKey);
    }

    private BizflowResp<?> executeFlashRouteHengine(ProcessContext<?> processContext, LendRouteInput lendRouteInput) {
        BizFlowReq<?> bizFlowReq = buildDryRunBizFlowReq(processContext);
        Map<String, Object> facts = lendRouteService.getRouteFacts(lendRouteInput);
        bizFlowReq.getFacts().putAll(facts);
        return lendBizFlowClient.runStatelessBizFlow(bizFlowReq);
    }

    public Optional<BankSelectedResult> selectBankV3(LendApplyCommitInput input, LendApplyBo lendApplyBo, String scene) {

        lendApplyBo.fetchBankRoute().setBankInfo(buildRouteBankInfoInit());
        LendRouteV3Bo lendRouteV3Bo = assembleLendRouteInputV3(input, lendApplyBo);
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("lendRoutType", scene);
        FlowTraceContextThreadLocal.addBizData(bizData);
        CommonRequestParametersEnum.putParametersByParamLocalKey(lendApplyBo.getRequestParam());
        Optional<BankSelectedResult> result;

        if (LoanServiceMapLeSceneEnum.HEAVY_LEND_ROUTE_REBUILD.getCode().equals(scene)) {
            result = loanMapService.rebuildLendRoute(() -> routeBankV3(lendRouteV3Bo), input.getUid(), input.getBizSerial(), scene);
        } else if (LoanServiceMapLeSceneEnum.HEAVY_LEND_ROUTE_RESELECT.getCode().equals(scene)) {
            result = loanMapService.reselectLendRoute(() -> routeBankV3(lendRouteV3Bo), input.getUid(), input.getBizSerial(), scene);
        } else {
            result = routeBankV3(lendRouteV3Bo);
        }

        LELog.debug(log, () -> LogPayLoadInvoke.of("测试用资方路由 V3", lendRouteV3Bo, result.orElse(null)));
        return result;
    }

    private RouteBankInfo buildRouteBankInfoInit() {
        RouteBankInfo bankInfo = new RouteBankInfo();
        bankInfo.setBizSerial(IDUtils.genId());
        return bankInfo;
    }

    private Optional<BankSelectedResult> routeBankV3(LendRouteV3Bo lendRouteV3Bo) {
        LendRouteV3Resp lendRouteV3Resp = lendRouteV3Service.lendRoute(lendRouteV3Bo);
        if (StringUtils.isNotBlank(lendRouteV3Resp.getAssetBank()) && StringUtils.isNotBlank(lendRouteV3Resp.getAssetProductId())) {
            BankSelectedResult bankInfo = new BankSelectedResult();
            bankInfo.setBank(lendRouteV3Resp.getAssetBank());
            bankInfo.setAssetId(lendRouteV3Resp.getAssetProductId());
            bankInfo.setFundLendMode(lendRouteV3Resp.getFundLendMode());
            bankInfo.setCanUseEquity(lendRouteV3Resp.getCanUseEquity());
            return Optional.of(bankInfo);
        }
        return Optional.empty();
    }

    private SimpleLendApplyPredicateOutputWithTrace precessForAfterRouteBankDcp(LendApplyCommitInput input, LendApplyBo lendApplyBo, String bankRouteKey) {
        if (StringUtils.isBlank(bankRouteKey)) {
            assembleForBankRouteFailed(lendApplyBo, ErrorRspCode.ROUTE_BANK_RESULT_EMPTY.getMsg());
            return SimpleLendApplyPredicateOutputWithTrace.ofBlocked(MonitorAdaptorUtils.createBlockScenePayload(ErrorRspCode.ROUTE_BANK_RESULT_EMPTY), null);
        }

        BankSelectedResult bankSelectedResult = configFunctions.resolveBankSelectedResultForBankRoute(bankRouteKey, input.getUid());
        LELog.info(log, () -> LogPayLoadInvoke.of("闪付资方路由结果", bankRouteKey, bankSelectedResult));
        checkBankSelectedResult(bankSelectedResult);
        return assembleAndCheckBank(bankSelectedResult, input, lendApplyBo, selectBankPredicateService.fetchServiceForRouteBankCheck());
    }

    public SimpleLendApplyPredicateOutputWithTrace precessForAfterRouteBankV3HeavyAsset(LendApplyCommitInput input, LendApplyBo lendApplyBo, BankSelectedResult bankSelectedResult) {
        checkBankSelectedResult(bankSelectedResult);
        return assembleAndCheckBank(bankSelectedResult, input, lendApplyBo, selectBankPredicateService.fetchServiceForRouteBankCheckHeavyAsset());
    }

    private void assembleForBankRouteFailed(LendApplyBo lendApplyBo, String reason) {
        LendApplyBo.BankRoute bankRoute = lendApplyBo.fetchBankRoute();
        RouteBankInfo routeBankInfo = bankRoute.getBankInfo();
        routeBankInfo.setSelectFailedReason(reason);
    }

    private SimpleLendApplyPredicateOutputWithTrace assembleAndCheckBank(BankSelectedResult bankSelectedResult,
                                                                         LendApplyCommitInput input, LendApplyBo lendApplyBo,
                                                                         List<ILendApplyDefenderForReselectBankService<? extends SimpleLendApplyPredicateInput>> defenderForReselectBankServiceList) {
        LendApplyBo.BankRoute bankRoute = lendApplyBo.fetchBankRoute();
        RouteBankInfo routeBankInfo = bankRoute.getBankInfo();
        routeBankInfo.setBank(bankSelectedResult.getBank());
        routeBankInfo.setAssetId(bankSelectedResult.getAssetId());
        routeBankInfo.setFundLendMode(bankSelectedResult.getFundLendMode());
        routeBankInfo.setCanUseEquity(bankSelectedResult.getCanUseEquity());
        SimpleLendApplyPredicateOutputWithTrace output = selectBankPredicateService.simplePredicate(input, lendApplyBo, defenderForReselectBankServiceList);
        if (!output.isValid()) {
            LELog.warn(log, null, () -> LogPayLoadInvoke.of(String.format(ErrorRspCode.ROUTE_BANK_CHECK_EXCEPTION.getMsg(), output.getBlockScenePayload().getErrorMessage()),
                    bankSelectedResult, output));
            routeBankInfo.setSelectFailedReason(output.getBlockScenePayload().getErrorMessage());
            return output;
        }
        return output;
    }

    private void checkBankSelectedResult(BankSelectedResult bankSelectedResult) {
        if (StringUtils.isBlank(bankSelectedResult.getBank()) || StringUtils.isBlank(bankSelectedResult.getAssetId())) {
            throw ExceptionUtils.newClientException(ErrorRspCode.LEND_ROUTE_ERROR, bankSelectedResult.getBank());
        }
        if (BankEnum.HFB.toString().equals(bankSelectedResult.getBank())) {
            throw ExceptionUtils.newClientException(ErrorRspCode.UN_SUPPORT);
        }
    }


    /**
     * 构建空跑业务流程请求
     *
     * @param processContext 业务流上下文
     * @return 业务流程请求对象
     */
    private <T> BizFlowReq<T> buildDryRunBizFlowReq(ProcessContext<T> processContext) {
        BizFlowReq<T> bizFlowReq = new BizFlowReq<>();
        bizFlowReq.setFacts(new HashMap<>(processContext.getFacts()));
        bizFlowReq.setBizKey(configs.getBizFlowKeyConfig().getHengineRouterBizFlowKey());
        bizFlowReq.setBizSerial(processContext.getBizSerial());
        bizFlowReq.setRequestParam(processContext.getRequestParam());
        return bizFlowReq;
    }
}
