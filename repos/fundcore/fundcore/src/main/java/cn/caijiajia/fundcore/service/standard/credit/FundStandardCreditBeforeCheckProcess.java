package cn.caijiajia.fundcore.service.standard.credit;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.cutline.CutLineConstant;
import cn.caijiajia.fundcore.constant.flowpoint.FlowPointConstant;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.credit.check.CreditCheckService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.bo.CreditBeforeCheckResult;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.fundcore.service.standard.credit.check.CreditCheckByStrategyService;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.*;

/**
 * @author zengxiaojie
 * 授信sparkling策略返回输出类，进行授信前的校验
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_PREPARE)
public class FundStandardCreditBeforeCheckProcess extends AbstractStandardBizFlowProcess<LendTransBo> {


    @Autowired
    private CreditCheckByStrategyService creditCheckByStrategyService;

    @Autowired
    private CreditCheckService creditCheckService;

    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_CHECK, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        try {
            return super.process(context);
        } finally {
            FundCoreLendFlowHelper.setCreditCheck(context);
        }
    }

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        // 获取授信检查项
        List<SparklingStrategyOutBo.CreditCheckItem> creditCheckAllItems = Optional.ofNullable(lendTransBo.getSparklingStrategyOutBo())
                .map(SparklingStrategyOutBo::getCreditCheckItems)
                .orElse(null);

        // 是否命中断直连模式
        if (creditCheckService.getCutLineModeFlag(JSON.toJSONString(lendTransBo.getDataJson().get(CutLineConstant.PARAMS)), lendTransBo)) {
            creditCheckAllItems = Lists.newArrayList();
        }

        if (CollectionUtils.isEmpty(creditCheckAllItems)) {
            return createSuccessProcessResult();
        }

        // 调用检查项进行检查
        List<CreditBeforeCheckResult> checkResults = creditCheckByStrategyService.creditCheck(lendTransBo, creditCheckAllItems);

        checkResults.stream()
                .filter(result -> !ObjectUtils.isEmpty(result.getResultFacts()))
                .forEach(checkResult -> processContext.addFacts(checkResult.getResultFacts()));

        // 根据校验结果，设置下一步动作（暂停还是继续下一个节点）
        List<CreditBeforeCheckResult> creditBeforeCheckPauseResults = checkResults.stream()
                .filter(creditBeforeCheckResult -> BizFlowFactsConstants.BIZ_FLOW_PAUSE_STATUS.equals(creditBeforeCheckResult.getBizFlowHandlerStatus()))
                .collect(Collectors.toList());

        // 需要暂停挂起的检查项，整理归并挂起的原因
        if (!CollectionUtils.isEmpty(creditBeforeCheckPauseResults)) {
            String message =
                    Optional.ofNullable(
                                    checkResults.stream()
                                            .filter(creditBeforeCheckResult -> BizFlowFactsConstants.BIZ_FLOW_PAUSE_STATUS.equals(creditBeforeCheckResult.getBizFlowHandlerStatus()))
                                            .filter(creditBeforeCheckResult -> !Strings.isNullOrEmpty(creditBeforeCheckResult.getMessage()))
                                            .map(CreditBeforeCheckResult::getMessage)
                                            .collect(Collectors.joining(",")))
                            .orElse("授信前置检查");
            processContext.addFact(FlowPointConstant.FLOW_POINT_CREDIT_CHECK_WARN, message);
            return createPausedProcessResult(message + "校验不通过");
        }

        // 校验通过 或 不通过继续流程，通过输入项creditCheckStatus(SUCCESS、FAIL)决定下一步走向
        // 如果creditCheckStatus=FAIL 或 creditApplyStatus=FAIL，需要修改授信表和订单表，并将错误信息记录到表中
        if (StatusEnum.FAIL.name().equals(MapUtils.getString(processContext.getFacts(), FACT_CREDIT_CHECK_STATUS)) || StatusEnum.FAIL.name().equals(MapUtils.getString(processContext.getFacts(), FACT_CREDIT_APPLY_STATUS))) {
            String creditFailMessage =
                    Optional.ofNullable(
                                    checkResults.stream()
                                            .filter(creditBeforeCheckResult -> !Strings.isNullOrEmpty(creditBeforeCheckResult.getMessage()))
                                            .map(CreditBeforeCheckResult::getMessage)
                                            .collect(Collectors.joining(",")))
                            .orElse("授信前置检查");

            // 设置授信结果
            CreditApplyResult result = CreditApplyResult.builder()
                    .uid(lendTransBo.getUid()).bank(lendTransBo.getBank())
                    .status(StatusEnum.FAIL)
                    .retMsg(creditFailMessage)
                    .build();
            lendTransBo.getLendProcess().setCreditResult(result);
            // 放款结果缺失，则补充失败原因
            if (lendTransBo.getLendProcess().getLendResult() == null) {
                lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                        .status(StatusEnum.FAIL).orderNo(lendTransBo.getLendForm().getStageOrderNo())
                        .retMsg(result.getRetMsg())
                        .build());
            }
            lendTransBo.setRejectPhase(RejectPhaseEnum.CREDIT_FAILED_IN.name());
            // 如果检验检查失败，返回无需变更授信数据，则设置输入项，不走授信流程直接结束
            if (checkResults.stream().anyMatch(checkResult -> YesNoEnum.NO.equals(checkResult.getNeedChangeCreditStatus()))) {
                processContext.addFact(CREDIT_CHECK_FAILED_NEED_CHANGE_CREDIT_STATUS, YesNoEnum.NO.name());
            }
            processContext.addFact(CREDIT_AFTER_UPLOAD_INFO_FLAG, YesNoEnum.NO.name());
            processContext.addFact(FlowPointConstant.FLOW_POINT_CREDIT_CHECK_WARN, creditFailMessage);

        }

        return createSuccessProcessResult();

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }


}
