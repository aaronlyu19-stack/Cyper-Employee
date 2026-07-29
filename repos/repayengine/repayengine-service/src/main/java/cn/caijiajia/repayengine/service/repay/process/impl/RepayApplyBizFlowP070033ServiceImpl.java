package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 扣款后处理准备
 * @author liMingLiang
 * @date 2020/4/1
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070033ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070033;
    }

    @Override
    public void destroy() {
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayContext repayContext = processContext.getRequestParam();
        if (!(repayContext instanceof RepayApplyContext)) {
            return;
        }
        String currentDeductBillNo = ((RepayApplyContext) repayContext).getBo().getCurrentDeductBillNo();
        DeductBill deductBill = deductBillService.getByDeductBillNo(currentDeductBillNo);
        boolean dockingOnlyIncome = deductBill.getDeductStatus() == DeductStatus.DEDUCT_SUCCESS && configFunctions.dadiAsset(deductBill.getAssetBank());
        processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_DOCKING_ONLY_INCOME, dockingOnlyIncome);
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
