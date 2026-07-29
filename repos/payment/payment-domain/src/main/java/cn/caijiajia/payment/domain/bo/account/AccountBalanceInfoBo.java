package cn.caijiajia.payment.domain.bo.account;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountBalanceInfoBo {

    /**
     * 银行交易日期
     */
    private Date bankTransactionDate;

    /**
     * 账户余额，单位：分
     */
    private long accountBalance;

    /**
     * 可用余额，单位：分
     */
    private long availableBalance;

    /**
     * 冻结余额，单位：分
     */
    private long frozenBalance;

}
