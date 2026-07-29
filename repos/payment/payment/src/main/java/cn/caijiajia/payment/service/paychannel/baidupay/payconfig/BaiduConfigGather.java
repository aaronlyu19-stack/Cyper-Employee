package cn.caijiajia.payment.service.paychannel.baidupay.payconfig;

import cn.caijiajia.payment.domain.bo.manage.BaiduPayProperty;
import cn.caijiajia.payment.service.manage.payconfig.IPayChannelConfigGather;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2019-07-05
 */
@Service
public class BaiduConfigGather {

    @Autowired
    private IPayChannelConfigGather payChannelConfigGather;

    BaiduPayProperty baiduPayConfigOfMerchantId(String merchantId) {
        Args.notBlank(merchantId, "merchantId 不能为空");

        return payChannelConfigGather.safetyBaiduPayPropertyByMerchantId(merchantId);
    }
}
