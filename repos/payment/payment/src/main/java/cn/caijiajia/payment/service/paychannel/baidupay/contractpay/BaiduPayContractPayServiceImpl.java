package cn.caijiajia.payment.service.paychannel.baidupay.contractpay;

import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.service.common.channel.BaseChannelService;
import cn.caijiajia.payment.service.paychannel.baidupay.BaiduPayCommonService;
import cn.caijiajia.payment.service.paychannel.baidupay.BaiduPayTransService;
import cn.caijiajia.payment.service.repository.signcontractnolog.ISignContractNoLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * DxmContractPayImpl
 *
 * @author kancy
 * @date 2020/12/3 15:15
 */
@Service
public class BaiduPayContractPayServiceImpl extends BaseChannelService {

    @Autowired
    private BaiduPayCommonService baiduPayCommonService;
    @Autowired
    private BaiduPayTransService baiduPayTransService;
    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;
    @Autowired
    private ISignContractNoLogRepository signContractNoLogRepository;

    @Override
    public void initUserTransLog(TransLog transLog, String merchId) {
        transLog.setMerchSerial(baiduPayTransService.querySerialNo());
        transLog.setThirdPartyPayTime(new Date());
    }

    @Override
    public boolean isSupportV2(UserPayForm form) {
        if (!configSmartFunctions.isSwitchOn(FunSwitchCode.BAIDUPAY_CONTRACT_FUNCTION, form.getBizSerial())) {
            return false;
        }
        // 签约成功记录
        return signContractNoLogRepository.paymentTransSignContractSuccessful(form.getUid(), form.getCardNo(), ThirdPartyChannel.BAIDUFULLCARDPAY);
    }

    /**
     * 渠道商
     * @return
     */
    @Override
    public ThirdPartyChannel getChannel() {
        return ThirdPartyChannel.BAIDUFULLCARDPAY;
    }

    /**
     * 真是渠道
     * @return
     */
    @Override
    public ThirdPartyChannel getRealChannel() {
        return ThirdPartyChannel.BAIDUFULLCARDCONTRACTPAY;
    }
}
