package cn.caijiajia.payment.service.paychannel.cpcn.service.pay;

import cn.caijiajia.payment.client.feign.paygw.PayGatewayAdaptor;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.global.TransOperateConstants;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.TradeOperateLog;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.master.TradeOperateLogMapper;
import cn.caijiajia.payment.service.common.TransLogService;
import cn.caijiajia.payment.service.common.channel.BaseService;
import cn.caijiajia.payment.service.common.channel.ThirdPartyChannelService;
import cn.caijiajia.payment.service.paychannel.cpcn.service.CpcnPayTransService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 中金代扣
 */
@Slf4j
@Component
public class CpcnPayImpl extends BaseService implements ThirdPartyChannelService {

    @Autowired
    private CpcnPayTransService cpcnPayTransService;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;


    @Override
    public TransResult getPayResult(PaymentTrans paymentTrans) {
        throw new UnsupportedOperationException("渠道不支持此方法" + " : " + getRealChannel().name());
    }

    @Override
    public void initUserTransLog(TransLog transLog, String merchId) {
        transLog.setMerchSerial(cpcnPayTransService.querySerialNo());
    }

    @Override
    public boolean isSupportV2(UserPayForm form) {
        if (configSmartFunctions.isSwitchOn(FunSwitchCode.CPCN_PAY_SWITCH, form.getBizSerial())) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public ThirdPartyChannel getChannel() {
        return ThirdPartyChannel.CPCNPAY;
    }

    @Override
    public ThirdPartyChannel getRealChannel() {
        return ThirdPartyChannel.CPCNPAY;
    }
}
