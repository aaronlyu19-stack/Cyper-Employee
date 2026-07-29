package cn.caijiajia.payment.service.paychannel.yqb.service.caps.util;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.service.paychannel.yqb.bo.YqbBaseConfig;
import cn.caijiajia.payment.service.paychannel.yqb.bo.req.YqbRepaySubmitReq;
import cn.caijiajia.payment.service.paychannel.yqb.bo.req.YqbSignUpReq;
import cn.caijiajia.payment.service.paychannel.yqb.constant.YqbConstant;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.req.*;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.util.encrypt.AESEncoder;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.util.encrypt.MspSign;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.util.encrypt.StringEncrypt;
import cn.caijiajia.payment.util.PayLog;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;

/**
 * @author liMingLiang
 * @date 2019-01-14
 */
@Slf4j
public class CapsReqBuilder {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private CapsReqBuilder() {
    }

    public static CapsReq createRequest(String jsonStr, String serviceCode, YqbBaseConfig yqbConfig) {
        CapsReq capsReq = CapsReq.builder()
                .hashFunc(YqbConstant.CAPS_HASH_FUNC)
                .systemId(yqbConfig.getSystemId())
                .serviceCode(serviceCode)
                .token(hash(jsonStr, yqbConfig.getHashKey()))
                .content(new AESEncoder().encrypt4Aes(jsonStr, yqbConfig.getAesKey()))
                .build();
        PAY_LOG.info("平安壹钱包CAPS请求「最终密文」：" + JSON.toJSONString(capsReq));
        return capsReq;
    }

    public static CreditCardRepaySubmitReq createRepaySubmit(YqbRepaySubmitReq src, YqbBaseConfig yqbConfig) {
        CreditCardRepaySubmitReq req = new CreditCardRepaySubmitReq();
        req.setReqSerial(src.getBizSerial());
        req.setMerchantId(yqbConfig.getRepayMerchantId());
        req.setCreditCardNo(src.getCreditCardNo());
        req.setCreditCardUserName(src.getUserName());
        req.setOtherRepayment("0");
        req.setRepaymentAmt(new BigDecimal(src.getRepayAmount() * 10000));
        req.setBonusAmt(new BigDecimal(src.getDiscountAmount() * 10000));
        req.setFeeAmt(new BigDecimal(src.getFeeAmount() * 10000));
        req.setSignInfo(JSON.toJSONString(SignInfo.builder()
                .signType("FAST_REG")
                .customerId(src.getYqbCustomerId())
                .bindCardId(src.getYqbBindCardId())
                .build())
        );
        PAY_LOG.info("平安壹钱包CAPS请求明文「还款请求」：" + JSON.toJSONString(req));
        return req;
    }

    public static CreditCardRepayResultReq createRepayResult(String bizSerial, YqbBaseConfig yqbConfig) {
        CreditCardRepayResultReq req = CreditCardRepayResultReq.builder()
                .merchantId(yqbConfig.getRepayMerchantId())
                .reqSerial(bizSerial)
                .build();
        PAY_LOG.info("平安壹钱包CAPS请求明文「还款结果」：" + JSON.toJSONString(req));
        return req;
    }

    private static String hash(String content, String hashKey) {
        try {
            return StringEncrypt.encryptPwd(content, YqbConstant.CAPS_HASH_FUNC, "UTF-8", hashKey);
        } catch (UnsupportedEncodingException e) {
            PAY_LOG.error(e, "平安壹钱包CAPS散列失败");
            throw new CjjServerException(e);
        }
    }

    public static RepayBalanceReq createRepayBalance(String bizSerial, YqbBaseConfig yqbConfig) {
        return RepayBalanceReq.builder()
                .reqSerial(bizSerial)
                .merchantId(yqbConfig.getRepayMerchantId())
                .build();
    }

    public static AccountSignUpReq createAccountSignUp(YqbSignUpReq src, YqbBaseConfig yqbConfig) {
        AccountSignUpReq req = AccountSignUpReq.builder()
                .channel(yqbConfig.getSignChannel())
                .coOperCode(yqbConfig.getSignCoOperCode())
                .system(yqbConfig.getSystemId())
                .merchantNo(yqbConfig.getSignMerchantId())
                .identityType("I")
                .bindMobile(src.getMobile())
                .identityNumber(src.getIdNo())
                .partnerId(src.getUid())
                .realName(src.getUserName())
                .build();
        PAY_LOG.info("平安壹钱包CAPS请求明文「账户注册」：" + JSON.toJSONString(req));
        return req;
    }

    public static BankCardInfoReq createBankCardInfo(String uid, String yqbCustomerId, YqbBaseConfig yqbConfig) {
        BankCardInfoReq req = BankCardInfoReq.builder()
                .channel(yqbConfig.getSignChannel())
                .system(yqbConfig.getSystemId())
                .merchantNo(yqbConfig.getSignMerchantId())
                .partnerId(uid)
                .customerId(yqbCustomerId)
                .build();
        PAY_LOG.info("平安壹钱包CAPS请求明文「卡信息查询」：" + JSON.toJSONString(req));
        return req;
    }

    public static MerchantAmountReq createMerchantAmount(YqbBaseConfig yqbConfig) {
        String merchantNo = yqbConfig.getSignMerchantId();
        MerchantAmountReq req = new MerchantAmountReq();
        req.setMerchantNo(merchantNo);
        req.setSignature(MspSign.sign("version=1.0.0&merchantNo=" + merchantNo, yqbConfig.getRsaPrivateKey()));
        return req;
    }
}
