package cn.caijiajia.repayengine.service.repay.process.impl;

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
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * @desc：TODO
 * @date：2019-08-02 15:35
 * @author：lujie
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070020ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private DeductService deductService;
    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070020;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        String currentDeductBillNo = repayContext.getBo().getCurrentDeductBillNo();
        //获取当前流程需要扣款入账的 DeductBill 信息currentDeductBill [0]
        //TODO 必须要处理
        BaseDeductBill currentDeductBill = deductBillService.getDeductBillByDeductBillNo(currentDeductBillNo);
        if(PayChannel.PAYMENT == (currentDeductBill.getPayChannel()) && PayType.DEBIT_CARD == currentDeductBill.getPayType()){
            Optional<PayToolItem> cardPayToolItem = repayContext.getBo().getPayToolItemList().stream().filter(payToolItem -> payToolItem.getPayType() == PayType.DEBIT_CARD).findFirst();
            if(cardPayToolItem.isPresent() && StringUtils.isNotBlank(cardPayToolItem.get().fetchExtInfoMap().get(CommonConst.AUTH_CODE))){
                currentDeductBill.fetchExtInfo().setAuthCode(cardPayToolItem.get().fetchExtInfoMap().get(CommonConst.AUTH_CODE));
            }
        }
        //扣款流程
        deductService.doDeducting(currentDeductBill);

        return createSuccessProcessResult();
    }
}
