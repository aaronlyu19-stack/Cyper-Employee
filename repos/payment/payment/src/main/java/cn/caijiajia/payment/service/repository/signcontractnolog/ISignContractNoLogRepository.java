package cn.caijiajia.payment.service.repository.signcontractnolog;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;

/**
 * @author liMingLiang
 * @date 2019-05-30
 */
public interface ISignContractNoLogRepository {

    /**
     * 判断指定用户及卡，在指定渠道下，是否已协议验卡成功
     */
    boolean paymentTransSignContractSuccessful(String uid, String cardNo, ThirdPartyChannel channel);

}
