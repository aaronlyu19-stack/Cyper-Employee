package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.deduct.DeductService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * @description: 执行扣款
 * @author: wuqingwu
 * @create: 2023/09/11 13:48
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170021)
public class RepayApplyBizFlowPH170021ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private IDeductBillService deductBillService;


    @Autowired
    private DeductService deductService;


    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170021;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        String currentDeductBillNo = repayContext.getBo().getCurrentDeductBillNo();
        BaseDeductBill currentDeductBill = deductBillService.getDeductBillByDeductBillNo(currentDeductBillNo);
        if (currentDeductBill.getDeductStatus().isDeductFinished()) {
            return createPausedProcessResult(String.format(ErrorCode.DEDUCT_BILL_SEQUENCES_EXCEPTION.getMsg(), currentDeductBill.getDeductBillNo()));
        }

        currentDeductBill.fetchExtInfo().setStageOrderWrapperList(repayContext.getStageOrderWrapperList());
        if(currentDeductBill.getPayChannel().isPayment() && PayType.DEBIT_CARD.name().equals(currentDeductBill.getPayType().name())){
            Optional<PayToolItem> cardPayToolItem = repayContext.getBo().getPayToolItemList().stream().filter(payToolItem -> payToolItem.getPayType() == PayType.DEBIT_CARD).findFirst();
            if(cardPayToolItem.isPresent() && StringUtils.isNotBlank(cardPayToolItem.get().fetchExtInfoMap().get(CommonConst.AUTH_CODE))){
                currentDeductBill.fetchExtInfo().setAuthCode(cardPayToolItem.get().fetchExtInfoMap().get(CommonConst.AUTH_CODE));
            }
        }
        currentDeductBill.fetchExtInfo().setBizSerial(repayContext.getBizSerial());
        currentDeductBill.fetchExtInfo().setStageOrderWrapperList(repayContext.getStageOrderWrapperList());
        deductService.doDeducting(currentDeductBill);
        return createSuccessProcessResult();
    }
}
