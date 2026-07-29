package cn.caijiajia.payment.domain.bo.account;

import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.common.enums.CurrencyEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountInfoBo {

    /**
     * 账户号
     */
    private String accountNo;

    /**
     * 账户名称
     */
    private String accountName;

    private AccountTypeV2Enum accountTypeV2Enum;

    /**
     * 账户开户行编码
     */
    private String bankType;

    /**
     * 币种
     */
    private CurrencyEnum currency;
    /**
     * 账户id
     */
    private String accountId;
}
