package cn.caijiajia.payment.service.paychannel.suningpay;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoBo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.signcontract.ISignContractService;
import cn.caijiajia.payment.util.PayLog;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.service.common.channel.BaseChannelService;

import java.util.Objects;

/**
 * SuNingContractPayImpl
 * 苏宁协议支付实现
 *
 * @author Chongming Zhou
 */
@Slf4j
@Component
public class SuNingContractPayImpl extends BaseChannelService {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private ISignContractService signContractService;

    @Override
    public boolean isSupportV2(UserPayForm form) {

        // 签约成功记录
        SignContractInfoBo signContractInfoBo = signContractService.getUidCardNoChannelStatus(form.getEntityTypeEnum(), form.getUid(), form.getCardNo(), ThirdPartyChannel.SUNINGPAY, TransResultStatus.SUCCESS);

        if (Objects.isNull(signContractInfoBo)) {
            PAY_LOG.info("「跳过苏宁协议支付渠道」不符合规则", form.getUid());
            return false;
        }

        PaymentTransInfo.SignContractNoLog signContractNoLog = signContractInfoBo.getSignContractNoLog();
        if (signContractNoLog == null
                || StringUtils.isBlank(signContractNoLog.getContractNo())
                || CollectionUtils.isEmpty(signContractNoLog.getSingContractProtocolInfoList())) {
            PAY_LOG.info("「跳过苏宁协议支付渠道」不符合规则，银联挂载协议不存在", form.getUid());
            return false;
        }
        return true;
    }

    @Override
    public ThirdPartyChannel getChannel() {
        return ThirdPartyChannel.SUNINGPAY;
    }

    @Override
    public ThirdPartyChannel getRealChannel() {
        return ThirdPartyChannel.SUNINGCONTRACTPAY;
    }

}
