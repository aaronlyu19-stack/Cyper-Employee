package cn.caijiajia.payment.service.paychannel.fuyoupayjl.contractpay;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoBo;
import cn.caijiajia.payment.service.common.channel.BaseChannelService;
import cn.caijiajia.payment.service.signcontract.ISignContractService;
import cn.caijiajia.payment.util.PayLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Slf4j
@Service
public class FuYouJLContractPayImpl extends BaseChannelService {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private ISignContractService signContractService;

    @Override
    public boolean isSupportV2(UserPayForm form) {

        // 签约成功记录
        SignContractInfoBo signContractInfoBo = signContractService.getUidCardNoChannelStatus(form.getEntityTypeEnum(), form.getUid(), form.getCardNo(), ThirdPartyChannel.FUYOUPAYJL, TransResultStatus.SUCCESS);

        if (Objects.isNull(signContractInfoBo)) {
            PAY_LOG.info("「跳过富友协议支付渠道」不符合规则", form.getUid());
            return false;
        }

        return true;
    }

    @Override
    public ThirdPartyChannel getChannel() {
        return ThirdPartyChannel.FUYOUPAYJL;
    }

    @Override
    public ThirdPartyChannel getRealChannel() {
        return ThirdPartyChannel.FUYOUJLCONTRACTPAY;
    }

}