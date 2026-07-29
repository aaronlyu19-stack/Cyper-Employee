package cn.caijiajia.payment.service.merchpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.common.IPaymentTransService;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 代付预处理
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_MERCH_PAY_PROCESS_NODE_400101)
public class MerchPayBizFlow400101ServiceImpl extends AbstractMerchPayBizFlowService {

    @Autowired
    private MulEntityDataShardingTableService merchPayMulEntityDataShardingTableService;

    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {

        MerchPayTransInfo merchPayTransInfo = merchPayApplyContext.getMerchPayTransInfo();
        // 1.APPLY -> PREPARE
        PaymentTransInfo record = new PaymentTransInfo();
        record.setResult(TransResultStatus.PREPARE.name());

        if (merchPayMulEntityDataShardingTableService.updateApplyBizSerialTransTypeSelect(merchPayTransInfo.getEntityTypeEnum(), merchPayTransInfo.getBizSerial(), TransType.MERCH_PAY, record) <= 0) {
            // 更新失败
            return createPausedProcessResult("APPLY -> PREPARE Failed");
        }
        return createSuccessProcessResult();
    }

}
