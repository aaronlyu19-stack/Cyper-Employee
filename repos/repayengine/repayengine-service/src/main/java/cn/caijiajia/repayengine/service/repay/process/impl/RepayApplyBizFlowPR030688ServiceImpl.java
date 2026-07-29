package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/06/02 11:03
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR030688)
public class RepayApplyBizFlowPR030688ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);
    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR030688;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e,"重资产订单制获取订单信息「PR030688」发生异常");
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
        //提交的分期信息
        Map<String, StagePlanItem> submitStagePlanItemMap = repayContext.getBo().getStagePlanItemList().stream()
                .collect(Collectors.toMap(StagePlanItem::getStagePlanNo, Function.identity()));
        repayContext.getStageOrderWrapperList().forEach(stageOrderWrapper -> {
            stageOrderWrapper.getStagePlanList().forEach(stagePlan -> {
                stagePlanItemList.add(buildStagePlanItem(stageOrderWrapper, stagePlan,submitStagePlanItemMap.getOrDefault(stagePlan.getStagePlanNo(),new StagePlanItem())));
            });
        });
        //存入订单下所有分期。无实还金额，待试算后更新
        repayContext.getBo().setStagePlanItemList(stagePlanItemList);

        // 如果有处于锁定中的分期，则抛出错误
        for (StagePlanItem stagePlanItem : stagePlanItemList) {
            if (StageOrderStatus.THIRD_PAYING.name().equals(stagePlanItem.getLendStatus())) {
                repayContext.setCode(String.valueOf(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getCode()));
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR);
            }
        }
    }

    private StagePlanItem buildStagePlanItem(StageOrderWrapper stageOrderWrapper, StageOrderWrapper.StagePlan stagePlan,StagePlanItem stagePlanItem) {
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
                .leftAmount(stagePlan.getLeftAmount())
                .bothWarrantyFeeOrder(stageOrderWrapper.getBothWarrantyFeeOrder())
                .build();
    }
}
