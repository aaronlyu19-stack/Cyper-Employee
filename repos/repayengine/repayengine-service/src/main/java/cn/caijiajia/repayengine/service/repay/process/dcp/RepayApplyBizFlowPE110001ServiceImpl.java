package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @description: 账期制参数校验
 * @author: wuqingwu
 * @create: 2024/03/29 18:21
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE110001)
public class RepayApplyBizFlowPE110001ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE110001;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            //并获取所有支付工具的实支付金额总额
            Integer totalPayToolAmount = calculatorPayToolItemAmount(repayContext);
            //检查用户还款金额
            if (IntegerUtil.add(totalPayToolAmount, -1 * IntegerUtil.valueof(repayContext.getReq().getRepayAmount())) != 0) {
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_APPLY_SUBMIT_AMOUNT_ERROR, repayContext.getReq().getRepayAmount(), totalPayToolAmount);
            }

        } catch (Exception cce) {
            repayContext.setMessage(cce.getMessage());
            RE_LOG.warn(cce, "验证还款申请数据「PE010002」异常");
            return createErrorProcessResult(repayContext.getMessage());
        }
        return createSuccessProcessResult();
    }


    /**
     * 计算各项金额是否一致
     * 如只有优惠券还款，则拦截
     * @param repayContext
     * @return
     */
    private Integer calculatorPayToolItemAmount(RepayApplyContext repayContext) {
        for (RepayApplyReq.PayTool payItem : repayContext.getReq().getPayToolList()) {
            if (payItem.getPayAmount() <= 0) {
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_AMOUNT_CAN_NOT_BE_LESS_THAN_ZERO);
            }
            if (payItem.getPayType() == null) {
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_PAY_TOOL_ERROR, JSON.toJSONString(payItem));
            }
        }
        //如果只是优惠券的方式还款，则暂时不支持
        Map<PayType, Long> payTypeCounterMap = repayContext.getReq().getPayToolList().stream()
                .collect(Collectors.groupingBy(RepayApplyReq.PayTool::getPayType, Collectors.counting()));
        Set<PayType> withOutCouponPayTypeSet = payTypeCounterMap.keySet();
        withOutCouponPayTypeSet.remove(PayType.COUPON_PAY);
        withOutCouponPayTypeSet.remove(PayType.DEDUCT_PAY);
        if (CollectionUtils.isEmpty(withOutCouponPayTypeSet)) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_PAY_TYPE_COUPON_ONLY_NOT_SUPPORT);
        }
        return repayContext.getReq().getPayToolList().stream().mapToInt(RepayApplyReq.PayTool::getPayAmount).sum();
    }
}
