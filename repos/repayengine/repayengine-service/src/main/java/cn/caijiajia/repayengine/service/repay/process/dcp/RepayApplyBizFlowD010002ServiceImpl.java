package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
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

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowD010002ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_D010002;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            //检查用户支付方式，,并获取所有支付工具的实支付金额总额
            Integer totalPayToolAmt = calculatorPayToolItemAmount(repayContext);

            //检查用户还款金额
            if (IntegerUtil.add(totalPayToolAmt, -1 * IntegerUtil.valueof(repayContext.getReq().getRepayAmount())) != 0) {
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_APPLY_SUBMIT_AMOUNT_ERROR, repayContext.getReq().getRepayAmount(), totalPayToolAmt);
            }

        } catch (Exception cce) {
            repayContext.setMessage(cce.getMessage());
            RE_LOG.warn(cce, "验证还款申请数据「D010002」异常");
            return createErrorProcessResult(repayContext.getMessage());
        }
        return createSuccessProcessResult();
    }

    private Integer calculatorPayToolItemAmount(RepayApplyContext repayContext) {
        for (RepayApplyReq.PayTool payItem : repayContext.getReq().getPayToolList()) {
            if (payItem.getPayAmount() <= 0) {
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_AMOUNT_CAN_NOT_BE_LESS_THAN_ZERO);
            }
        }
        //如果只是优惠券的方式还款，则暂时不支持
        Map<PayType, Long> payTypeCounter = repayContext.getReq().getPayToolList().stream()
                .collect(Collectors.groupingBy(RepayApplyReq.PayTool::getPayType, Collectors.counting()));
        Set<PayType> withOutCouponPayTypeSet = payTypeCounter.keySet();
        withOutCouponPayTypeSet.remove(PayType.COUPON_PAY);
        withOutCouponPayTypeSet.remove(PayType.DEDUCT_PAY);
        if (CollectionUtils.isEmpty(withOutCouponPayTypeSet)) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_PAY_TYPE_COUPON_ONLY_NOT_SUPPORT);
        }
        return repayContext.getReq().getPayToolList().stream().mapToInt(RepayApplyReq.PayTool::getPayAmount).sum();
    }
}
