package cn.caijiajia.payment.service.merchpay.impl.process.openaccount;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.merchpay.OpenAccountInput;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import cn.caijiajia.payment.service.merchpay.IMerchPayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 渠道代付-代付申请
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_MERCH_PAY_OPEN_ACCOUNT_PROCESS_NODE_300100)
public class MerchPayBizFlowOA300100ServiceImpl extends AbstractMerchPayBizFlowService {

    @Autowired
    private IMerchPayService merchPayService;

    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {

        OpenAccountInput openAccountInput = new OpenAccountInput();
        openAccountInput.setMerchPayUserInfo(merchPayApplyContext.getMerchPayUserInfo());
        openAccountInput.setMerchPayTransInfo(merchPayApplyContext.getMerchPayTransInfo());
        openAccountInput.setChannelInfoBo(merchPayApplyContext.getChannelInfoBoFullParam());
        openAccountInput.setMerchPayPayeeInfo(merchPayApplyContext.getMerchPayPayeeInfo());

        merchPayService.openAccount(openAccountInput);

        return createSuccessProcessResult();
    }


}
