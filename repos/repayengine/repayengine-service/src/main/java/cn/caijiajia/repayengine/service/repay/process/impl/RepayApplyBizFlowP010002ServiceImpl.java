package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.impl.repay.RepayApplySubmitServiceImpl;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @desc：TODO
 * @date：2019-08-02 15:35
 * @author：lujie
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP010002ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private RepayApplySubmitServiceImpl RepayApplySubmitService;


    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P010002;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            //检查多订单还款情况
//            checkStageOrderList(repayContext);//此方法无具体有价值逻辑，去掉。by wqw 2021年08月02日15:28:30

            //检查涉案分期,并获取所有分期的应还款金额总额
            Integer totalStagePlanAmt = calculatorStagePlanItemAmount(repayContext);
            //检查用户支付方式，,并获取所有支付工具的实支付金额总额
            Integer totalPayToolAmt = calculatorPayToolItemAmount(repayContext);

            //检查用户还款金额
            if (IntegerUtil.add(totalStagePlanAmt, -1 * IntegerUtil.valueof(repayContext.getReq().getRepayAmount())) != 0) {
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_APPLY_SUBMIT_AMOUNT_ERROR, repayContext.getReq().getRepayAmount(), totalStagePlanAmt);
            }
            if (IntegerUtil.add(totalPayToolAmt, -1 * IntegerUtil.valueof(repayContext.getReq().getRepayAmount())) != 0) {
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_APPLY_SUBMIT_AMOUNT_ERROR, repayContext.getReq().getRepayAmount(), totalPayToolAmt);
            }

        } catch (CjjClientException | CjjServerException cce) {
            repayContext.setMessage(cce.getMessage());
            RE_LOG.warn(cce, "验证还款申请数据异常");
            return createErrorProcessResult(repayContext.getMessage());
        }
        return createSuccessProcessResult();
    }

    /**
     * 还款类型及对应的分期订单校验
     *
     * @param repayContext
     * @return 分期还款金额总额
     */
    private Integer calculatorStagePlanItemAmount(RepayApplyContext repayContext) {
        List<RepayApplyReq.StageRepayApply> stagePlanItemList = repayContext.getReq().getStageRepayApplyList();
        switch (repayContext.getReq().getRepayCategory()) {
            case STAGE:
                if (CollectionUtils.isEmpty(stagePlanItemList)) {
                    throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_COUNT_ERROR);
                }

                for (RepayApplyReq.StageRepayApply stageRepayApply : stagePlanItemList) {
                    if (stageRepayApply.getAmount() < 0) {
                        throw REExceptionUtils.newClientException(ErrorCode.REPAY_AMOUNT_CAN_NOT_BE_LESS_THAN_ZERO);
                    }
                }
                return repayContext.getReq().getStageRepayApplyList().stream().mapToInt(RepayApplyReq.StageRepayApply::getAmount).sum();
            case BILL:
                //账期制还款不允许用户指定分期，具体还款期数由算费计算得出
                if (CollectionUtils.isNotEmpty(stagePlanItemList)) {
                    //还享花提前结清流程修改为支付传入指定分期，用分期进行锁定
                    //throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_COUNT_ERROR);
                }
                return repayContext.getReq().getRepayAmount();
            default:
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_APPLY_SUBMIT_TYPE_ERROR);
        }
    }


    /**
     * 由于应用 loan 的限制，暂时不支持多笔订单还款，故 repayengine 暂时只支持还款请求为单个订单
     */
//    private void checkStageOrderList(RepayApplyContext repayContext) {
//        if (CollectionUtils.isEmpty(repayContext.getReq().getStageRepayApplyList())) {
//            return;
//        }
//
//        // 纯微信支付可支持多个订单，因为微信不存在部分成功的场景
//        if (CollectionUtils.size(repayContext.getReq().getPayToolList()) == 1
//                && PayType.WECHAT_PAY.equals(repayContext.getReq().getPayToolList().get(0).getPayType())) {
//            return;
//        }
//
//        // 线下还款可支持多个订单，因为微信不存在部分成功的场景
//        if (CollectionUtils.size(repayContext.getReq().getPayToolList()) == 1
//                && PayType.AO_OFFLINE_PAY.equals(repayContext.getReq().getPayToolList().get(0).getPayType())) {
//            return;
//        }
//
//        // 账期类，比如还享花支持多订单还款
//        if (RepayCategory.isBill(repayContext.getReq().getRepayCategory())) {
//            return;
//        }
//    }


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
        if (withOutCouponPayTypeSet.size() == 0) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_PAY_TYPE_COUPON_ONLY_NOT_SUPPORT);
        }
        return repayContext.getReq().getPayToolList().stream().mapToInt(RepayApplyReq.PayTool::getPayAmount).sum();
    }
}
