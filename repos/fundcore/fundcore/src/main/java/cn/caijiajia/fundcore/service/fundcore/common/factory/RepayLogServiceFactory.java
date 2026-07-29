package cn.caijiajia.fundcore.service.fundcore.common.factory;

import cn.caijiajia.fundcore.service.configs.StandGraySwitcher;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.FundStandardRepaySuccessServiceImpl;
import cn.caijiajia.fundcore.service.fundcore.common.inter.IRepayLogService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Created by zhanghao on 2019/7/30.
 */
@Component
public class RepayLogServiceFactory implements ApplicationContextAware {

    @Autowired
    private RepayLogService repayLogService;

    @Autowired
    private FundStandardRepaySuccessServiceImpl fundStandardRepaySuccessService;

    @Autowired
    private List<IRepayLogService> repayLogServiceList;
    @Autowired
    private StandGraySwitcher standGraySwitcher;

    private final static Map<String, IRepayLogService> repayLogServiceMap = new ConcurrentHashMap<>();

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        Map<String, IRepayLogService> services = applicationContext.getBeansOfType(IRepayLogService.class);
        services.values().forEach(service -> repayLogServiceMap.putIfAbsent(service.getBank(), service));
    }

    public IRepayLogService findConcreteService(String bank) {
        if (repayLogServiceMap.containsKey(bank)) {
            return repayLogServiceMap.get(bank);
        } else {
            return ServiceSupportUtils.getAnalysisService(repayLogServiceList, BankEnum.valueOf(bank), repayLogService);
        }
    }

    public IRepayLogService findConcreteServiceImpl(String bank, String uid) {
        if (standGraySwitcher.standRepayLogGray(bank, uid)) {
            return fundStandardRepaySuccessService;
        }
        if (repayLogServiceMap.containsKey(bank)) {
            return repayLogServiceMap.get(bank);
        } else {
            return ServiceSupportUtils.getAnalysisService(repayLogServiceList, BankEnum.valueOf(bank), fundStandardRepaySuccessService);
        }
    }
}
