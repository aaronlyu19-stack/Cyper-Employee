package cn.caijiajia.payment.domain.bo.common.context;

import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.domain.dto.account.AccountDo;
import lombok.*;

/**
 * 账户提现上下文
 *
 * @author: wuqingwu
 * @create: 2025/05/21 17:28
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountWithdrawContext {

    private String bizSerial;
    private String accountId;
    private AccountDo accountDo;
    private Integer availableAmount;
    private PaymentTransInfo paymentTransInfo;

}
