package cn.caijiajia.repayengine.service.repay.process.heavyasset;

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
import cn.caijiajia.repayengine.service.deduct.DeductService;
import cn.caijiajia.repayengine.service.deduct.dto.RepaymentBillSeqStorage;
import cn.caijiajia.repayengine.service.deduct.util.DeductBillDeductibleSelector;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 扣款单前置选择
 *
 * @author limingliang
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070010S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private DeductService deductService;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;
    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070010S3;
    }

    @Override
    public void destroy() {

    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayApplyContext repayContext = (RepayApplyContext) processContext.getRequestParam();
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo());
        RepaymentBillSeqStorage.DeductBillSeqStorage deductBillSeqStorage = DeductBillDeductibleSelector.calcDeductBillSeqStorageDeductible(deductBillList);

        //添加还款视图埋点
        repayFlowTraceProxy.dealRepayDeduct(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());
        repayFlowTraceProxy.deductSelect(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());

        if (deductBillSeqStorage != null) {
            String currentDeductBillNo = deductBillSeqStorage.getDeductBillNo();
            DeductBill currentDeductBill = deductBillList.stream()
                    .filter(deductBill -> StringUtils.equals(currentDeductBillNo, deductBill.getDeductBillNo()))
                    .findFirst()
                    .orElseThrow(() -> REExceptionUtils.newClientException(ErrorCode.REPAY_APPLY_NOT_DEDUCT_BILL));

            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_DEDUCT_FINISHED, false);
            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_CURRENT_DEDUCT_BILL_TYPE, currentDeductBill.getDeductBillType().name());
            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_THREE_PARTY_SPLIT_ACCOUNT, currentDeductBill.fetchExtInfo().getMultiShare());
            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_PAYMENT_DEDUCT_FOR_FAILED, currentDeductBill.fetchExtInfo().getPaymentDeductForFailed());
            repayContext.getBo().setCurrentDeductBillNo(deductBillSeqStorage.getDeductBillNo());

            deductBillService.updateStatus(currentDeductBillNo, DeductStatus.PRE_DEDUCT, DeductStatus.PRE_DEDUCT.getCaption(), CommonConst.REPAY_ENGINE);

        } else {
            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_DEDUCT_FINISHED, true);
            processContext.getFacts().remove(CommonConst.BIZ_FACTS_KEY_CURRENT_DEDUCT_BILL_TYPE);
            processContext.getFacts().remove(CommonConst.BIZ_FACTS_KEY_THREE_PARTY_SPLIT_ACCOUNT);
            processContext.getFacts().remove(CommonConst.BIZ_FACTS_KEY_PAYMENT_DEDUCT_FOR_FAILED);
            repayContext.getBo().setCurrentDeductBillNo(null);
        }
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }

}
