package cn.caijiajia.payment.service.manage.payconfig.impl;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.bo.manage.AliPayProperty;
import cn.caijiajia.payment.domain.bo.manage.AllInPayProperty;
import cn.caijiajia.payment.domain.bo.manage.BaiduPayProperty;
import cn.caijiajia.payment.domain.bo.manage.BaoFooPayProperty;
import cn.caijiajia.payment.domain.bo.manage.JdPayProperty;
import cn.caijiajia.payment.domain.bo.manage.KuaiQianPayProperty;
import cn.caijiajia.payment.domain.bo.manage.LianLianPayProperty;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.service.manage.payconfig.IPayChannelConfigGather;
import cn.caijiajia.payment.service.manage.payconfig.impl.gather.AliPayPropertyProducer;
import cn.caijiajia.payment.service.manage.payconfig.impl.gather.AllInPayPropertyProducer;
import cn.caijiajia.payment.service.manage.payconfig.impl.gather.BaiduPayPropertyProducer;
import cn.caijiajia.payment.service.manage.payconfig.impl.gather.BaoFooPayPropertyProducer;
import cn.caijiajia.payment.service.manage.payconfig.impl.gather.JdPayPropertyProducer;
import cn.caijiajia.payment.service.manage.payconfig.impl.gather.KuaiQianPayPropertyProducer;
import cn.caijiajia.payment.service.manage.payconfig.impl.gather.LianLianPayPropertyProducer;
import cn.caijiajia.payment.util.PayPropertyValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/8/29
 */
@Slf4j
@Service
public class PayChannelConfigGatherImpl implements IPayChannelConfigGather {

    @Autowired
    private PayConfigDataService payConfigDataService;

    @Autowired
    private PayPropertyValidator validator;

    @Override
    public AllInPayProperty safetyAllInPayPropertyByMerchantId(String merchantId) {
        Map<String, PayChannelField> map = payConfigDataService.safetyFieldMapByMerchantId(PayChannelEnum.ALLINPAY, merchantId);
        return validator.requireVerified(new AllInPayPropertyProducer().of(map, merchantId));
    }

    @Override
    public KuaiQianPayProperty safetyKuaiQianPayPropertyByMerchantId(String merchantId) {
        Map<String, PayChannelField> map = payConfigDataService.safetyFieldMapByMerchantId(PayChannelEnum.KUAIQIANPAY, merchantId);
        return validator.requireVerified(new KuaiQianPayPropertyProducer().of(map, merchantId));
    }

    @Override
    public BaoFooPayProperty safetyBaoFooPayPropertyByMerchantId(String merchantId) {
        Map<String, PayChannelField> map = payConfigDataService.safetyFieldMapByMerchantId(PayChannelEnum.BAOFOOPAY, merchantId);
        return validator.requireVerified(new BaoFooPayPropertyProducer().of(map, merchantId));
    }

    @Override
    public BaiduPayProperty safetyBaiduPayPropertyByMerchantId(String merchantId) {
        Map<String, PayChannelField> map = payConfigDataService.safetyFieldMapByMerchantId(PayChannelEnum.BAIDUFULLCARDPAY, merchantId);

        return validator.requireVerified(new BaiduPayPropertyProducer().of(map, merchantId));
    }

    @Override
    public JdPayProperty safetyJdPayPropertyByMerchantId(String merchantId) {
        Map<String, PayChannelField> map = payConfigDataService.safetyFieldMapByMerchantId(PayChannelEnum.JDPAY, merchantId);
        return validator.requireVerified(new JdPayPropertyProducer().of(map, merchantId));
    }

    @Override
    public LianLianPayProperty safetyLianLianPayPropertyByMerchantId(String merchantId) {
        Map<String, PayChannelField> map = payConfigDataService.safetyFieldMapByMerchantId(PayChannelEnum.LIANLIANPAY, merchantId);
        return validator.requireVerified(new LianLianPayPropertyProducer().of(map, merchantId));
    }

    @Override
    public AliPayProperty safetyAliPayPropertyByMerchantId(String merchantId) {
        Map<String, PayChannelField> map = payConfigDataService.safetyFieldMapByMerchantId(PayChannelEnum.ALIPAY, merchantId);
        return validator.requireVerified(new AliPayPropertyProducer().of(map, merchantId));
    }

}
