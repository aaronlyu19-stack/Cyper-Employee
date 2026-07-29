package cn.caijiajia.fundcore.bo.account;

import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.domain.Bank2Account;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PreAccountResult extends CommonResult {
    private Bank2Account bank2Account;
}
