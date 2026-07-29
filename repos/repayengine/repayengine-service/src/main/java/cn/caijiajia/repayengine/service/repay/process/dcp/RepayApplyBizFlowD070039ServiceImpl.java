package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.assetbank.focusloancore.FocusLoanCoreIncomeNotifyService;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.loan.impl.LoanCoreQueryServiceImpl;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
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
 * 入账后入账结果通知资方「小贷+担保」
 */
@SuppressWarnings("DuplicatedCode")
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowD070039ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private FocusLoanCoreIncomeNotifyService focusLoanCoreIncomeNotifyService;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private LoanCoreQueryServiceImpl loanCoreQueryService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_D070039;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        Map<String, RepaymentBillHandleForDcp> repaymentBillHandleForDcpMap = repayApplyBo.getRepaymentBillHandleForDcpList().stream().collect(Collectors.toMap(RepaymentBillHandleForDcp::getRepaymentBillNo, Function.identity()));
        repaymentBillHandleForDcpMap.forEach((repaymentBillNo, repaymentBillHandleForDcp) -> {
            List<RepayTrialPlanListComponent> repayTrialPlanListComponentList = repaymentBillHandleForDcp.fetchUnmergeRepayTrialPlanListComponentList();
            if (repayTrialPlanListComponentList.stream().noneMatch(planListComponent -> configFunctions.focusLoanCore(planListComponent.getAssetBank(), planListComponent.getAssetId()))) {
                return;
            }

            List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repaymentBillNo);
            deductBillList = deductBillList.stream()
                    .filter(item -> item.getDeductStatus() == DeductStatus.RECORD_SUCCESS)
                    .filter(item -> item.getPayType() != PayType.DEDUCT_PAY && item.getPayType() != PayType.COUPON_PAY)
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(deductBillList)) {
                return;
            }
            focusLoanCoreIncomeNotifyService.incomeNotifyFocusLoanCore(deductBillList, repayApplyBo, repayApplyBo.getStagePlanItemList());
        });
        return createSuccessProcessResult();
    }
}
