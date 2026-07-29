package cn.caijiajia.payment.service.repository.channelregister;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import cn.caijiajia.payment.service.repository.channelregister.bo.ChannelRegisterInfo;

import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2019-01-15
 */
public interface IChannelRegisterRepository {

    /**
     * 安全获取支付渠道用户Id，返回一定有值
     */
    String safetyChannelUserIdByRegisterSuccessful(String uid, CreditCardPayChannel channel);

    /**
     * 获取注册成功的信息，支付渠道用户Id一定有值
     */
    Optional<ChannelRegisterInfo> getRegisterSuccessfulInfo(String uid, CreditCardPayChannel channel);

    /**
     * 更新注册信息，无记录则会自动插入新的记录
     */
    void updateRegisterInfo(ChannelRegisterInfo info);
}
