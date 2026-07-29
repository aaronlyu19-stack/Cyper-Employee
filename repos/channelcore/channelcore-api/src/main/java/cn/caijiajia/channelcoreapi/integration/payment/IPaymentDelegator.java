package cn.caijiajia.channelcoreapi.integration.payment;

import cn.caijiajia.channelcoreapi.domain.payment.PaymentContractBO;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

import java.util.List;

/**
 * <pre>
 * 调用Payment应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
public interface IPaymentDelegator extends IDelegator {

    /**
     * 查询银行卡已签约列表
     *
     * @param uid    用户id
     * @param cardNo 卡号
     * @return 已签约列表
     */
    List<PaymentContractBO> querySignContractInfo(String uid, String cardNo);
}
