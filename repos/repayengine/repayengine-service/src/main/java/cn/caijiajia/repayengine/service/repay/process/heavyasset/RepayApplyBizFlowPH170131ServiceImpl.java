package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.IncomeBillStatusEnum;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.repayment.IncomeBillExtInfo;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentIncomeBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.performer.impl.BankGateWayRepayPerformerImpl;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentIncomeBillService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 客账入账前入资账
 * @author: wuqingwu
 * @create: 2024/04/19 15:26
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170131)
public class RepayApplyBizFlowPH170131ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private BankGateWayRepayPerformerImpl bankGateWayRepayPerformer;

    @Autowired
    private IRepaymentIncomeBillService repaymentIncomeBillService;
    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170131;
    }
    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<DeductBill> successDeductBillList = deductBillService.getByRepaymentBillNo(repayApplyBo.getCurrentRepaymentBillNo()).stream()
                .filter(item -> item.getDeductStatus() == DeductStatus.DEDUCT_SUCCESS)
                .collect(Collectors.toList());
        //资方扣款则不需要处理，不存在既有DOCKING也有PAYMENT
        List<DeductBill> fundDeductBillList = successDeductBillList.stream().filter(item -> item.getPayChannel().isDocking()).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(fundDeductBillList)){
            repaymentIncomeBillService.updateByIncomeBillNo(repayApplyBo.getCurrentIncomeBillNo(),
                    RepaymentIncomeBill.builder().incomeStatus(IncomeBillStatusEnum.INCOMING)
                            .extInfo(IncomeBillExtInfo.builder().deductBillNo(fundDeductBillList.get(0).getDeductBillNo()).build())
                            .build());
            return createSuccessProcessResult();
        }

        successDeductBillList.sort(Comparator.comparing(DeductBill::getDeductSeqNo).thenComparing(DeductBill::getDeductBillNo));
        DeductBill deductBill = successDeductBillList.get(0);
        // docking的还款接口，此处仅用于资方入账，此处无还款功能
        RepayQueryResult result = bankGateWayRepayPerformer.doFundIncome(deductBill, repayApplyBo.getRepayWay());
        if (result.getResult() != RepayQueryResult.RepayResult.SUCCESS) {
            return createPausedProcessResult("资方入账状态异常:" + result.getResult());
        }
        repaymentIncomeBillService.updateByIncomeBillNo(repayApplyBo.getCurrentIncomeBillNo(),
                RepaymentIncomeBill.builder().incomeStatus(IncomeBillStatusEnum.INCOMING)
                        .extInfo(IncomeBillExtInfo.builder().deductBillNo(deductBill.getDeductBillNo()).build())
                        .build());
        return createSuccessProcessResult();
    }
}
