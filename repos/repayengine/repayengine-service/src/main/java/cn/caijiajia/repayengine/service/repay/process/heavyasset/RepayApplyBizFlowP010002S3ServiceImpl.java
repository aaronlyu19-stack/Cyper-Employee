package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.stream.Collectors;

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP010002S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P010002S3;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            //支持多订单还款
            //检查涉案分期,并获取所有分期的应还款金额总额
            OptionalInt totalStagePlanAmt = checkAndCalcStagePlanItemAmount(repayContext);
            //检查用户支付方式，,并获取所有支付工具的实支付金额总额
            int totalPayToolAmt = checkAndCalcPayToolItemAmount(repayContext);

            //检查用户还款金额
            if (!totalStagePlanAmt.isPresent() || totalStagePlanAmt.getAsInt() != repayContext.getReq().getRepayAmount()) {
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_APPLY_SUBMIT_AMOUNT_ERROR, repayContext.getReq().getRepayAmount(), totalStagePlanAmt);
            }
            if (totalPayToolAmt != repayContext.getReq().getRepayAmount()) {
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_APPLY_SUBMIT_AMOUNT_ERROR, repayContext.getReq().getRepayAmount(), totalPayToolAmt);
            }
        } catch (Exception e) {
            repayContext.setMessage(e.getMessage());
            RE_LOG.warn(e, "验证还款申请数据异常P010002S3");
            throw e;
        }
        return createSuccessProcessResult();
    }

    /**
     * 还款类型及对应的分期订单校验
     *
     * @return 分期还款金额总额
     */
    private OptionalInt checkAndCalcStagePlanItemAmount(RepayApplyContext repayContext) {
        List<RepayApplyReq.StageRepayApply> stagePlanItemList = repayContext.getReq().getStageRepayApplyList();
        if (RepayCategory.STAGE != repayContext.getReq().getRepayCategory()) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_APPLY_SUBMIT_TYPE_ERROR);
        }
        if (CollectionUtils.isEmpty(stagePlanItemList)) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_COUNT_ERROR);
        }

        for (RepayApplyReq.StageRepayApply stageRepayApply : stagePlanItemList) {
            if (StringUtils.isBlank(stageRepayApply.getStageOrderNo()) || StringUtils.isBlank(stageRepayApply.getStagePlanNo())) {
                throw REExceptionUtils.newClientException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
            }
            if (stageRepayApply.getAmount() < 0) {
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_AMOUNT_CAN_NOT_BE_LESS_THAN_ZERO);
            }
        }
        List<Integer> amountList = repayContext.getReq().getStageRepayApplyList().stream()
                .map(RepayApplyReq.StageRepayApply::getAmount)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(amountList)) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(amountList.stream().mapToInt(Integer::intValue).sum());
    }

    private int checkAndCalcPayToolItemAmount(RepayApplyContext repayContext) {
        if (CollectionUtils.isEmpty(repayContext.getReq().getPayToolList())) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_PAY_TOOL_ERROR);
        }
        for (RepayApplyReq.PayTool payItem : repayContext.getReq().getPayToolList()) {
            if (payItem.getPayType() == null || StringUtils.isBlank(payItem.getPayInstrumentNo())) {
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_PAY_TOOL_ERROR);
            }
            if (payItem.getPayAmount() <= 0) {
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_AMOUNT_CAN_NOT_BE_LESS_THAN_ZERO);
            }
        }
        return repayContext.getReq().getPayToolList().stream().mapToInt(RepayApplyReq.PayTool::getPayAmount).sum();
    }
}
