package cn.caijiajia.payment.service.paychannel.baofoo.client.util.builder.userpay;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import cn.caijiajia.payment.domain.bo.manage.BaoFooPayProperty;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.req.BaoFooCardVerifyInnerReqContent;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req.BaoFooCardVerifyReq;
import cn.caijiajia.payment.service.paychannel.baofoo.client.util.encrypt.SecurityUtils;
import cn.caijiajia.payment.service.paychannel.baofoo.client.util.encrypt.rsa.RsaCodingUtil;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/10/12
 */
@Slf4j
public class BaoFooCardVerifyReqBuilder {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private BaoFooCardVerifyReqBuilder() {
    }

    public static String buildDataContent(BaoFooPayProperty property, BaoFooCardVerifyReq req) {
        BaoFooCardVerifyInnerReqContent content = BaoFooCardVerifyInnerReqContent.builder()
            .merchantId(property.getMerchantId())
            .terminalId(property.getTerminalId())
            .bizSerial(req.getBizSerial())
            .launchTime(new Date())
            .cardNo(req.getCardNo())
            .idNo(req.getIdNo())
            .name(req.getName())
            .mobile(req.getMobile())
            .cardType(baoFooCardVerifyCardType(req.getCardType()))
            .build();

        if (StringUtils.isBlank(req.getMobile())) {
            content.setVerifyElement("123");
            content.setMobile("13000000000");
        }

        PAY_LOG.info(LogPayLoad.of("宝付验卡解密请求", content));
        String base64str = SecurityUtils.base64Encode(JSON.toJSONString(content));
        return RsaCodingUtil.encryptByPriPfxFile(base64str, property.getPriKeyStorePath(), property.getKeyStorePassWord());
    }

    public static Map<String, String> buildReqMap(BaoFooPayProperty property, String dataContent) {
        Map<String, String> map = Maps.newHashMap();
        map.put("member_id", property.getMerchantId());
        map.put("terminal_id", property.getTerminalId());
        map.put("data_type", "json");
        map.put("data_content", dataContent);
        return map;
    }

    private static String baoFooCardVerifyCardType(CardTypeEnum cardType) {
        switch (cardType) {
            case DEBIT:
                return "101";
            case CREDIT:
                return "102";
            default:
                throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BAOFOOPAY_CARD_VERIFY_REQUEST_BUILD_ERROR, cardType.name());
        }
    }
}
