package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.service.repaymentbill.dto.RepaymentBillSeqBo;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillSelector;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 筛选还款单
 * @author: wuqingwu
 * @create: 2024/04/08 17:24
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170005)
public class RepayApplyBizFlowPE170005ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private IRepaymentBillService repaymentBillService;

    @Autowired
    private IRepayApplyService repayApplyService;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170005;
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayApplyBo repayApplyBo = ((RepayApplyContext) processContext.getRequestParam()).getBo();
        repayApplyBo.setInComeComponentList(null);

        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo());
        RepaymentBillSeqBo repaymentBillSeqBo = RepaymentBillSelector.calcRepaymentBillSeqBo(repayApplyBo.getRepaymentBillHandleForDcpList(),deductBillList);
        if(repaymentBillSeqBo != null){
            processContext.getFacts().put(BizFlowConstants.REPAY_FINISHED, false);
            repayApplyBo.setCurrentRepaymentBillNo(repaymentBillSeqBo.getRepaymentBillNo());
            return;
        }

        processContext.getFacts().put(BizFlowConstants.REPAY_FINISHED, true);
        repayApplyBo.setCurrentRepaymentBillNo(null);

        //如果存在未处理的还款单。则置为废弃
        List<RepaymentBill> repaymentBillList = repaymentBillService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo(), false);
        List<RepaymentBill> initRepaymentBillList = repaymentBillList.stream().filter(item -> item.getRepayStatus().isInit()).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(initRepaymentBillList)){
            initRepaymentBillList.forEach(repaymentBill -> {
                repaymentBillService.updateStatus(repaymentBill.getRepaymentBillNo(), RepayStatus.INIT_ABORT,RepayStatus.INIT_ABORT.getCaption(),CommonConst.REPAY_ENGINE);
            });
        }

        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo(), false);
        if (!repayApply.getRepayStatus().isFinished()) {
            Integer repaySuccessAmt = deductBillList.stream().mapToInt(DeductBill::getRealDeductAmount).sum();
            Integer repayFailureAmt = Math.max(repayApply.getRepayAmount() - repaySuccessAmt,0);
            RepayStatus repayStatus = repaySuccessAmt == 0 ? RepayStatus.FAILURE : (repayFailureAmt == 0 ? RepayStatus.SUCCESS : RepayStatus.PART_SUCCESS);
            repayApplyService.updateRepayApplyAmountAndStatus(repayApplyBo.getRepayApplyNo(), repayApply.getRepayAmount(), repaySuccessAmt, repayStatus);
        }
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();

    }





}
