package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.deduct.dto.RepaymentBillSeqStorage;
import cn.caijiajia.repayengine.service.deduct.util.DeductBillDeductibleSelector;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @description: 扣款前置
 * @author: wuqingwu
 * @create: 2024/04/09 13:50
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170015)
public class RepayApplyBizFlowPE170015ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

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
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170015;
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayApplyContext repayContext = (RepayApplyContext) processContext.getRequestParam();
        List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repayContext.getBo().getCurrentRepaymentBillNo());
        RepaymentBillSeqStorage.DeductBillSeqStorage deductBillSeqStorage = DeductBillDeductibleSelector.calcDeductBillSeqStorageDeductible(deductBillList);

        if (deductBillSeqStorage != null) {
            String currentDeductBillNo = deductBillSeqStorage.getDeductBillNo();
            processContext.getFacts().put(BizFlowConstants.DEDUCT_FINISHED, false);
            repayContext.getBo().setCurrentDeductBillNo(currentDeductBillNo);
            deductBillService.updateStatus(currentDeductBillNo, DeductStatus.PRE_DEDUCT, DeductStatus.PRE_DEDUCT.getCaption(), CommonConst.REPAY_ENGINE);

        } else {
            processContext.getFacts().put(BizFlowConstants.DEDUCT_FINISHED, true);
            repayContext.getBo().setCurrentDeductBillNo(null);
        }
    }



    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
