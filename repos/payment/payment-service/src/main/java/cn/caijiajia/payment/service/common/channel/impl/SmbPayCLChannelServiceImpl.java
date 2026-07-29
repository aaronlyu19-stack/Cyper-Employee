package cn.caijiajia.payment.service.common.channel.impl;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.channel.GetMerchSerialInput;
import cn.caijiajia.payment.domain.bo.common.channel.GetMerchSerialOutput;
import cn.caijiajia.payment.service.annotation.SupportChannelService;
import cn.caijiajia.payment.service.common.channel.IChannelService;
import cn.caijiajia.payment.util.BizSerialUtil;
import org.springframework.stereotype.Service;

/**
 * 苏商清分实现
 *
 * @author: wuqingwu
 * @create: 2025/06/09 13:45
 */

@Service
@SupportChannelService(thirdPartyChannel = ThirdPartyChannel.SMBPAYCL, realChannel = ThirdPartyChannel.SMBPAYCL)
public class SmbPayCLChannelServiceImpl implements IChannelService {


    @Override
    public GetMerchSerialOutput getMerchSerial(GetMerchSerialInput getMerchSerialInput) {
        return GetMerchSerialOutput.builder()
                .merchSerial(BizSerialUtil.buildSmbSerial(getMerchSerialInput.getMerchId()))
                .build();
    }

    @Override
    public GetMerchSerialOutput getMerchPayMerchSerial(GetMerchSerialInput getMerchSerialInput) {
        return getMerchSerial(getMerchSerialInput);
    }

    @Override
    public GetMerchSerialOutput getWithdrawMerchSerial(GetMerchSerialInput getMerchSerialInput) {
        return getMerchSerial(getMerchSerialInput);
    }
}
