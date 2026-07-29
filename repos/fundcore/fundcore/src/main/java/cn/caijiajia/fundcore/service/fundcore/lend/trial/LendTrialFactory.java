package cn.caijiajia.fundcore.service.fundcore.lend.trial;

import cn.caijiajia.fundcore.service.fundcore.lend.trial.impl.CommonLendTrialService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 资方还款试算工厂类
 *
 * @Author wangjingyuan
 * @Date 2019-04-09 17:44
 * @Version 1.0
 **/
@Slf4j
@Component
public class LendTrialFactory {

    @Autowired
    private List<ILendTrialService> lendTrialServices;
    @Autowired
    private CommonLendTrialService commonLendTrialService;

    /**
     * 通过Spring上下文查找合适的bean
     *
     * @param bank 资方
     * @return 资方还款试算bean
     */
    public ILendTrialService getService(String bank) {
        return ServiceSupportUtils.getAnalysisService(lendTrialServices, BankEnum.valueOf(bank), commonLendTrialService);

    }

}
