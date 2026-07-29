package cn.caijiajia.payment.service.paychannel.yee.contractpay;

import cn.caijiajia.payment.client.feign.paygw.PayGatewayAdaptor;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.common.TransLogService;
import cn.caijiajia.payment.service.common.channel.BaseChannelService;
import cn.caijiajia.payment.service.paychannel.yee.YeePayTransService;
import cn.caijiajia.payment.util.PayLog;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 易宝协议支付
 *
 * @author GengZhuozhuo
 * @date 2021-05-10
 */
@Slf4j
@Component
public class YeeContractPayImpl extends BaseChannelService {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private static final String SIT_ENV_FLAG = "sit";
    private static final String DEV_ENV_FLAG = "dev";

    @Value("${spring.profiles.active}")
    private String env;

    @Autowired
    private YeeContractPayContractNoLimitRule yeeContractPayContractNoLimitRule;

    @Autowired
    private YeePayTransService yeePayTransService;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    @Override
    public void initUserTransLog(TransLog transLog, String merchId) {
        if (!StringUtils.isBlank(env)
                && (SIT_ENV_FLAG.equals(env) || DEV_ENV_FLAG.equals(env))) {
            // sit 环境
            transLog.setMerchSerial(StringUtils.join(env, yeePayTransService.querySerialNo()));
            return;
        }
        transLog.setMerchSerial(yeePayTransService.querySerialNo());
    }

    @Override
    public boolean isSupportV2(UserPayForm form) {
        if (!configSmartFunctions.isSwitchOn(FunSwitchCode.YEE_CONTRACT_PAY_SWITCH, form.getUid())) {
            return false;
        }

        // 签约成功记录
        boolean success = yeeContractPayContractNoLimitRule.checkPayRuleV2(form);

        if (!success) {
            PAY_LOG.info("「跳过易宝协议支付渠道」不符合规则", form.getUid());
            return false;
        }

        return true;
    }

    @Override
    public ThirdPartyChannel getChannel() {
        return ThirdPartyChannel.YEEPAY;
    }

    @Override
    public ThirdPartyChannel getRealChannel() {
        return ThirdPartyChannel.YEECONTRACTPAY;
    }

}