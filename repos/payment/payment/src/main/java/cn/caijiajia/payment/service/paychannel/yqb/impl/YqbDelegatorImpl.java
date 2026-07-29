package cn.caijiajia.payment.service.paychannel.yqb.impl;

import cn.caijiajia.payment.service.paychannel.yqb.IYqbDelegator;
import cn.caijiajia.payment.service.paychannel.yqb.bo.YqbBaseConfig;
import cn.caijiajia.payment.service.paychannel.yqb.bo.req.YqbRepaySubmitReq;
import cn.caijiajia.payment.service.paychannel.yqb.bo.req.YqbSignApplyReq;
import cn.caijiajia.payment.service.paychannel.yqb.bo.req.YqbSignSmsReq;
import cn.caijiajia.payment.service.paychannel.yqb.bo.req.YqbSignUpReq;
import cn.caijiajia.payment.service.paychannel.yqb.bo.resp.*;
import cn.caijiajia.payment.service.paychannel.yqb.client.IYqbHttpClient;
import cn.caijiajia.payment.service.paychannel.yqb.client.impl.YqbPayGwClientImpl;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.req.*;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.resp.*;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.constant.CapsServiceCode;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.util.CapsEncryptUtils;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.util.CapsReqBuilder;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.util.CapsRespBuilder;
import cn.caijiajia.payment.service.paychannel.yqb.service.iaps.bo.req.IapsSignReq;
import cn.caijiajia.payment.service.paychannel.yqb.service.iaps.bo.req.IapsSmsReq;
import cn.caijiajia.payment.service.paychannel.yqb.service.iaps.util.IapsReqBuilder;
import cn.caijiajia.payment.service.paychannel.yqb.service.iaps.util.IapsUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * @author liMingLiang
 * @date 2019-01-10
 */
@Slf4j
@Service
public class YqbDelegatorImpl implements IYqbDelegator {

    @Resource(type = YqbPayGwClientImpl.class)
    private IYqbHttpClient yqbHttpClient;

    @Autowired
    private YqbFunctions yqbFunctions;

    private static <T> T createResp(String json, Class<T> clz) {
        if (StringUtils.isBlank(json)) {
            return null;
        }
        return JSON.parseObject(json, clz);
    }

    /**
     * 账号注册
     */
    @Override
    public YqbSignUpResp accountSignUp(YqbSignUpReq src) {
        YqbBaseConfig yqbBaseConfig = yqbFunctions.getYqbConfig();
        AccountSignUpReq req = CapsReqBuilder.createAccountSignUp(src, yqbBaseConfig);
        CapsResp capsResp = yqbHttpClient.accountSignUp(CapsReqBuilder.createRequest(JSON.toJSONString(req), CapsServiceCode.ACCOUNT_SIGN_UP, yqbBaseConfig));
        String respStr = CapsRespBuilder.parseResponse(capsResp, yqbBaseConfig);
        AccountSignUpResp resp = createResp(respStr, AccountSignUpResp.class);
        if (resp == null) {
            return null;
        }
        return YqbSignUpResp.builder()
            .respCode(resp.getRespCode())
            .respMsg(resp.getMemo())
            .yqbCustomerId(resp.getCustomerId())
            .build();
    }

    /**
     * 协议支付预绑卡
     */
    @Override
    public YqbSignApplyResp preSignCard(YqbSignApplyReq req) {
        IapsSignReq iapsSignReq = IapsReqBuilder.createIapsSignReq(req, yqbFunctions.getYqbConfig());
        String respStr = yqbHttpClient.preSignCard(iapsSignReq);
        YqbSignApplyResp resp = createResp(respStr, YqbSignApplyResp.class);
        IapsUtils.fixSignApplyResp(resp);
        if (resp != null) {
            resp.setMerchantId(yqbFunctions.getYqbConfig().getSignMerchantId());
        }
        return resp;
    }

    /**
     * 协议支付验动码
     */
    @Override
    public YqbSignSmsResp resumeSignCard(YqbSignSmsReq req) {
        IapsSmsReq iapsSmsReq = IapsReqBuilder.createIapsSmsReq(req, yqbFunctions.getYqbConfig());
        String respStr = yqbHttpClient.resumeSignCard(iapsSmsReq);
        return createResp(respStr, YqbSignSmsResp.class);
    }

    /**
     * 还款提交
     */
    @Override
    public YqbRepaySubmitResp repaySubmit(YqbRepaySubmitReq src) {
        YqbBaseConfig yqbBaseConfig = yqbFunctions.getYqbConfig();
        CreditCardRepaySubmitReq req = CapsReqBuilder.createRepaySubmit(src, yqbBaseConfig);
        CapsResp capsResp = yqbHttpClient.repaySubmit(CapsReqBuilder.createRequest(JSON.toJSONString(req), CapsServiceCode.REPAY_SUBMIT, yqbBaseConfig));
        String respStr = CapsRespBuilder.parseResponse(capsResp, yqbBaseConfig);
        return createResp(respStr, YqbRepaySubmitResp.class);
    }

    /**
     * 还款交易结果查询
     */
    @Override
    public YqbRepayResultResp repayResult(String bizSerial) {
        YqbBaseConfig yqbBaseConfig = yqbFunctions.getYqbConfig();
        CreditCardRepayResultReq req = CapsReqBuilder.createRepayResult(bizSerial, yqbBaseConfig);
        CapsResp capsResp = yqbHttpClient.repayResult(CapsReqBuilder.createRequest(JSON.toJSONString(req), CapsServiceCode.REPAY_RESULT, yqbBaseConfig));
        String respStr = CapsRespBuilder.parseResponse(capsResp, yqbBaseConfig);
        CreditCardRepayResultResp resp = createResp(respStr, CreditCardRepayResultResp.class);
        if (resp == null) {
            return null;
        }
        YqbRepayResultResp respRtn = YqbRepayResultResp.builder()
            .bizSerial(resp.getReqSerial())
            .respCode(resp.getRespCode())
            .respMsg(resp.getRespMsg())
            .transCode(resp.getTransCode())
            .transDesc(resp.getTransDesc())
            .build();
        if (resp.getTransAmt() != null) {
            respRtn.setTransAmount(resp.getTransAmt().divide(new BigDecimal(10000), BigDecimal.ROUND_HALF_UP).intValue());
        }
        respRtn.refreshStatus(resp.getOrderStatus());
        return respRtn;
    }

    /**
     * 系统商户余额查询查询
     */
    @Override
    public YqbMerchantAmountResp systemMerchantAmount() {
        YqbBaseConfig yqbBaseConfig = yqbFunctions.getYqbConfig();
        MerchantAmountReq req = CapsReqBuilder.createMerchantAmount(yqbBaseConfig);
        CapsResp capsResp = yqbHttpClient.systemMerchantAmount(CapsReqBuilder.createRequest(JSON.toJSONString(req), CapsServiceCode.SYSTEM_MERCHANT_AMOUNT, yqbBaseConfig));
        String respStr = CapsRespBuilder.parseResponse(capsResp, yqbBaseConfig);
        MerchantAmountResp resp = createResp(respStr, MerchantAmountResp.class);
        if (resp == null) {
            return null;
        }
        CapsEncryptUtils.verifySignForMerchantAmount(resp.getRespSignaturePlaintext(), resp.getSignature(), yqbBaseConfig);
        YqbMerchantAmountResp respRtn = YqbMerchantAmountResp.builder()
            .respCode(resp.getRespCode())
            .respMsg(resp.getMemo())
            .merchantNo(resp.getMerchantNo())
            .build();

        if (resp.getCashAccount() != null) {
            respRtn.setCashAccount(resp.getCashAccount().divide(new BigDecimal(10000), BigDecimal.ROUND_HALF_UP).longValue());
        }
        if (resp.getPaymentAccount() != null) {
            respRtn.setPaymentAccount(resp.getPaymentAccount().divide(new BigDecimal(10000), BigDecimal.ROUND_HALF_UP).longValue());
        }
        if (resp.getSettlementAccount() != null) {
            respRtn.setSettlementAccount(resp.getSettlementAccount().divide(new BigDecimal(10000), BigDecimal.ROUND_HALF_UP).longValue());
        }
        return respRtn;
    }
}
