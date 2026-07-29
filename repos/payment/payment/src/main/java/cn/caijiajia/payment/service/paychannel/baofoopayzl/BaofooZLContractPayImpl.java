package cn.caijiajia.payment.service.paychannel.baofoopayzl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSONObject;
import java.util.Date;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.manager.master.ITransLogRepository;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.paychannel.baofoo.service.contractpay.BaofooContractPayImpl;
import cn.caijiajia.payment.util.StringUtil;

/**
 * BaofooZLContractPayImpl
 * 宝付直联协议支付
 *
 * @author Chongming Zhou
 */
@Slf4j
@Component
public class BaofooZLContractPayImpl extends BaofooContractPayImpl {

    @Autowired
    private Configs configs;


    @Autowired
    private IPaymentTransRepository paymentTransRepository;
    @Autowired
    private ITransLogRepository transLogRepository;


    @Override
    public boolean isSupportV2(UserPayForm form) {
        boolean flag = true;
        if (configs.getBfpayCount() != null) {
            int failedCount = transLogRepository.countTransLog(ThirdPartyChannel.BAOFOOPAYZL.toString(), form.getCardNo(), TransResultStatus.FAILED.toString(), new Date());
            if (failedCount >= configs.getBfpayCount()) {
                //不使用宝付渠道
                flag = false;
                log.info("宝付一天同一张卡请求失败次数不超过三次,该卡不使用宝付，map: {}", StringUtil.print(form));
            }
        }

        if (flag) {
            Optional<PaymentTransInfo> signContractNoLog = paymentTransRepository.getSignContractNoLog(form.getUid(), form.getCardNo(), ThirdPartyChannel.BAOFOOPAYZL, TransResultStatus.SUCCESS);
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
        return ThirdPartyChannel.BAOFOOPAYZL;
    }

    @Override
    public ThirdPartyChannel getRealChannel() {
        return ThirdPartyChannel.BAOFOOZLCONTRACTPAY;
    }

}
