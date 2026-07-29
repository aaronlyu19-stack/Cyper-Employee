package cn.caijiajia.fundcore.service.fundcore.repay.preRepay.factory;

import cn.caijiajia.fundcore.service.fundcore.repay.preRepay.IPreRepayApplyCustomService;
import cn.caijiajia.fundcore.service.fundcore.repay.preRepay.imp.DefaultPreRepayApplyService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 还款申请前置工厂类
 * @author machi
 */
@Component
public class PreRepayApplyCustomFactory {

    @Autowired
    private List<IPreRepayApplyCustomService> preRepayApplyCustomServiceList;

    @Autowired
    private DefaultPreRepayApplyService defaultPreRepayApplyService;

    public IPreRepayApplyCustomService findPreRepayApplyService(String bank){

        return ServiceSupportUtils.getAnalysisService(preRepayApplyCustomServiceList, BankEnum.valueOf(bank), defaultPreRepayApplyService);

    }
}
