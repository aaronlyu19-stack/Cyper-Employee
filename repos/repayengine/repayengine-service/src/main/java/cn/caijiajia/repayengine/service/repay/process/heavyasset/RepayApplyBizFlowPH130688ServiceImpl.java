package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.loan.impl.LoanCoreQueryServiceImpl;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: 订单信息初始化
 * @author: wuqingwu
 * @create: 2023/08/23 16:38
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH130688)
public class RepayApplyBizFlowPH130688ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    private static final RELog RE_LOG = RELog.of(log);
    @Autowired
    private LoanCoreQueryServiceImpl loanCoreQueryService;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH130688;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            List<String> stageOrderNoList = calcOrderList(repayContext.getReq().getStageRepayApplyList());
            //获取核心订单明细
            List<StageOrderWrapper> stageOrderWrapperList = loanCoreQueryService.listStageOrderWrapper(repayContext.getUid(), stageOrderNoList,
                    null, ContractQueryRangeEnum.BNP.getRange(), null, null, null);
            //校验订单信息
            checkStageOrderWrapper(Sets.newHashSet(stageOrderNoList), stageOrderWrapperList);

            repayContext.setStageOrderWrapperList(stageOrderWrapperList);

            dealProcess(repayContext);

        } catch (CjjClientException | CjjServerException ce) {
            RE_LOG.warn(ce, "初始化订单信息「PH130688」发生异常");
            repayContext.setMessage(ce.getMessage());
            return createErrorProcessResult(ce.getMessage());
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

    private StagePlanItem buildStagePlanItem(StageOrderWrapper stageOrderWrapper, StageOrderWrapper.StagePlan stagePlan,StagePlanItem stagePlanItem) {
        return StagePlanItem.builder()
                .stageOrderNo(stageOrderWrapper.getStageOrderNo())
                .businessType(stageOrderWrapper.getBusinessType())
                .billStatus(stageOrderWrapper.getBillStatus())
                .product(stageOrderWrapper.getProduct())
                .channel(stageOrderWrapper.getChannel())
                .loanSubject(stageOrderWrapper.getLoanSubject())
                .assetBank(stageOrderWrapper.getBank())
                .assetId(stageOrderWrapper.getAssetId())
                .firstInterestDate(stageOrderWrapper.getFirstInterestDate())
                .negotiateOrder(stageOrderWrapper.getNegotiateOrder())
                .repaymentDate(stagePlan.getRepaymentDate())
                .stagePlanNo(stagePlan.getStagePlanNo())
                .stageNo(stagePlan.getStageNo().shortValue())
                .lendStatus(stagePlan.getLendStatus())
                .exceedStatus(stagePlan.getExceedStatus())
                .workOrderPrincipalDownAmount(stagePlan.getWorkOrderPrincipalDownAmount())
                .workOrderFeeDownAmount(stagePlan.getWorkOrderFeeDownAmount())
                .workOrderInterestDownAmount(stagePlan.getWorkOrderInterestDownAmount())
                .workOrderLateFeeDownAmount(stagePlan.getWorkOrderLateFeeDownAmount())
                .workOrderWarrantyFeeDownAmount(stagePlan.getWorkOrderWarrantyFeeDownAmount())
                .workOrderEarlySettleFeeDownAmount(stagePlan.getWorkOrderEarlySettleFeeDownAmount())
                .workOrderAmcFeeDownAmount(stagePlan.getWorkOrderAmcFeeDownAmount())
                .amount(stagePlanItem.getAmount())
                .leftAmount(stagePlan.getLeftAmount())
                .bothWarrantyFeeOrder(stageOrderWrapper.getBothWarrantyFeeOrder())
                .amcCode(stageOrderWrapper.getAmcCode())
                .build();
    }


    private void checkStageOrderWrapper(Set<String> stageOrderNoSet, List<StageOrderWrapper> stageOrderWrapperList) {
        if (CollectionUtils.isEmpty(stageOrderWrapperList) || stageOrderNoSet.size() != stageOrderWrapperList.size()) {
            throw REExceptionUtils.newClientException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
        }
        for (StageOrderWrapper stageOrderWrapper : stageOrderWrapperList) {
            stageOrderNoSet.remove(stageOrderWrapper.getStageOrderNo());
        }
        if (CollectionUtils.isNotEmpty(stageOrderNoSet)) {
            throw REExceptionUtils.newClientException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
        }
    }

    private List<String> calcOrderList(List<RepayApplyReq.StageRepayApply> stageRepayApplyList) {
        return stageRepayApplyList.stream().map(RepayApplyReq.StageRepayApply::getStageOrderNo).distinct().collect(Collectors.toList());
    }
}
