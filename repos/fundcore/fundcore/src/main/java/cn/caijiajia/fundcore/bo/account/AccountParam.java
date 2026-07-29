package cn.caijiajia.fundcore.bo.account;

import cn.caijiajia.fundcore.domain.Bank2Account;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountParam {
    private Bank2Account bank2Account;
}
