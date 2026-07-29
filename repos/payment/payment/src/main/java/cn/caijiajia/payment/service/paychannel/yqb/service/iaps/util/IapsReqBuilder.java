package cn.caijiajia.payment.service.paychannel.yqb.service.iaps.util;

import cn.caijiajia.payment.service.paychannel.yqb.bo.YqbBaseConfig;
import cn.caijiajia.payment.service.paychannel.yqb.bo.base.YqbSignBaseReq;
import cn.caijiajia.payment.service.paychannel.yqb.bo.req.YqbSignApplyReq;
import cn.caijiajia.payment.service.paychannel.yqb.bo.req.YqbSignSmsReq;
import cn.caijiajia.payment.service.paychannel.yqb.constant.YqbConstant;
import cn.caijiajia.payment.service.paychannel.yqb.service.iaps.bo.req.IapsReq;
import cn.caijiajia.payment.service.paychannel.yqb.service.iaps.bo.req.IapsSignReq;
import cn.caijiajia.payment.service.paychannel.yqb.service.iaps.bo.req.IapsSmsReq;
import cn.caijiajia.payment.service.paychannel.yqb.service.iaps.bo.req.MerReservedSms;
import cn.caijiajia.payment.service.paychannel.yqb.service.iaps.util.encrypt.DESEncrypt;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-01-10
 */
public class IapsReqBuilder {

    /**
     * 创建IapsSignReq
     */
    public static IapsSignReq createIapsSignReq(YqbSignApplyReq req, YqbBaseConfig yqbConfig) {
        IapsSignReq iapsSignReq = new IapsSignReq();
        init(iapsSignReq, yqbConfig);
        assumeBase(req, iapsSignReq, yqbConfig);
        iapsSignReq.setTransType("046");
        iapsSignReq.setBizType("000001");
        iapsSignReq.setCustomerIdType("I");
        iapsSignReq.setBankShort(req.getBankShort());

        Map<String, String> map = Maps.newHashMap();
        map.put("signType", "0");
        map.put("PAFMember", "1");
        map.put("customerPAFId", req.getCustomerPAFId());

        iapsSignReq.setMerReserved(JSON.toJSONString(map));
        iapsSignReq.setSignature(IapsEncryptUtils.createSignature(iapsSignReq, yqbConfig));
        iapsSignReq.setSignMethod(YqbConstant.IAPS_HASH_FUNC);
        return iapsSignReq;
    }

    /**
     * 创建IapsSmsReq
     */
    public static IapsSmsReq createIapsSmsReq(YqbSignSmsReq req, YqbBaseConfig yqbConfig) {
        IapsSmsReq iapsSmsReq = new IapsSmsReq();
        init(iapsSmsReq, yqbConfig);
        assumeBase(req, iapsSmsReq, yqbConfig);
        iapsSmsReq.setTransType("047");
        iapsSmsReq.setMerReserved(JSON.toJSONString(MerReservedSms.builder().customerPAFId(req.getCustomerPAFId()).traceNo(req.getTraceNo()).verifyCode(req.getVerifyCode()).build()));
        iapsSmsReq.setSignature(IapsEncryptUtils.createSignature(iapsSmsReq, yqbConfig));
        iapsSmsReq.setSignMethod(YqbConstant.IAPS_HASH_FUNC);
        return iapsSmsReq;
    }

    private static <T extends IapsReq> void init(T req, YqbBaseConfig yqbConfig) {
        req.setVersion("1.0.0");
        req.setCharset("UTF-8");
        req.setCardType("D");
        req.setMerchantId(yqbConfig.getSignMerchantId());
    }

    private static <T extends YqbSignBaseReq, K extends IapsReq> void assumeBase(T src, K target, YqbBaseConfig yqbConfig) {
        target.setTelephone(src.getMobile());
        target.setBankEnc(DESEncrypt.encrypt(src.getCardNo(), yqbConfig.getSignMerchantKey()));
        target.setCustomerIdNo(src.getIdNo());
        target.setCustomerName(src.getName());
        target.setMerchantSeqNo(src.getBizSerial());
    }
}
