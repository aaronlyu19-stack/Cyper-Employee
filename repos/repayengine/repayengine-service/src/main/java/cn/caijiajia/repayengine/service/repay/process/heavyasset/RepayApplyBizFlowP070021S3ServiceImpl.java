package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.deduct.DeductService;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * @author limingliang
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070021S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private DeductService deductService;

    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070021S3;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        String currentDeductBillNo = repayContext.getBo().getCurrentDeductBillNo();
        BaseDeductBill currentDeductBill = deductBillService.getDeductBillByDeductBillNo(currentDeductBillNo);
        currentDeductBill.fetchExtInfo().setStageOrderWrapperList(repayContext.getStageOrderWrapperList());
        if(PayChannel.PAYMENT == (currentDeductBill.getPayChannel()) && PayType.DEBIT_CARD == currentDeductBill.getPayType()){
            Optional<PayToolItem> cardPayToolItem = repayContext.getBo().getPayToolItemList().stream().filter(payToolItem -> payToolItem.getPayType() == PayType.DEBIT_CARD).findFirst();
            if(cardPayToolItem.isPresent() && StringUtils.isNotBlank(cardPayToolItem.get().fetchExtInfoMap().get(CommonConst.AUTH_CODE))){
                currentDeductBill.fetchExtInfo().setAuthCode(cardPayToolItem.get().fetchExtInfoMap().get(CommonConst.AUTH_CODE));
            }
        }
        currentDeductBill.fetchExtInfo().setBizSerial(repayContext.getBizSerial());
        deductService.doDeducting(currentDeductBill);
        return createSuccessProcessResult();
    }
}
