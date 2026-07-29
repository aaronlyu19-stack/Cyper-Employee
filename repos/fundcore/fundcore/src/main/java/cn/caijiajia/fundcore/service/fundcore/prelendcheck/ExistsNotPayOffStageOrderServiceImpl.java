package cn.caijiajia.fundcore.service.fundcore.prelendcheck;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.lendcheck.CheckResult;
import cn.caijiajia.fundcore.service.fundcore.FundCoreService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 判断是否存在未还清的订单，或者审核中的订单，如果有，则直接返回借款失败
 */
@Component
@SupportBank(value = BankEnum.BILIBAO)
public class ExistsNotPayOffStageOrderServiceImpl implements PreLendCheckService{

    @Autowired
    private FundCoreService fundCoreService;

    @Override
    public CheckResult check(LendTransBo lendTransBo) {
        if (fundCoreService.getUncleared(lendTransBo.getUid(),lendTransBo.getStageOrderNo(), CreditStatusEnum.SUCCESS)) {
            return CheckResult.builder().result(false).msg("存在在借订单").build();
        }
        return CheckResult.builder().result(true).msg(SUCCESS).build();
    }
}
