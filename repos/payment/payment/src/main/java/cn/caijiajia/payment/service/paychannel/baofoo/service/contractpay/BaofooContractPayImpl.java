package cn.caijiajia.payment.service.paychannel.baofoo.service.contractpay;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransLogExample;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.common.TransLogService;
import cn.caijiajia.payment.service.common.channel.BaseChannelService;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.paychannel.baofoo.service.BaofooTransService;
import cn.caijiajia.payment.util.StringUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Optional;

/**
 * @author limingliang
 */
@Slf4j
@Component
public class BaofooContractPayImpl extends BaseChannelService {

    @Autowired
    private Configs configs;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private BaofooTransService baofooTransService;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Override
    public void initUserTransLog(TransLog transLog, String merchId) {
        transLog.setMerchSerial(baofooTransService.querySerialNoV2());
        transLog.setThirdPartyPayTime(new Date());
    }

    @Override
    public boolean isSupportV2(UserPayForm form) {
        boolean flag = true;
        if (configs.getBfpayCount() != null) {
            TransLogExample countExample = new TransLogExample();
            countExample.createCriteria().andThirdPartyChannelEqualTo(ThirdPartyChannel.BAOFOOPAY.toString())
                    .andCardNoEqualTo(form.getCardNo())
                    .andResultEqualTo(TransResultStatus.FAILED.toString())
                    .andMerchDateEqualTo(new Date());
            int payCount = transLogService.countByExample(countExample);
            if (payCount >= configs.getBfpayCount()) {
                //不使用宝付渠道
                flag = false;
                log.info("宝付一天同一张卡请求失败次数不超过三次,该卡不使用宝付，map:" + StringUtil.print(form));
            }
        }

        if (flag) {
            Optional<PaymentTransInfo> signContractNoLog = paymentTransRepository.getSignContractNoLog(form.getUid(), form.getCardNo(), ThirdPartyChannel.BAOFOOPAY, TransResultStatus.SUCCESS);
            if (!signContractNoLog.isPresent()) {
                // 签约记录不存在
                flag = false;
            } else {
                PaymentTransInfo paymentTransInfo = signContractNoLog.get();
                PaymentTransInfo.Extend extend = paymentTransInfo.fetchExtend();
                PaymentTransInfo.SignContractNoLog signContractNoLogPayTrans = extend.getSignContractNoLog();
                if (signContractNoLogPayTrans == null || StringUtils.isBlank(signContractNoLogPayTrans.getContractNo())) {
                    log.warn("宝付协议支付，协议签约记录错误, signContractNoLogPayTrans={}", JSONObject.toJSONString(signContractNoLogPayTrans));
                    flag = false;
                }
            }
        }

        return flag;
    }

    @Override
    public ThirdPartyChannel getChannel() {
        return ThirdPartyChannel.BAOFOOPAY;
    }

    @Override
    public ThirdPartyChannel getRealChannel() {
        return ThirdPartyChannel.BAOFOOCONTRACTPAY;
    }
}
