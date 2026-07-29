package cn.caijiajia.fundcore.service.fundcore.openacct;

import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 资方开户服务
 *
 * @author 胡彪
 * @date 2020-03-04
 */
@Component
public class OpenAcctServiceFactory {
    @Autowired
    private List<OpenAcctService> openAcctServiceList;

    public OpenAcctService getService(String bank) {
        return ServiceSupportUtils.getAnalysisService(openAcctServiceList, BankEnum.valueOf(bank), null);
    }


}
