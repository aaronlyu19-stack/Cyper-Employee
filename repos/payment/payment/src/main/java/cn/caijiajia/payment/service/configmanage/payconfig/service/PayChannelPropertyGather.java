package cn.caijiajia.payment.service.configmanage.payconfig.service;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.manage.payconfig.IPayChannelPropertyProducer;
import cn.caijiajia.payment.service.manage.payconfig.impl.gather.AliPayPropertyProducer;
import cn.caijiajia.payment.service.manage.payconfig.impl.gather.AllInPayPropertyProducer;
import cn.caijiajia.payment.service.manage.payconfig.impl.gather.BaiduPayPropertyProducer;
import cn.caijiajia.payment.service.manage.payconfig.impl.gather.BaoFooPayPropertyProducer;
import cn.caijiajia.payment.service.manage.payconfig.impl.gather.JdPayPropertyProducer;
import cn.caijiajia.payment.service.manage.payconfig.impl.gather.KuaiQianPayPropertyProducer;
import cn.caijiajia.payment.service.manage.payconfig.impl.gather.LianLianPayPropertyProducer;
import cn.caijiajia.payment.util.PayExceptionUtils;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2019/12/17
 */
@Service
public class PayChannelPropertyGather {

    public IPayChannelPropertyProducer<?> getProperty(PayChannelEnum payChannel) {
        switch (payChannel) {
            case ALLINPAY:
                return new AllInPayPropertyProducer();
            case JDPAY:
                return new JdPayPropertyProducer();
            case BAOFOOPAY:
                return new BaoFooPayPropertyProducer();
            case KUAIQIANPAY:
                return new KuaiQianPayPropertyProducer();
            case BAIDUFULLCARDPAY:
                return new BaiduPayPropertyProducer();
            case LIANLIANPAY:
                return new LianLianPayPropertyProducer();
            case ALIPAY:
                return new AliPayPropertyProducer();
            default:
                throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.PAY_CHANNEL_NOT_FOUND, payChannel.name());
        }
    }
}

