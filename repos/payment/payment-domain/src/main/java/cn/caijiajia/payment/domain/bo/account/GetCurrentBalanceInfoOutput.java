package cn.caijiajia.payment.domain.bo.account;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GetCurrentBalanceInfoOutput {
    /**
     * 账户信息
     */
    private AccountInfoBo accountInfoBo;

    /**
     * 余额信息
     */
    private AccountBalanceInfoBo accountBalanceInfoBo;
}
