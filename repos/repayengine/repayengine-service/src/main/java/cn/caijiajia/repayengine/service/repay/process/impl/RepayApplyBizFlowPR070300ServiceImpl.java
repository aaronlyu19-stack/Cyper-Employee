package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 是否需要先资方入账决策
 * @author: wuqingwu
 * @create: 2022/07/11 17:37
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR070300)
public class RepayApplyBizFlowPR070300ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR070300;
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayContext repayContext = processContext.getRequestParam();
        if (!(repayContext instanceof RepayApplyContext)) {
            return;
        }
        String currentDeductBillNo = ((RepayApplyContext) repayContext).getBo().getCurrentDeductBillNo();
        DeductBill deductBill = deductBillService.getByDeductBillNo(currentDeductBillNo);
        boolean dockingOnlyIncome = deductBill.getDeductStatus() == DeductStatus.DEDUCT_SUCCESS && configFunctions.needFundIncomeEarly(deductBill.getAssetBank(),deductBill.fetchExtInfo().getAssetId());
        processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_DOCKING_ONLY_INCOME, dockingOnlyIncome);
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
