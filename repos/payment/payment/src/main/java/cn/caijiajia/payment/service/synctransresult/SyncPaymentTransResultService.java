package cn.caijiajia.payment.service.synctransresult;

import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.service.BizFlowEngineService;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import cn.caijiajia.payment.service.common.PaymentTransService;
import cn.caijiajia.payment.service.common.paychannel.AppPayService;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.creditcardrepay.ICreditCardRepayService;
import cn.caijiajia.payment.service.synctransresult.bo.SyncTransResultReq;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.validation.Valid;
import java.util.List;
import java.util.Objects;

/**
 * 同步状态基础服务
 *
 * @author GengZhuozhuo
 * @date 2020-08-12
 */
@Slf4j
@Service
public class SyncPaymentTransResultService {

    @Autowired
    private PaymentTransMapper paymentTransMapper;

    @Autowired
    private ICreditCardRepayService creditCardRepayService;

    @Autowired
    private PaymentTransService paymentTransService;

    @Autowired
    private AppPayService appPayService;

    @Autowired
    private BizFlowEngineService bizFlowEngineService;

    public void doSyncResultV2(@Valid SyncTransResultReq syncTransResultReq) {

        List<PaymentTrans> paymentTrans;
        if (syncTransResultReq.getThirdPartyChannel() != null) {
            // 同步某个渠道下某种交易类型结果
            paymentTrans = paymentTransMapper.selectSyncFinalResultTransByChannel(syncTransResultReq.getTransType().toString(), Lists.newArrayList(syncTransResultReq.getThirdPartyChannel().name()), syncTransResultReq.getLimit());
        } else {
            paymentTrans = paymentTransMapper.selectSyncFinalResultTrans(syncTransResultReq.getTransType().toString(), syncTransResultReq.getLimit());
        }

        queryResult(paymentTrans);

    }

    public void queryResult(List<PaymentTrans> paymentTransList) {

        try {
            paymentTransList.forEach(paymentTrans -> {

                switch (TransType.valueOf(paymentTrans.getTransType())) {
                    case USER_PAY:
                        if (ThirdPartyChannel.NowPay.name().equals(paymentTrans.getThirdPartyChannel())
                                || ThirdPartyChannel.WeChat.name().equals(paymentTrans.getThirdPartyChannel())) {
                            // 微信，支付宝主动查询
                            appPayService.syncUserPayPaymentTrans(paymentTrans);
                        } else {
                            log.error("暂不支持此业务操作");
                        }
                        break;
                    case CREDIT_REPAY:
                        // 信用卡还款
                        creditCardRepayService.creditCardRepayResultV2(paymentTrans.getBizSerial());
                        break;
                    case MERCH_PAY:
                        // 代付
                        BfFlowInfo bizflowInfoMerchPay = bizFlowEngineService.findBizFlowTaskByBizKeyAndSerial(BizFlowConstants.KEY_PAYMENT_MERCHPAY_V3_0_0, paymentTrans.getBizSerial());
                        if (!Objects.isNull(bizflowInfoMerchPay)) {
                            // 代付新流程交易
                            break;
                        }
                        PaymentTrans currentTrans = paymentTransMapper.selectByPrimaryKey(paymentTrans.getOrderNo());
                        if (paymentTransService.enableQuery(currentTrans)) {
                            paymentTransService.payQueryResult(currentTrans);
                        }
                        break;

                    default:
                        throw new UnsupportedOperationException("不支持当前业务类型,paymentTransType=" + paymentTrans.getTransType() + "paymentTrans=" + JSONObject.toJSONString(paymentTrans));
                }
            });


        } catch (Exception e) {
            log.warn("SyncPaymentTransResultService doSyncResult queryResult exception", e);
        }
    }

}
