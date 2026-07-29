package cn.caijiajia.payment.service.common.channel;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.PaymentTransExample;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransLogExample;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * Created by chencheng on 2017/8/2.
 */
@Slf4j
public abstract class BaseChannelService extends BaseService implements ThirdPartyChannelService {

    @Autowired
    private PaymentTransMapper paymentTransMapper;

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    @Override
    public TransResult getPayResult(PaymentTrans paymentTrans) {
        return null;
    }

    @Override
    public void initUserTransLog(TransLog transLog, String merchId) {

    }

    @Override
    public boolean isSupportV2(UserPayForm form) {
        return true;
    }

    @Override
    public ThirdPartyChannel getChannel() {
        return null;
    }

    @Override
    public ThirdPartyChannel getRealChannel() {
        return null;
    }

    /**
     * 查询某段时间内流水号对应的交易是否存在，如果存在返回交易对应的流水号
     *
     * @return
     */
    protected Optional<String> checkTransExist(String bizSerial, ThirdPartyChannel thirdPartyChannel, TransType transType, Date orderValidDate) {
        PaymentTransExample paymentTransExample = new PaymentTransExample();
        PaymentTransExample.Criteria criteria = paymentTransExample.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andThirdPartyChannelEqualTo(thirdPartyChannel.name())
                .andTransTypeEqualTo(transType.name());
        if (orderValidDate != null) {
            // 查询指定日期之前的交易
            criteria.andCreatedAtGreaterThan(orderValidDate);
        }

        List<PaymentTrans> paymentTrans = paymentTransMapper.selectByExample(paymentTransExample);

        if (!CollectionUtils.isEmpty(paymentTrans)) {
            return Optional.of(paymentTrans.get(0).getThirdPartyMerchSerial());
        }

        if (!configSmartFunctions.isSwitchOn(FunSwitchCode.APP_PAY_USER_PAY_STOP_SEARCH_TRANS_LOG_SWITCH)) {

            TransLogExample example = new TransLogExample();
            TransLogExample.Criteria transLogCriteria = example.createCriteria().andBizSerialEqualTo(bizSerial);
            if (orderValidDate != null) {
                // 查询指定日期之后的交易
                transLogCriteria.andCreatedAtGreaterThan(orderValidDate);
            }

            List<TransLog> transLogs = transLogMapper.selectByExample(example);
            if (!CollectionUtils.isEmpty(transLogs)) {
                // 走到订单表逻辑 payment_trans 中没有 trans_log 中存在交易时，打印此日志，后续根据此log判断是否关闭查trans_log
                log.info("BaseChannelService checkTransExist paymentTrans not exist trans_log exist bizSerial={}", bizSerial);

                if (ThirdPartyChannel.NowPay.name().equals(transLogs.get(0).getThirdPartyChannel())) {
                    // 现在支付
                    return Optional.of(transLogs.get(0).getTransSerial());
                } else if (ThirdPartyChannel.WeChat.name().equals(transLogs.get(0).getThirdPartyChannel())) {
                    // 微信支付
                    return Optional.of(transLogs.get(0).getBizSerial());
                } else {
                    throw new CjjServerException(ErrorResponseConstants.PAYMENT_APP_PARAM_CHECK_ERROR_CODE, ErrorResponseConstants.PAYMENT_APP_PARAM_CHECK_ERROR_MSG);
                }
            }
        }

        return Optional.empty();
    }
}
