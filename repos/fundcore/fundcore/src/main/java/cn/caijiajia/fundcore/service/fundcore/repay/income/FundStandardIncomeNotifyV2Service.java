package cn.caijiajia.fundcore.service.fundcore.repay.income;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.CommStandIncomeNotifyHandler;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.helper.StandIncomeChecker;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @desc ：标准 入账服务类
 * @auth ：majc
 * @date ：2023/9/15
 **/
@Service
@Slf4j
public class FundStandardIncomeNotifyV2Service implements IncomeNotifyService {

    @Resource
    private CommStandIncomeNotifyHandler commStandIncomeNotifyHandler;
    @Autowired
    private StandIncomeChecker standIncomeChecker;


    @Override
    public void incomeNotify(IncomeNotify incomeNotify) {
        commStandIncomeNotifyHandler.incomeNotify(incomeNotify);
    }


    public boolean support(IncomeNotify incomeNotify) {
        return standIncomeChecker.support(incomeNotify);
    }
}
