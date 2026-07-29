package cn.caijiajia.fundcore.service.fundcore.lend.lendentrance;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.stereotype.Component;

/**
 * @author 胡彪
 * @date 2020-03-06
 */
@Component
@SupportBank(value = BankEnum.CCICBANK)
public class DefaultLendEntranceServiceImpl implements LendEntranceService {
    @Override
    public void handle(LendTransBo lendTransBo) {
    }
}
