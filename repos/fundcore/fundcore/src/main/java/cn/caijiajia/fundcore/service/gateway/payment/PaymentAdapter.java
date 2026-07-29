package cn.caijiajia.fundcore.service.gateway.payment;

import cn.caijiajia.fundcore.feign.payment.req.PaymentRequest;
import cn.caijiajia.fundcore.util.BankDockingCryptoUtils;
import cn.caijiajia.payment.common.req.GetUserPayToolInfoReq;
import cn.caijiajia.payment.common.req.PaymentCipherReq;
import cn.caijiajia.payment.common.resp.GetUserPayToolInfoResp;
import cn.caijiajia.payment.common.resp.PaymentContractNoResp;
import cn.caijiajia.payment.common.resp.PaymentResultResp;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 支付适配器
 *
 * @Author wangjingyuan
 * @Date 2019-06-04 18:46
 * @Version 1.0
 **/
@Slf4j
@Component
public class PaymentAdapter {

    @Autowired
    private BankDockingCryptoUtils cryptoUtils;
    @Autowired
    private PaymentFeignClient paymentFeignClient;

    /**
     * 支付系统支付
     *
     * @param req    请求报文
     * @param bank   资方
     * @param isSync 是否异步
     * @return
     */
    public PaymentResultResp payment(PaymentRequest req, String bank, boolean isSync) {
        JSONObject json = (JSONObject) JSONObject.toJSON(req);
        Map<String, Object> encrypt = this.cryptoUtils.encryptBody(json, bank);
        PaymentCipherReq paymentReq = new PaymentCipherReq();
        paymentReq.setBizCode(bank);
        paymentReq.setContext((String) encrypt.get("context"));
        paymentReq.setBank(bank);
        paymentReq.setVersion((String) encrypt.get("version"));
        if (isSync) {
            return paymentFeignClient.userPay(paymentReq);
        } else {
            return paymentFeignClient.asyncUserPay(paymentReq);
        }
    }

    /**
     * 查询扣款结果
     *
     * @param bizSerial
     * @return
     */
    public PaymentResultResp paymentQuery(String bizSerial) {
        return paymentFeignClient.getPaymentResult(bizSerial);
    }


    /**
     * 获取绑卡协议号
     *
     * @param cardNo 卡号
     * @return obj
     */
    public PaymentContractNoResp getRepayContractNo(String cardNo) {
        List<PaymentContractNoResp> contractNosByCardNo = paymentFeignClient.getContractNosByCardNo(cardNo);
        if (CollectionUtils.isNotEmpty(contractNosByCardNo)) {
            return contractNosByCardNo.get(0);
        }
        return null;
    }

    public GetUserPayToolInfoResp getUserPayToolInfo(GetUserPayToolInfoReq getUserPayToolInfoReq) {
        return paymentFeignClient.getUserPayToolInfo(getUserPayToolInfoReq);
    }

}
