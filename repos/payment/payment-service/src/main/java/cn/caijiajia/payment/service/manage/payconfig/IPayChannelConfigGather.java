package cn.caijiajia.payment.service.manage.payconfig;


import cn.caijiajia.payment.domain.bo.manage.AliPayProperty;
import cn.caijiajia.payment.domain.bo.manage.AllInPayProperty;
import cn.caijiajia.payment.domain.bo.manage.BaiduPayProperty;
import cn.caijiajia.payment.domain.bo.manage.BaoFooPayProperty;
import cn.caijiajia.payment.domain.bo.manage.JdPayProperty;
import cn.caijiajia.payment.domain.bo.manage.KuaiQianPayProperty;
import cn.caijiajia.payment.domain.bo.manage.LianLianPayProperty;

/**
 * @author liMingLiang
 * @date 2019-06-19
 */
public interface IPayChannelConfigGather {

    AllInPayProperty safetyAllInPayPropertyByMerchantId(String merchantId);

    KuaiQianPayProperty safetyKuaiQianPayPropertyByMerchantId(String merchantId);

    BaoFooPayProperty safetyBaoFooPayPropertyByMerchantId(String merchantId);

    BaiduPayProperty safetyBaiduPayPropertyByMerchantId(String merchantId);

    JdPayProperty safetyJdPayPropertyByMerchantId(String merchantId);

    LianLianPayProperty safetyLianLianPayPropertyByMerchantId(String merchantId);

    AliPayProperty safetyAliPayPropertyByMerchantId(String merchantId);

}
