package cn.caijiajia.payment.service.paychannel.allinpay;

import cn.caijiajia.allinpay.bo.AllinpayInfo;
import cn.caijiajia.allinpay.bo.AllinpayRequestBo;
import cn.caijiajia.allinpay.constant.TrxCodeEnum;
import cn.caijiajia.allinpay.service.AllinpayService;
import cn.caijiajia.payment.bo.allinpay.AllinPayUserPayQueryBo;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.service.channel.allinpayrule.AllInContractPayChannelLimit;
import cn.caijiajia.payment.service.channel.allinpayrule.PayLimitRule;
import cn.caijiajia.payment.service.common.channel.BaseChannelService;
import cn.caijiajia.payment.service.paychannel.allinpay.service.AllinPayShareService;
import cn.caijiajia.payment.util.PayLog;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class AllinPayContractPayImpl extends BaseChannelService {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private AllinPayTransService allinPayTransService;

    @Autowired
    private AllinPayShareService allinPayShareService;

    @Autowired
    private AllinpayService allinpayService;

    @Autowired
    private AllinPayImpl allinPayImpl;

    @Autowired
    private AllInContractPayChannelLimit allInContractPayChannelLimit;

    @Autowired
    private ApplicationContext applicationContext;

    @Override
    public void initUserTransLog(TransLog transLog, String merchId) {
        transLog.setMerchSerial(merchId + "-" + allinPayTransService.querySerialNo());
    }

    @Override
    public boolean isSupportV2(UserPayForm form) {
        List<Class<? extends PayLimitRule>> channelLimitRule = allInContractPayChannelLimit.getChannelLimitRule();
        for (Class<? extends PayLimitRule> payLimitRuleClazz : channelLimitRule) {
            PayLimitRule payLimitRule = applicationContext.getBean(payLimitRuleClazz);
            if (!payLimitRule.checkPayRuleV2(form)) {
                PAY_LOG.info("「跳过通联协议支付渠道」不符合规则", form.getUid());
                return false;
            }
        }
        return true;
    }

    @Override
    public ThirdPartyChannel getChannel() {
        return ThirdPartyChannel.ALLINPAY;
    }

    @Override
    public ThirdPartyChannel getRealChannel() {
        return ThirdPartyChannel.ALLINCONTRACTPAY;
    }

    /**
     * 初始化代扣查询参数
     *
     * @param transLog
     * @return
     */
    private AllinpayRequestBo initUserPayQueryParam(TransLog transLog) {
        String merchSerial = transLog.getMerchSerial();

        AllinpayRequestBo requestBo = allinPayTransService.allInPayConfigByMerchantId(BizTypeEnum.CONTRACT_WITHHOLD, transLog.getMerchId());
        String merchantId = requestBo.getMerchantId();
        AllinpayInfo info = requestBo.getAllinpayInfo();
        info.setTrxCode(TrxCodeEnum.WITHHOLD_QUERY.getCode());
        info.setVersion(TrxCodeEnum.WITHHOLD_QUERY.getVersion());
        info.setReqSn(requestBo.getMerchantId() + "-" + allinPayTransService.querySerialNo());

        AllinPayUserPayQueryBo queryBo = new AllinPayUserPayQueryBo();
        queryBo.setQuerySn(merchSerial);
        queryBo.setMerchantId(merchantId);
        List<Object> list = Lists.newArrayList();
        list.add(queryBo);

        requestBo.setDatas(list);
        return requestBo;
    }
}
