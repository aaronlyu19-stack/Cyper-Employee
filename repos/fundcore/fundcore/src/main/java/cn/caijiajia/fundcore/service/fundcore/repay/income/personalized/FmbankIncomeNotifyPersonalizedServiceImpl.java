package cn.caijiajia.fundcore.service.fundcore.repay.income.personalized;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.income.IncomeNotifyCommonMethodsService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created by huangshimin on 2022-11-21.
 */
@Service
@SupportBank(value = BankEnum.FMBANK,supportBanks = {BankEnum.FMXWDBANK})
public class FmbankIncomeNotifyPersonalizedServiceImpl implements IFundStandardIncomeNotifyPersonalizedService {


    @Autowired
    private IncomeNotifyCommonMethodsService commonMethodsService;


    @Override
    public Boolean isOnlineByChannel(IncomeNotify incomeNotify) {
        return commonMethodsService.isOnlineByChannel(incomeNotify);
    }
}
