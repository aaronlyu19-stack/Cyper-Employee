package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.productconfig.feignclient.service.ProductMappingService;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @desc：TODO @date：2019-08-02 15:35
 * @author：lujie
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP030686S1ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private LoanCoreQueryService loanCoreQueryService;

    @Autowired
    private ProductMappingService productMappingService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P030686S1;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        List<String> stageOrderNoList = repayContext.getBo().getStagePlanItemList().stream()
            .map(StagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList());

        List<StageOrderWrapper> stageOrderWrapperList = repayContext.getStageOrderWrapperList();
        if (CollectionUtils.isEmpty(stageOrderWrapperList)) {
            return createErrorProcessResult(ErrorCode.REPAY_STAGE_PLAN_NOT_FOUND.getMsg());
        }
        if (stageOrderNoList.size() != stageOrderWrapperList.size()) {
            return createErrorProcessResult(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getMsg());
        }

        List<StagePlanItem> stagePlanItemList = Lists.newArrayList();
        stageOrderWrapperList.forEach(stageOrderWrapper -> {
            stageOrderWrapper.getStagePlanList().stream().forEach(stagePlanItem -> {
                StagePlanItem stagePlan = buildStagePlanItem(stageOrderWrapper, stagePlanItem);
                stagePlanItemList.add(stagePlan);
            });
        });
        // 如果有处于锁定中的分期，则抛出错误
        if (stagePlanItemList.stream()
            .filter(stagePlanItem -> StageOrderStatus.THIRD_PAYING.name().equals(stagePlanItem.getLendStatus()))
            .count() > 0) {
            return createErrorProcessResult(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getMsg());
        }
        repayContext.getBo().setStagePlanItemList(stagePlanItemList);

        return createSuccessProcessResult();

    }

    private StagePlanItem buildStagePlanItem(StageOrderWrapper stageOrderWrapper,
        StageOrderWrapper.StagePlan stagePlanItem) {
        return StagePlanItem.builder().stageOrderNo(stageOrderWrapper.getOrderNo())
            .contractNo(stageOrderWrapper.getContractNo()).businessType(stageOrderWrapper.getBusinessType())
            .billCycle(stageOrderWrapper.getBillCycle()).billStatus(stageOrderWrapper.getBillStatus())
            .product(stageOrderWrapper.getProduct()).channel(stageOrderWrapper.getChannel())
            .assetBank(stageOrderWrapper.getBank()).firstInterestDate(stageOrderWrapper.getFirstInterestDate())
            .repaymentDate(stagePlanItem.getRepaymentDate()).stageOrderNo(stageOrderWrapper.getOrderNo())
            .stagePlanNo(stagePlanItem.getStagePlanNo()).stageNo(stagePlanItem.getStageNo().shortValue())
            .lendStatus(stagePlanItem.getLendStatus())

            .amount(stagePlanItem.getAmount())
            .principalFee(IntegerUtil.add(stagePlanItem.getPrincipal(), stagePlanItem.getFee()))
            .principal(stagePlanItem.getPrincipal()).fee(stagePlanItem.getFee())
            .warrantyFee(stagePlanItem.getWarrantyFee()).lateFee(stagePlanItem.getLateFee())
            .interest(stagePlanItem.getInterest()).earlySettleFee(stagePlanItem.getEarlySettleFee())

            .leftAmount(stagePlanItem.getLeftAmount())
            .leftPrincipalFee(IntegerUtil.add(stagePlanItem.getLeftPrincipal(), stagePlanItem.getLeftFee()))
            .leftPrincipal(stagePlanItem.getLeftPrincipal()).leftFee(stagePlanItem.getLeftFee())
            .leftWarrantyFee(stagePlanItem.getLeftWarrantyFee()).leftLateFee(stagePlanItem.getLeftLateFee())
            .leftInterest(stagePlanItem.getLeftInterest()).leftEarlySettleFee(stagePlanItem.getLeftEarlySettleFee())
            .build();
    }
}
