package cn.caijiajia.payment.service.paychannel.baofoo.service.userpay;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransLogExample;
import cn.caijiajia.payment.repository.manager.master.ITransShareLogRepository;
import cn.caijiajia.payment.service.common.TransLogService;
import cn.caijiajia.payment.service.common.channel.BaseService;
import cn.caijiajia.payment.service.common.channel.ThirdPartyChannelService;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.paychannel.baofoo.client.IBaoFooClient;
import cn.caijiajia.payment.service.paychannel.baofoo.client.delegator.constants.BFTradeStatusEnum;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req.BaoFooUserPayResultReq;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.BaoFooUserPayResultResp;
import cn.caijiajia.payment.service.paychannel.baofoo.service.BaofooTransService;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.PayUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @author limingliang
 */
@Slf4j
@Component
public class BaofooPayImpl extends BaseService implements ThirdPartyChannelService {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private BaofooTransService baofooTransService;

    @Autowired
    private Configs configs;

    @Override
    public TransResult getPayResult(PaymentTrans paymentTrans) {
        return null;
    }

    @Override
    public void initUserTransLog(TransLog transLog, String merchId) {
        transLog.setMerchSerial(baofooTransService.querySerialNoV2());
    }

    @Override
    public boolean isSupportV2(UserPayForm form) {
        boolean flag = true;
        if(configs.getBfpayCount() != null){
            TransLogExample countExample = new TransLogExample();
            countExample.createCriteria().andThirdPartyChannelEqualTo(ThirdPartyChannel.BAOFOOPAY.toString())
                    .andCardNoEqualTo(form.getCardNo())
                    .andResultEqualTo(TransResultStatus.FAILED.toString())
                    .andMerchDateEqualTo(new Date());
            int payCount = transLogService.countByExample(countExample);
            if(payCount>=configs.getBfpayCount()){
                //不使用宝付渠道
                flag = false;
                PAY_LOG.info("宝付一天同一张卡请求失败次数不超过三次,该卡不使用宝付，map:"+ JSON.toJSONString(form));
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
        return ThirdPartyChannel.BAOFOOPAY;
    }
}
