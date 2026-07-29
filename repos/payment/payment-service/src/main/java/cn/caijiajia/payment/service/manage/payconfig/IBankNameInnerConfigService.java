package cn.caijiajia.payment.service.manage.payconfig;

import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2019-05-28
 */
public interface IBankNameInnerConfigService {

    /**
     * 获取指定开卡行的拆分扣款金额
     */
    Optional<Long> splitDeductAmount(String bankName);
}
