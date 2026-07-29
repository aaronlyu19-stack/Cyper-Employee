package cn.caijiajia.fundcore.service.fundcore.repay.check.factory;

import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialCheckService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.channel.FundStandOutCommRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.impl.DefaultRepayTrialCheckServiceImpl;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Created by wangzhiwei on 2019/9/6.
 */
@Slf4j
@Component
public class RepayTrialCustomFactory implements ApplicationContextAware {

    @Autowired
    private List<IRepayTrialService> repayTrialServices;

    private final static Map<BankEnum, IRepayTrialService> repayTrialCustomMap = new ConcurrentHashMap<>();

    @Autowired
    private DefaultRepayTrialCheckServiceImpl defaultRepayTrialCheckService;
    @Autowired
    private List<IRepayTrialCheckService> repayTrialCheckServices;

    @Autowired
    private RepayConfigs repayConfigs;

    @Autowired
    private FundStandOutCommRepayTrialService fundStandOutCommRepayTrialService;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        Map<String, IRepayTrialService> services = applicationContext.getBeansOfType(IRepayTrialService.class);
        services.values().forEach(service -> repayTrialCustomMap.putIfAbsent(service.getBank(), service));
    }

    public Integer execute(String stageOrderNo, String bank) {
        IRepayTrialService repayTrialService = ServiceSupportUtils.getAnalysisService(repayTrialServices, BankEnum.valueOf(bank), null);
        IRepayTrialService bankRepayTrialService = repayTrialCustomMap.get(BankEnum.valueOf(bank));
        if (repayTrialService != null || bankRepayTrialService != null) {
            return repayTrialService != null ? repayTrialService.getRepayTrial(stageOrderNo) : bankRepayTrialService.getRepayTrial(stageOrderNo);
        }
        return fundStandOutCommRepayTrialService.getRepayTrial(stageOrderNo);
    }

    public IRepayTrialService findConcreteService(String bank) {
        return ServiceSupportUtils.getAnalysisService(repayTrialServices, BankEnum.valueOf(bank), null);
    }

    public IRepayTrialCheckService findRepayTrialCheckService(String bank) {
        return ServiceSupportUtils.getAnalysisService(repayTrialCheckServices, BankEnum.valueOf(bank), defaultRepayTrialCheckService);
    }
}
