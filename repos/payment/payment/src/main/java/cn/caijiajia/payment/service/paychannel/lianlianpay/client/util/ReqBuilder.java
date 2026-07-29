package cn.caijiajia.payment.service.paychannel.lianlianpay.client.util;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.bo.manage.LianLianPayProperty;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.PostMsg;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.req.InstantPayConfirmInnerReq;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.req.InstantPayResultInnerReq;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.req.InstantPaySubmitInnerReq;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.req.InstantPayConfirmReq;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.req.InstantPayResultReq;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.req.InstantPayToCorporateReq;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.extra.util.SignUtils;
import cn.caijiajia.payment.util.MoneyUtil;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.lianlianpay.security.utils.LianLianPaySecurity;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

/**
 * @author liMingLiang
 * @date 2019/8/29
 */
@Component
public class ReqBuilder {

    private static final DateTimeFormatter SUMMARY_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Autowired
    private ModelMapper modelMapper;

    public InstantPaySubmitInnerReq buildForInstantPayToCorporate(InstantPayToCorporateReq req) {
        String createTime = LocalDateTime.ofInstant(req.getSubmitTime().toInstant(), ZoneId.systemDefault())
            .minusDays(1)
            .format(SUMMARY_DATE_FORMATTER);

        InstantPaySubmitInnerReq innerReq = modelMapper.map(req, InstantPaySubmitInnerReq.class);
        innerReq.setTradeFlag("1");
        innerReq.setOrderAmount(MoneyUtil.fenLong2YuanBigDecimal(req.getAmount()).toString());
        innerReq.setMemo(createTime);
        if (!StringUtils.isBlank(req.getPurpose())) {
            innerReq.setMemo(StringUtils.left(req.getPurpose(), 24));
        }
        innerReq.setDescription(createTime);
        if (!StringUtils.isBlank(req.getPurpose())) {
            innerReq.setDescription(StringUtils.left(req.getPurpose(), 255));
        }
        return innerReq;
    }

    public InstantPayConfirmInnerReq buildForInstantPayConfirm(InstantPayConfirmReq req) {
        return modelMapper.map(req, InstantPayConfirmInnerReq.class);
    }

    public InstantPayResultInnerReq buildForInstantPayResult(InstantPayResultReq req) {
        return modelMapper.map(req, InstantPayResultInnerReq.class);
    }

    public String calcSign(Object innerReq, String privateKey) {
        JSONObject reqObj = JSON.parseObject(JSON.toJSONString(innerReq));
        return SignUtils.genRsaSign(reqObj, privateKey);
    }

    public PostMsg buildPostMsg(LianLianPayProperty property, Object innerReq, Consumer<String> setSign) {
        String sign = calcSign(innerReq, property.getPrivateKey());
        setSign.accept(sign);
        String encryptStr;
        try {
            encryptStr = LianLianPaySecurity.encrypt(JSON.toJSONString(innerReq), property.getPublicKey());
        } catch (Exception e) {
            throw ExceptionUtils.newServerException(ErrorRspCodeEnum.LIANLIAN_HTTP_REQUEST_ENCRYPT_FAILED, e);
        }
        return PostMsg.builder().merchantId(property.getMerchantId()).payLoad(encryptStr).build();
    }
}
