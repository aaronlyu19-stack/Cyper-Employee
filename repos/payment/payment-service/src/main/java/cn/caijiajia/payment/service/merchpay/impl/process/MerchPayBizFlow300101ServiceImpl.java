package cn.caijiajia.payment.service.merchpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.common.IPaymentTransService;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.common.producer.PaymentProducer;
import cn.caijiajia.payment.service.common.producer.bo.MerchPayResultMsg;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.util.PayUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * 代付结果消息
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_MERCH_PAY_PROCESS_NODE_300101)
public class MerchPayBizFlow300101ServiceImpl extends AbstractMerchPayBizFlowService {

    @Autowired
    private PaymentProducer paymentProducer;

    @Autowired
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    @Autowired
    private MulEntityDataShardingTableService merchPayMulEntityDataShardingTableService;

    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {
        // 1.节点校验
        MerchPayTransInfo merchPayTransInfo = merchPayApplyContext.getMerchPayTransInfo();
        PaymentTransInfo paymentTransInfoDB = merchPayMulEntityDataShardingTableService.getByOrderNo(merchPayTransInfo.getEntityTypeEnum(), merchPayTransInfo.getPaymentTransOrderNoFullParam(), TransType.MERCH_PAY);
        if (Objects.isNull(paymentTransInfoDB)
                || !PayUtils.isFinalStatus(TransResultStatus.valueOf(paymentTransInfoDB.getResult()))) {
            // 终态订单信息不存在

            return createPausedProcessResult("payment_trans信息不存在");
        }

        if (!paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.MERCH_PAY_SEND_RESULT_MESSAGE_BIZ_CODE, paymentTransInfoDB.getBizCode())) {
            // 不发送代收结果消息
            return createSuccessProcessResult();
        }

        // 2.发送代收结果消息
        MerchPayResultMsg merchPayResultMsg = buildMerchPayResultMsg(paymentTransInfoDB);
        paymentProducer.sendMerchPayResult(merchPayResultMsg);

        return createSuccessProcessResult();
    }

    private MerchPayResultMsg buildMerchPayResultMsg(PaymentTransInfo paymentTransInfoDB) {

        MerchPayResultMsg merchPayResultMsg = MerchPayResultMsg.builder()
                .bizSerial(paymentTransInfoDB.getBizSerial())
                .status(paymentTransInfoDB.getResult())
                .message(paymentTransInfoDB.getThirdPartyMessage())
                .thirdPartyChannel(paymentTransInfoDB.getThirdPartyChannel())
                .thirdPartyMerchSerial(paymentTransInfoDB.getThirdPartyMerchSerial())
                .thirdPartyMerchId(paymentTransInfoDB.getThirdPartyMerchId())
                .build();

        return merchPayResultMsg;
    }

}
