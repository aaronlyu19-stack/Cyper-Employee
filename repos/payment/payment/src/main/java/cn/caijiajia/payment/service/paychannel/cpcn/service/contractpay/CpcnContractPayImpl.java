package cn.caijiajia.payment.service.paychannel.cpcn.service.contractpay;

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
import cn.caijiajia.payment.repository.dto.TradeOperateLog;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.master.TradeOperateLogMapper;
import cn.caijiajia.payment.service.common.TransLogService;
import cn.caijiajia.payment.service.common.channel.BaseChannelService;
import cn.caijiajia.payment.service.paychannel.cpcn.service.CpcnPayTransService;
import cn.caijiajia.payment.util.PayLog;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 中金协议支付
 */
@Slf4j
@Component
public class CpcnContractPayImpl extends BaseChannelService {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private CpcnContractPayContractNoLimitRule cpcnContractPayContractNoLimitRule;

    @Autowired
    private CpcnPayTransService cpcnPayTransService;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    @Override
    public void initUserTransLog(TransLog transLog, String merchId) {
        transLog.setMerchSerial(cpcnPayTransService.querySerialNo());
        transLog.setThirdPartyPayTime(new Date());
    }

    @Override
    public boolean isSupportV2(UserPayForm form) {
        if (!configSmartFunctions.isSwitchOn(FunSwitchCode.CPCN_CONTRACT_PAY_SWITCH, form.getBizSerial())) {
            return false;
        }

        // 签约成功记录
        boolean success = cpcnContractPayContractNoLimitRule.checkPayRuleV2(form);

        if (!success) {
            PAY_LOG.info("「跳过中金协议支付渠道」不符合规则", form.getUid());
            return false;
        }

        log.info("CpcnContractPayImpl isSupportV2 bizSerial={}", form.getBizSerial());
        return true;
    }

    @Override
    public ThirdPartyChannel getChannel() {
        return ThirdPartyChannel.CPCNPAY;
    }

    @Override
    public ThirdPartyChannel getRealChannel() {
        return ThirdPartyChannel.CPCNCONTRACTPAY;
    }

}
