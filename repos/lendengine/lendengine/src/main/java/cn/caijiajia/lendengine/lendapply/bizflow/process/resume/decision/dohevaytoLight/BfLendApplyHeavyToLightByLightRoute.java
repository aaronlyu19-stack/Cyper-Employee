package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dohevaytoLight;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.common.bo.BankInfoBo;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.common.constant.LightLendRouteWayEnum;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.common.req.LightTradeStrategyInfo;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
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
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolendlight.BfLendApplySelectBankLightAssetProcess;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.LightAssetStopPollingDeciderService;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideOutput;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * 重转轻策略实现 - by轻资产路由策略
 *
 * @author: 郭永康
 * @date 2024-05-11 17:28
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_DECISION_DO_LEND_HEAVY_TO_LIGHT_PROCESS)
public class BfLendApplyHeavyToLightByLightRoute extends AbstractLendApplyCommitBizFlowService {


    @Autowired
    private LightAssetStopPollingDeciderService lightAssetStopPollingDeciderService;

    @Autowired
    private LightReRouteSupportService reRouteSupportService;

    @Autowired
    private BfLendApplySelectBankLightAssetProcess bfLendApplySelectBankLightAssetProcess;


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
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.RESELECT_BANK_SUCCESS, Boolean.FALSE);
            return createSuccessProcessResult();
        }

        // 重转轻原始上下文内容
        Map<String, Object> facts = processContext.getFacts();

        // 调用轻资产交易路由流程
        LendRouteV3Resp result = lightRouteProcess(input, facts, lendApplyBo);
        ;
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.RESELECT_BANK_SUCCESS);

        // 预借款更新借款类型入参
        if (result.isLightPreLoan()) {
            input.setLendType(LendTypeCode.LIGHT_PRELOAN);
        }
        // 获取路由的资金包
        BankInfoBo bankInfoBo = reRouteSupportService.fetchBankInfo(result, lendApplyBo, input);
        if (Objects.isNull(bankInfoBo) || StringUtils.isAnyEmpty(bankInfoBo.getBank(), bankInfoBo.getAssetId())) {
            log.info("重转轻路由节点，路由结果为空，终止轮询:{}", lendApplyBo.getParentBizSerial());
            return createSuccessProcessResult();
        }

        // 重新构建路由资方
        reRouteSupportService.rebuildBankInfo(context, bankInfoBo, result);

        // 设置当前轮询资方信息
        reRouteSupportService.buildCurrentBankPolling(bankInfoBo, lendApplyBo);

        // 上笔重资产授信状态,为后续授信提交分类做标识
        if (BizFlowFieldGetter.loanAuditRejected(context.getLendApplyBo())) {
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.HEAVY_TO_LIGHT_REJECT, Boolean.TRUE);
        }

        // 重新路由资方成功
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.RESELECT_BANK_SUCCESS, Boolean.TRUE);
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.IS_HEAVY_TO_LIGHT, Boolean.TRUE);
        // 记录次数
        bfLendApplySelectBankLightAssetProcess.recordReSelectBankCount(lendApplyBo);
        return createSuccessProcessResult();
    }


    /**
     * 处理轻资产路由流程。
     * 根据输入信息构建交易策略和路由请求，最终执行轻资产路由逻辑。
     * 此方法主要用于将重资产流程中的申请转换为轻资产流程处理。
     *
     * @param input       申请提交信息，包含用户的贷款申请数据。
     * @param facts       系统事实数据，可能包含与贷款申请相关的各种信息。
     * @param lendApplyBo 贷款申请业务对象，封装了贷款申请的详细信息和状态。
     * @return 轻资产路由的响应信息，包含路由结果和可能的错误信息。
     */
    private LendRouteV3Resp lightRouteProcess(LendApplyCommitInput input, Map<String, Object> facts, LendApplyBo lendApplyBo) {
        LightTradeStrategyInfo strategyInfo = reRouteSupportService.buildTradeStrategyInfo(facts, input, lendApplyBo, buildLendRouteWay(lendApplyBo));
        LightLendRouteReq lightLendRouteReq = reRouteSupportService.buildLightLendRouteReq(input, strategyInfo);
        log.info("重转轻-轻资产交易流程请求参数{}", JSONObject.toJSONString(lightLendRouteReq, SerializerFeature.DisableCircularReferenceDetect));
        return reRouteSupportService.doLightRoute(lightLendRouteReq);
    }

    /**
     * 根据借贷申请信息构建借贷路由方式。
     * <p>
     * 本方法根据借贷申请中配置的轮询银行信息，来决定采用何种借贷路由方式。
     * 如果没有配置轮询银行信息，则默认采用重型到轻型的路由方式；否则，采用轮询方式。
     *
     * @param lendApplyBo 借贷申请业务对象，包含借贷申请的相关信息。
     * @return 返回借贷路由方式的名称。
     */
    private String buildLendRouteWay(LendApplyBo lendApplyBo) {
        List<PollingBanksBo> pollingBanksBos = lendApplyBo.fetchPollingBanksBos();
        if (CollectionUtils.isEmpty(pollingBanksBos)) {
            return LightLendRouteWayEnum.HVY_TO_LGT.name();
        }
        return LightLendRouteWayEnum.POLL.name();
    }
}
