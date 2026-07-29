package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dohevaytoLight;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionDoLendPerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.service.BizDecisionSimplePerformer;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * @author handian
 * @Date 2022/4/26 17:10
 * @Description:
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_DECISION_DO_LEND_HEAVY_TO_LIGHT_PREVIOUS)
public class BfLendApplyDecisionDoLendHeavyToLightLendPreviousModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    protected LendengineFunctions functions;
    @Autowired
    private BizDecisionDoLendPerformer bizDecisionDoLendPerformer;
    @Autowired
    private BizDecisionSimplePerformer bizDecisionSimplePerformer;
    @Autowired
    private Configs configs;


    @Override
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_EXECUTE_HEAVY_TO_LIGHT_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, @FlowNodeBizData(type = ContextBizDataType.PROXY) LendApplyCommitContext context) {
        if (null != context.getInput()) {
            FlowTraceContextThreadLocal.addUid(context.getInput().getUid());
            FlowTraceContextThreadLocal.addNo(context.getInput().getBizSerial());
        }
        FlowTraceContextThreadLocal.addBizData(LendEngineServiceMapConstant.BIZ_FLOW_BIZ_SERIAL, processContext.getBizSerial());
        bizDecisionSimplePerformer.removeFacts(processContext.getFacts(), Lists.newArrayList(
                BizDecisionDoLendElementEnum.OUTPUT,
                BizDecisionDoLendElementEnum.DOCKING_DO_LEND
        ));

        bizDecisionDoLendPerformer.assembleFactsForInput(processContext, Lists.newArrayList(
                BizDecisionDoLendElementEnum.LEND_AMOUNT,
                BizDecisionDoLendElementEnum.ACTUAL_ANNUAL_FEE_RATE,
                BizDecisionDoLendElementEnum.STAGE,
                BizDecisionDoLendElementEnum.REPAY_CARD_NO,
                BizDecisionDoLendElementEnum.UID,
                BizDecisionDoLendElementEnum.HAS_USED_EQUITY,
                BizDecisionDoLendElementEnum.EXPOSE_EQUITY_PRODUCT_CLASS
        ));

        // 头寸信息
        processContext.getFacts().putAll(functions.lightBankTcStatus());

        // 保存当前重资产的券后利率
        saveHeavyActualAnnualFeeRate(context.getLendApplyBo());
        // 添加轻资产轮询灰度
        processContext.getFacts().put(BizFlowConstants.LIGHT_RE_ROUTE_LENT_FLAG,
                LEGraySwitchUtil.isSwitchOn(
                        LEFunSwitchCode.LIGHT_RE_ROUTE_LENT_GRAY,
                        context.getInput().getUid(),
                        configs.getFunGraySwitchNew()));
        return createSuccessProcessResult();
    }

    /**
     * 保存重贷实际年化费率
     *
     * @param lendApplyBo 贷款申请业务对象。包含贷款申请的各种数据，其中需要更新实际年化费率。
     *                    如果此对象为null，或者其中的lendRecordDataBo为null，函数将记录警告信息并终止执行。
     */
    private void saveHeavyActualAnnualFeeRate(LendApplyBo lendApplyBo) {
        // 检查传入的贷款申请业务对象是否为null
        if (null == lendApplyBo) {
            log.warn("decisionDoLendHeavyToLightPrevious lendApplyBo null error");
            return;
        }
        // 从贷款申请业务对象中获取贷款记录数据对象
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.getLendRecordDataBo();
        // 检查贷款记录数据对象是否为null
        if (null == lendRecordDataBo) {
            log.warn("decisionDoLendHeavyToLightPrevious lendRecordDataBo null error");
            return;
        }
        // 将贷款记录数据对象中的实际年化费率设置到贷款申请业务对象中
        lendApplyBo.setHeavyActualAnnualFeeRate(lendRecordDataBo.getActualAnnualFeeRate());
    }
}
