package cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper;

import cn.caijiajia.lendengine.common.constant.LELoanProxyMethodSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.loan.proxy.LoanCustomerFeignClientProxy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class LoanCustomerClientProxyWrapper extends LoanCustomerFeignClientProxy {

    @Autowired
    private LcConfigs lcConfigs;

    @Override
    protected boolean getCustomerByUidGray(String uid) {
        if (LEGraySwitchUtil.isSwitchOn(LELoanProxyMethodSwitchCode.GET_CUSTOMER_BY_UID_SWITCH, uid, lcConfigs.getLoanServiceProxySwitch())) {
            return super.getCustomerByUidGray(uid);
        }
        return false;
    }

}
