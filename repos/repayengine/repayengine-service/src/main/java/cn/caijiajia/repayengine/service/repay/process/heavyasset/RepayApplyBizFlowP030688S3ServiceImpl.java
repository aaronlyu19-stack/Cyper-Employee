package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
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
public class RepayApplyBizFlowP030688S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private LoanClient loanClient;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P030688S3;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "重资产获取订单信息「P030688S3」发生异常");
            repayContext.setMessage(e.getMessage());
            throw e;
        }
        return createSuccessProcessResult();
    }

    /**
     * 初始化StagePlanItem
     * 注意：StagePlanItem应尽量精简，避免业务上下文过大。订单详细信息应从StageOrderWrapper获取，避免重复的冗余数据
     */
    private void dealProcess(RepayApplyContext repayContext) {
        List<StagePlanItem> stagePlanItemList = Lists.newArrayList();
        Map<String, StageOrderWrapper> stageOrderWrapperByOrderNoMap = repayContext.getStageOrderWrapperList().stream()
                .collect(Collectors.toMap(StageOrderWrapper::getStageOrderNo, Function.identity()));
        Map<String, StageOrderWrapper.StagePlan> stagePlanMap = repayContext.getStageOrderWrapperList().stream()
                .map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));

        repayContext.getBo().getStagePlanItemList().forEach(stagePlanItem -> {
            StageOrderWrapper stageOrderWrapper = stageOrderWrapperByOrderNoMap.get(stagePlanItem.getStageOrderNo());
            StageOrderWrapper.StagePlan stagePlan = stagePlanMap.get(stagePlanItem.getStagePlanNo());
            stagePlanItemList.add(buildStagePlanItem(stageOrderWrapper, stagePlan, stagePlanItem));
        });
        repayContext.getBo().setStagePlanItemList(stagePlanItemList);

        // 如果有处于锁定中的分期，则抛出错误
        for (StagePlanItem stagePlanItem : stagePlanItemList) {
            if (StageOrderStatus.THIRD_PAYING.name().equals(stagePlanItem.getLendStatus())) {
                repayContext.setCode(String.valueOf(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getCode()));
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR);
            }
        }
    }

    private StagePlanItem buildStagePlanItem(StageOrderWrapper stageOrderWrapper, StageOrderWrapper.StagePlan stagePlan, StagePlanItem stagePlanItem) {
        return StagePlanItem.builder()
                .stageOrderNo(stageOrderWrapper.getStageOrderNo())
                .businessType(stageOrderWrapper.getBusinessType())
                .billStatus(stageOrderWrapper.getBillStatus())
                .product(stageOrderWrapper.getProduct())
                .channel(stageOrderWrapper.getChannel())
                .assetBank(stageOrderWrapper.getBank())
                .assetId(stageOrderWrapper.getAssetId())
                .firstInterestDate(stageOrderWrapper.getFirstInterestDate())
                .repaymentDate(stagePlan.getRepaymentDate())
                .stagePlanNo(stagePlan.getStagePlanNo())
                .stageNo(stagePlan.getStageNo().shortValue())
                .lendStatus(stagePlan.getLendStatus())
                .exceedStatus(stagePlan.getExceedStatus())
                .workOrderFeeDownAmount(stagePlan.getWorkOrderFeeDownAmount())
                .amount(stagePlanItem.getAmount())
                .bothWarrantyFeeOrder(stageOrderWrapper.getBothWarrantyFeeOrder())
                .build();
//                .principalFee(IntegerUtil.add(stagePlan.getPrincipal(), stagePlan.getFee()))
//                .principal(stagePlan.getPrincipal())
//                .fee(stagePlan.getFee())
//                .warrantyFee(stagePlan.getWarrantyFee())
//                .lateFee(stagePlan.getLateFee())
//                .interest(stagePlan.getInterest())
//                .earlySettleFee(stagePlan.getEarlySettleFee())
//
//                .leftAmount(stagePlan.getLeftAmount())
//                .leftPrincipalFee(IntegerUtil.add(stagePlan.getLeftPrincipal(), stagePlan.getLeftFee()))
//                .leftPrincipal(stagePlan.getLeftPrincipal())
//                .leftFee(stagePlan.getLeftFee())
//                .leftWarrantyFee(stagePlan.getLeftWarrantyFee())
//                .leftLateFee(stagePlan.getLeftLateFee())
//                .leftInterest(stagePlan.getLeftInterest())
//                .leftEarlySettleFee(stagePlan.getLeftEarlySettleFee())
//
//                .workOrderFeeDownAmount(stagePlan.getWorkOrderFeeDownAmount())
//                .workOrderInterestDownAmount(stagePlan.getWorkOrderInterestDownAmount())
//                .workOrderLateFeeDownAmount(stagePlan.getWorkOrderLateFeeDownAmount())
//                .workOrderWarrantyFeeDownAmount(stagePlan.getWorkOrderWarrantyFeeDownAmount())
    }
}

