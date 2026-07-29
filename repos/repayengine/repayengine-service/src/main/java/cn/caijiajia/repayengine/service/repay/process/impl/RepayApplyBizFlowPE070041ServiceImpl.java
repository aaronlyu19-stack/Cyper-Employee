package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.assetbank.BankGateWayIncomeNotifyService;
import cn.caijiajia.repayengine.service.assetbank.focusloancore.FocusLoanCoreIncomeNotifyService;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 入账后通知资方
 * @author: wuqingwu
 * @create: 2021/08/16 19:22
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPE070041ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private BankGateWayIncomeNotifyService bankGateWayIncomeNotifyService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070041;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<RepayTrialPlanListComponent> repayTrialPlanListComponentList = repayApplyBo.getRepaymentBillHandleForDcpList().stream()
                .map(RepaymentBillHandleForDcp::fetchUnmergeRepayTrialPlanListComponentList)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        if (repayTrialPlanListComponentList.stream().noneMatch(component -> configFunctions.incomeNotify(component.getAssetBank(), component.getAssetId())
                || configFunctions.focusLoanCore(component.getAssetBank(), component.getAssetId()))) {
            return createSuccessProcessResult();
        }
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo());
        if (deductBillList.stream().noneMatch(deductBill -> deductBill.getDeductStatus() == DeductStatus.RECORD_SUCCESS)) {
            return createSuccessProcessResult();
        }
        try {
            repayApplyBo.setDcpEarlyRepayCurrPlanFlag(repayContext.getDcpEarlyRepayCurrPlanFlag());
            bankGateWayIncomeNotifyService.incomeNotifyToBank(repayApplyBo);
        } catch (Exception e) {
            log.warn("「PE070041」incomeNotifyList处理出现异常",e);
            throw e;
        }
        return createSuccessProcessResult();
    }
}
