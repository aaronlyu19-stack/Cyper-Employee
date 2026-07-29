package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolendlight;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.lendengine.common.bo.BankInfoBo;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.common.constant.LightLendRouteWayEnum;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.common.req.LightTradeStrategyInfo;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.PollingBanksBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.LightReRouteSupportService;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.LightAssetStopPollingDeciderService;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideOutput;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;


/**
 * 轻资产轮询-轻资产重新路由流程
 *
 * @author: 郭永康
 * @date 2024-05-16 10:56
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_SELECT_BANK_LIGHT_ASSET)
public class BfLendApplySelectBankLightAssetProcess extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private LightAssetStopPollingDeciderService lightAssetStopPollingDeciderService;

    @Autowired
    private LightReRouteSupportService reRouteSupportService;

    @Autowired
    private Configs configs;


    protected SimpleLendApplyReselectBankDecideOutput decideStopPolling(LendApplyCommitContext context) {
        return lightAssetStopPollingDeciderService.decideStopPolling(context);
    }


    @Override
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_EXECUTE_HEAVY_TO_LIGHT_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, @FlowNodeBizData(type = ContextBizDataType.PROXY) LendApplyCommitContext context) {
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();

        // 校验未通过，停止轮询
        SimpleLendApplyReselectBankDecideOutput reselectBankDecideOutput = decideStopPolling(context);
        if (reselectBankDecideOutput.isStopPolling()) {
            lendApplyBo.fetchBankRoute().setStopPollingReason(reselectBankDecideOutput.getStopPollingReason());
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.RESELECT_LIGHT_BANK_SUCCESS, Boolean.FALSE);
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.LIGHT_POLLING_RESULT, Boolean.FALSE);
            return createSuccessProcessResult();
        }

        // 轻资产轮询流程中，首次进入路由流程，给首次资方赋值为轮询失败的第一家资方
        strikeFirstBank(input, lendApplyBo);

        // 调用轻资产交易路由流程
        LendRouteV3Resp result = doLightRoute(input, processContext.getFacts(), lendApplyBo);

        // 预借款更新借款类型入参
        if (result.isLightPreLoan()) {
            input.setLendType(LendTypeCode.LIGHT_PRELOAN);
        }

        // 路由资方为空，轮询停止
        BankInfoBo bankInfoBo = reRouteSupportService.fetchBankInfo(result, lendApplyBo, input);
        if (Objects.isNull(bankInfoBo) || StringUtils.isAnyEmpty(bankInfoBo.getBank(), bankInfoBo.getAssetId())) {
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.RESELECT_LIGHT_BANK_SUCCESS, Boolean.FALSE);
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.LIGHT_POLLING_RESULT, Boolean.FALSE);
            lendApplyBo.fetchBankRoute().setStopPollingReason(ErrorRspCode.ROUTE_BANK_RESULT_EMPTY.getMsg());
            return createSuccessProcessResult();
        }

        // 重建资金包
        reRouteSupportService.rebuildBankInfo(context, bankInfoBo, result);
        // 设置当前轮询资方信息
        reRouteSupportService.buildCurrentBankPolling(bankInfoBo, lendApplyBo);
        reBuildLendRecordDataBo(context, bankInfoBo);
        // 新建锁额流水
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        account.setDeductLimitSerial(UUID.randomUUID().toString());
        // 轮询成功
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.RESELECT_LIGHT_BANK_SUCCESS, Boolean.TRUE);
        // 记录次数
        recordReSelectBankCount(lendApplyBo);
        return createSuccessProcessResult();
    }

    public void recordReSelectBankCount(LendApplyBo lendApplyBo) {
        if (MapUtils.isEmpty(lendApplyBo.getExtField())) {
            lendApplyBo.setExtField(Maps.newHashMap());
        }
        lendApplyBo.getExtField().put(BizFlowFactEnum.LIGHT_ASSET_REBUILD_COUNT.getKey(),
                Integer.parseInt(String.valueOf(lendApplyBo.getExtField().getOrDefault(BizFlowFactEnum.LIGHT_ASSET_REBUILD_COUNT.getKey(), 0))) + 1);
    }


    private LendRouteV3Resp doLightRoute(LendApplyCommitInput input, Map<String, Object> facts, LendApplyBo lendApplyBo) {
        LightTradeStrategyInfo strategyInfo = reRouteSupportService.buildTradeStrategyInfo(facts, input, lendApplyBo, LightLendRouteWayEnum.POLL.name());
        LightLendRouteReq lightLendRouteReq = reRouteSupportService.buildLightLendRouteReq(input, strategyInfo);
        if (!EnvUtil.isProd()) {
            log.info("轻资产轮询流程-轻资产交易流程请求参数:{}", JSONObject.toJSONString(lightLendRouteReq, SerializerFeature.DisableCircularReferenceDetect));
        }
        return reRouteSupportService.doLightRoute(lightLendRouteReq);
    }

    public void reBuildLendRecordDataBo(LendApplyCommitContext context, BankInfoBo bankInfoBo) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = context.getLendApplyBo().fetchLendRecordDataBo();
        lendRecordDataBo.setBank(bankInfoBo.getBank());
        lendRecordDataBo.setAssetId(bankInfoBo.getAssetId());
        context.getLendApplyBo().setFundLendMode(null);
    }

    /**
     * 对首个银行进行轮询赋值逻辑
     *
     * @param input       首次的输入参数，包含银行信息和资产ID。
     * @param lendApplyBo 借贷申请业务对象，从中获取或更新银行信息。
     */
    private void strikeFirstBank(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        List<PollingBanksBo> pollingBanksBos = lendApplyBo.fetchPollingBanksBos();
        if (CollectionUtils.isEmpty(pollingBanksBos)) {
            PollingBanksBo pollingBanksBo = new PollingBanksBo();
            pollingBanksBo.setPolling(true);
            pollingBanksBo.setBank(input.getBank());
            pollingBanksBo.setAssetId(input.getAssetId());
            pollingBanksBos.add(pollingBanksBo);
        }
    }
}
