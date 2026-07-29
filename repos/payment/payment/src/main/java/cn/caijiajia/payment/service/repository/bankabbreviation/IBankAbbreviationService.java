package cn.caijiajia.payment.service.repository.bankabbreviation;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;

/**
 * @author liMingLiang
 * @date 2019-01-16
 */
public interface IBankAbbreviationService {

    /**
     * 查询某渠道方的bankCode
     *
     * @param bankName
     * @param payChannel
     * @return
     */
    String queryBankCode(String bankName, CreditCardPayChannel payChannel);
}
