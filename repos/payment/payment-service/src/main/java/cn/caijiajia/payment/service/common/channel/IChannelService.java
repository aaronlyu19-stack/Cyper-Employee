package cn.caijiajia.payment.service.common.channel;

import cn.caijiajia.payment.domain.bo.common.channel.GetMerchSerialInput;
import cn.caijiajia.payment.domain.bo.common.channel.GetMerchSerialOutput;

/**
 * 渠道个性化服务
 */
public interface IChannelService {

    /**
     * 生成还呗流水号
     *
     * @param getMerchSerialInput
     * @return
     */
    GetMerchSerialOutput getMerchSerial(GetMerchSerialInput getMerchSerialInput);

    /**
     * 生成代付交易还呗流水号
     *
     * @param getMerchSerialInput
     * @return
     */
    GetMerchSerialOutput getMerchPayMerchSerial(GetMerchSerialInput getMerchSerialInput);

    /**
     * 生成代付交易还呗流水号
     *
     * @param getMerchSerialInput
     * @return
     */
    GetMerchSerialOutput getWithdrawMerchSerial(GetMerchSerialInput getMerchSerialInput);

}
