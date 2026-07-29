package cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper;

import cn.caijiajia.lendengine.common.constant.LELoanProxyMethodSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.loan.common.req.account.AccountQueryReq;
import cn.caijiajia.loan.proxy.LoanAccountFeignClientProxy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class LoanAccountFeignClientProxyWrapper extends LoanAccountFeignClientProxy {

    @Autowired
    private LcConfigs lcConfigs;

    @Override
    protected boolean queryAccountsGray(AccountQueryReq form) {
        if (LEGraySwitchUtil.isSwitchOn(LELoanProxyMethodSwitchCode.QUERY_ACCOUNTS_SWITCH, form.getUid(), lcConfigs.getLoanServiceProxySwitch())) {
            return super.queryAccountsGray(form);
        }
        return false;
    }

}
