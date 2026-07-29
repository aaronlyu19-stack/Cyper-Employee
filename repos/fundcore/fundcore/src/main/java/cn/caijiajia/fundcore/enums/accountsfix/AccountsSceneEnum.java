package cn.caijiajia.fundcore.enums.accountsfix;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
public enum AccountsSceneEnum {

    WRITE_OFF ("冲销"),
    RE_INCOME ("重入账"),
    ADJUST_PAYMENT_2_FUND_INCOME("调整 PAYMENT转资方扣款"),

    ;

    private String desc;
}
