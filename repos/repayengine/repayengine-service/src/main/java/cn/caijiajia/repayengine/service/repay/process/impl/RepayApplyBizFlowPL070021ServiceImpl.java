package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductBillType;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.clearing.IClearingService;
import cn.caijiajia.repayengine.service.deduct.DeductService;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @description: 轻资产发起扣款节点
 * @author: wuqingwu
 * @create: 2021/08/02 13:48
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPL070021ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private DeductService deductService;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private IRepayCommonTrialService repayTrialService;

    @Autowired
    private IClearingService iClearingService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PL070021;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        String currentDeductBillNo = repayContext.getBo().getCurrentDeductBillNo();
        BaseDeductBill currentDeductBill = deductBillService.getDeductBillByDeductBillNo(currentDeductBillNo);
        List<BaseDeductBill> deductBillList = deductBillService.getDeductBillList(repayContext.getBo().getRepayApplyNo(),repayContext.getSubBizSerial());
        //检查扣款调减
        for (BaseDeductBill deductBill : deductBillList) {
            //检查当前还款记录下是否有本息单尚且没有扣款

            if (deductBill.getDeductBillNo().equals(currentDeductBillNo)) {
                continue;
            }
            //只有与其处于同一个还款单维度下的扣款单进行判断
            if (!deductBill.getRepaymentBillNo().equals(currentDeductBill.getRepaymentBillNo())) {
                continue;
            }
            if (DeductBillType.PRINCIPAL_INTEREST.equals(deductBill.getDeductBillType()) && !deductBill.getDeductStatus().isDeductFinished()) {
                return createPausedProcessResult(String.format(ErrorCode.DEDUCT_BILL_SEQUENCES_EXCEPTION.getMsg(), deductBill.getDeductBillNo()));
            }
            //如果还款单类型有与其类型相同的，则序号比其小的必须先扣款结束(Normal单),如果前序扣款单失败，则当前扣款单也必须置为废弃
            if (deductBill.getDeductSeqNo() < currentDeductBill.getDeductSeqNo() && !DeductStatus.DEDUCT_SUCCESS.equals(deductBill.getDeductStatus())) {
                deductBillService.updateFailureAmountAndStatusAndExtInfo(currentDeductBill.getDeductBillNo(), DeductStatus.ABORTED, deductBill.fetchExtInfo());
                return createSuccessProcessResult();
            }
        }
        //扣款流程
        deductService.doDeducting(currentDeductBill);
        return createSuccessProcessResult();
    }
}
