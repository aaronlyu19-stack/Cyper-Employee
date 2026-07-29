package cn.caijiajia.feecalculator.service.repaytrial;

import cn.caijiajia.feecalculator.common.constant.IncomeTypeEnum;
import cn.caijiajia.feecalculator.service.repaytrial.impl.IncomeTrialByAmountServiceImpl;
import cn.caijiajia.feecalculator.service.repaytrial.impl.IncomeTrialServiceImpl;
import cn.caijiajia.feecalculator.service.repaytrial.impl.SyncWithBankIncomeTrialServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author zhangxin
 * @date 2020-05-08 14:31
 */
@Service
public class IncomeTrialMethodFactory {

    @Autowired
    private SyncWithBankIncomeTrialServiceImpl syncWithBankIncomeTrialService;

    @Autowired
    private IncomeTrialServiceImpl incomeTrialService;

    @Autowired
    private IncomeTrialByAmountServiceImpl incomeTrialByAmountService;

    public IncomeTrialService getIncomeTrialService(IncomeTypeEnum incomeTypeEnum) {
        if (incomeTypeEnum == null) {
            return incomeTrialService;
        }

        switch (incomeTypeEnum) {
            case CALCULATE_SELF:
                return incomeTrialService;
            case SYNC_WITH_BANK:
                return syncWithBankIncomeTrialService;
            case CALCULATE_BY_AMOUNT:
                return incomeTrialByAmountService;
            default:
                return incomeTrialService;
        }

    }
}
