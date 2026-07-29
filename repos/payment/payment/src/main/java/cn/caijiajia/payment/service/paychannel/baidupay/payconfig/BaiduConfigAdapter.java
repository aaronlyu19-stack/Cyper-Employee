package cn.caijiajia.payment.service.paychannel.baidupay.payconfig;

import cn.caijiajia.payment.bo.baidupay.BaiduRequestBo;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.bo.manage.BaiduPayProperty;
import cn.caijiajia.payment.service.configuration.Configs;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-07-05
 */
@Slf4j
@Service
public class BaiduConfigAdapter {

    @Autowired
    private Configs configs;

    @Autowired
    private BaiduConfigGather baiduConfigGather;

    public BaiduRequestBo baiduPayConfigOfMerchantId(String merchantId) {
            BaiduPayProperty property = baiduConfigGather.baiduPayConfigOfMerchantId(merchantId);
            return buildBaiduRequestBo(property);
    }

    private BaiduRequestBo buildBaiduRequestBo(BaiduPayProperty property) {
        BaiduRequestBo baiduRequestBo = new BaiduRequestBo();
        baiduRequestBo.setSignKey(property.getSignKey());
        baiduRequestBo.setMerchantId(property.getMerchantId());
        baiduRequestBo.setTimeout(getTimeout());
        baiduRequestBo.setPayorBankNo(property.getPayorBankNo());
        baiduRequestBo.setPayorBankNoCode(property.getPayorBankNoCode());
        return baiduRequestBo;
    }

    private Integer getTimeout() {
        Integer timeout = null;
        if (configs.getChannelsTimeOutTime() != null) {
            Map<String, Integer> timeMap = configs.getChannelsTimeOutTime();
            timeout = timeMap.get(PayChannelEnum.BAIDUFULLCARDPAY.name());
        }
        return timeout;
    }
}
