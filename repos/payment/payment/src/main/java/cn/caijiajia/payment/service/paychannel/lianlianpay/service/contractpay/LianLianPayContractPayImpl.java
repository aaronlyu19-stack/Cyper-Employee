package cn.caijiajia.payment.service.paychannel.lianlianpay.service.contractpay;

import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.service.common.channel.BaseChannelService;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.paychannel.lianlianpay.service.LianLianPayTransService;
import cn.caijiajia.payment.util.PayLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;

/**
 * @author limingliang
 */
@Slf4j
@Component
public class LianLianPayContractPayImpl extends BaseChannelService {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private Configs configs;

    @Autowired
    private LianLianPayContractPayContractNoLimitRule lianLianPayContractPayContractNoLimitRule;

    @Autowired
    private LianLianPayTransService lianLianPayTransService;

    @Autowired
    private PaymentConfigFunctions configFunctions;

    @Override
    public void initUserTransLog(TransLog transLog, String merchId) {
        transLog.setMerchSerial(lianLianPayTransService.querySerialNo());
        transLog.setThirdPartyPayTime(new Date());
    }

    @Override
    public boolean isSupportV2(UserPayForm form) {
        if (!configFunctions.isSwitchOn(FunSwitchCode.LIANLIANPAY_CONTRACT_FUNCTION)) {
            return false;
        }
        // 签约成功记录
        boolean success = lianLianPayContractPayContractNoLimitRule.checkPayRuleV2(form);

        boolean supportShare = true;
        // 连连是最多分账给3个资金方的
        List<MulShareInfo> mulShareInfos = form.getMulShareInfos();
        if (!CollectionUtils.isEmpty(mulShareInfos)) {
            supportShare = mulShareInfos.size() > configs.getLianLianPaySupportShareMerchantNum() ? false : true;
        }

        if (!success || !supportShare) {
            PAY_LOG.info("「跳过连连协议支付渠道」不符合规则", form.getUid());
            return false;
        }
        return true;
    }

    @Override
    public ThirdPartyChannel getChannel() {
        return ThirdPartyChannel.LIANLIANPAY;
    }

    @Override
    public ThirdPartyChannel getRealChannel() {
        return ThirdPartyChannel.LIANLIANPAYCONTRACTPAY;
    }

}
