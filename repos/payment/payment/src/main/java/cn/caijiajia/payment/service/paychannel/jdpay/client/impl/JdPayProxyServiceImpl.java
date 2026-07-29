package cn.caijiajia.payment.service.paychannel.jdpay.client.impl;

import cn.caijiajia.jdpay.JDPayService;
import cn.caijiajia.payment.service.paychannel.jdpay.client.IJdPayDelegatorService;
import cn.caijiajia.payment.service.paychannel.common.util.PayChannelLegacyUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-07-09
 */
@Service
public class JdPayProxyServiceImpl implements IJdPayDelegatorService {

    @Autowired
    private JDPayService jDPayService;

    @Override
    public Map<String, String> callJDPay(Map<String, String> paramMap, Map<String, String> baseParamMap, Integer timeout) {
        try {
            return jDPayService.callJDPay(paramMap, baseParamMap, timeout);
        } catch (Exception e) {
            throw PayChannelLegacyUtils.flatException(e);
        }
    }

    @Override
    public Map<String, String> query(Map<String, String> paramMap, Map<String, String> baseParamMap) {
        try {
            return jDPayService.query(paramMap, baseParamMap);
        } catch (Exception e) {
            throw PayChannelLegacyUtils.flatException(e);
        }
    }
}
