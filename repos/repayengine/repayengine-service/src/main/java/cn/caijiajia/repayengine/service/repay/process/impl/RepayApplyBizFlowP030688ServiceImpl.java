package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 重资产获取订单信息
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP030688ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private LoanClient loanClient;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P030688;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        List<String> stageOrderNoList = repayContext.getBo().getStagePlanItemList().stream().map(StagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList());
        //查询订单信息
        List<StageOrderWrapper> stageOrderWrapperList = loanClient.getOrderDetailNoActByConditions(
                repayContext.getUid(), null, stageOrderNoList, null);
        if (CollectionUtils.isEmpty(stageOrderWrapperList)) {
            return createErrorProcessResult(ErrorCode.REPAY_STAGE_PLAN_NOT_FOUND.getMsg());
        }
        if (stageOrderNoList.size() != stageOrderWrapperList.size()) {
            return createErrorProcessResult(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getMsg());
        }

        List<StageOrderWrapper> stageOrderWrappers = filterStageOrderWrapperList(repayContext.getReq().getStageRepayApplyList(), stageOrderWrapperList);

        List<StagePlanItem> stagePlanItemList = Lists.newArrayList();
        stageOrderWrappers.forEach(stageOrderWrapper -> {
            stageOrderWrapper.getStagePlanList()
                    .forEach(stagePlanItem -> {
                                StagePlanItem stagePlan = buildStagePlanItem(stageOrderWrapper, stagePlanItem);
                                stagePlanItemList.add(stagePlan);
                            }
                    );
        });
        //如果有处于锁定中的分期，则抛出错误
        List<StagePlanItem> thirdPayingStagePlanItemList = Lists.newArrayList();
        stagePlanItemList.forEach(stagePlanItem -> {
            if (StageOrderStatus.THIRD_PAYING.name().equals(stagePlanItem.getLendStatus())) {
                thirdPayingStagePlanItemList.add(stagePlanItem);
            }
        });


        repayContext.getBo().setStagePlanItemList(stagePlanItemList);
        if (CollectionUtils.isNotEmpty(thirdPayingStagePlanItemList)) {
            repayContext.setCode(String.valueOf(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getCode()));
            return createErrorProcessResult(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getMsg());
        }
        return createSuccessProcessResult();
    }

    private List<StageOrderWrapper> filterStageOrderWrapperList(List<RepayApplyReq.StageRepayApply> stageRepayTrialList, List<StageOrderWrapper> orderWrappers) {
        List<StageOrderWrapper> orderWrapperList = Lists.newArrayList();
        Map<String, StageOrderWrapper> stageOrderWrapperMap = orderWrappers.stream().collect(Collectors.toMap(StageOrderWrapper::getOrderNo, Function.identity()));
        Map<String, List<RepayApplyReq.StageRepayApply>> stageOrderListMap = stageRepayTrialList.stream().collect(Collectors.groupingBy(RepayApplyReq.StageRepayApply::getStageOrderNo));

        // 根据入参过滤出所需的分期信息
        stageOrderListMap.forEach((orderNo, stageRepayTrials) -> {
            Map<String, RepayApplyReq.StageRepayApply> stageRepayApplyMap = stageRepayTrials.stream().collect(Collectors.toMap(RepayApplyReq.StageRepayApply::getStagePlanNo, Function.identity()));
            StageOrderWrapper stageOrderWrapper = stageOrderWrapperMap.get(orderNo);
            List<StageOrderWrapper.StagePlan> requestStagePlan = Lists.newArrayList();
            stageOrderWrapper.getStagePlanList().forEach(stagePlan -> {
                RepayApplyReq.StageRepayApply stageRepayApply = stageRepayApplyMap.get(stagePlan.getStagePlanNo());
                if (stageRepayApply == null) {
                    return;
                }
                stagePlan.setAmount(stageRepayApply.getAmount());
                requestStagePlan.add(stagePlan);
            });
            stageOrderWrapper.setStagePlanList(requestStagePlan);
            orderWrapperList.add(stageOrderWrapper);
        });
        return orderWrapperList;
    }


    private StagePlanItem buildStagePlanItem(StageOrderWrapper stageOrderWrapper, StageOrderWrapper.StagePlan stagePlanItem) {
        return StagePlanItem.builder()
                .stageOrderNo(stageOrderWrapper.getOrderNo())
                .businessType(stageOrderWrapper.getBusinessType())
                .billStatus(stageOrderWrapper.getBillStatus())
                .product(stageOrderWrapper.getProduct())
                .channel(stageOrderWrapper.getChannel())
                .assetBank(stageOrderWrapper.getBank())
                .assetId(stageOrderWrapper.getAssetId())
                .firstInterestDate(stageOrderWrapper.getFirstInterestDate())
                .repaymentDate(stagePlanItem.getRepaymentDate())
                .stagePlanNo(stagePlanItem.getStagePlanNo())
                .stageNo(stagePlanItem.getStageNo().shortValue())
                .lendStatus(stagePlanItem.getLendStatus())
                .exceedStatus(stagePlanItem.getExceedStatus())

                .amount(stagePlanItem.getAmount())
                .principalFee(IntegerUtil.add(stagePlanItem.getPrincipal(), stagePlanItem.getFee()))
                .principal(stagePlanItem.getPrincipal())
                .fee(stagePlanItem.getFee())
                .warrantyFee(stagePlanItem.getWarrantyFee())
                .lateFee(stagePlanItem.getLateFee())
                .interest(stagePlanItem.getInterest())
                .earlySettleFee(stagePlanItem.getEarlySettleFee())

                .leftAmount(stagePlanItem.getLeftAmount())
                .leftPrincipalFee(IntegerUtil.add(stagePlanItem.getLeftPrincipal(), stagePlanItem.getLeftFee()))
                .leftPrincipal(stagePlanItem.getLeftPrincipal())
                .leftFee(stagePlanItem.getLeftFee())
                .leftWarrantyFee(stagePlanItem.getLeftWarrantyFee())
                .leftLateFee(stagePlanItem.getLeftLateFee())
                .leftInterest(stagePlanItem.getLeftInterest())
                .leftEarlySettleFee(stagePlanItem.getLeftEarlySettleFee())

                .workOrderFeeDownAmount(stagePlanItem.getWorkOrderFeeDownAmount())
                .workOrderInterestDownAmount(stagePlanItem.getWorkOrderInterestDownAmount())
                .workOrderLateFeeDownAmount(stagePlanItem.getWorkOrderLateFeeDownAmount())
                .workOrderWarrantyFeeDownAmount(stagePlanItem.getWorkOrderWarrantyFeeDownAmount())
                .build();
    }
}

