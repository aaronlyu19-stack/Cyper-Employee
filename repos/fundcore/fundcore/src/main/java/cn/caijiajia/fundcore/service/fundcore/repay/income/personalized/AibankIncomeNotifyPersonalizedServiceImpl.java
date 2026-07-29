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
 * 百信incomeNotify个性化
 *
 * @author liuchenglong
 * @date 2023/05/09/09:52
 */
@Service
//@SupportBank(BankEnum.AIBANK)
public class AibankIncomeNotifyPersonalizedServiceImpl implements IFundStandardIncomeNotifyPersonalizedService {

    @Autowired
    private IncomeNotifyCommonMethodsService commonMethodsService;

    @Override
    public Boolean isOnlineByChannel(IncomeNotify incomeNotify) {
        return commonMethodsService.isOnlineByChannel(incomeNotify);
    }

}
