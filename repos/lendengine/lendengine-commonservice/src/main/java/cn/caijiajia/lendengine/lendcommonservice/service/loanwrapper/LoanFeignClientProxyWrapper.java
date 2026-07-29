package cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper;

import cn.caijiajia.lendengine.common.constant.LELoanProxyMethodSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.loan.common.req.GetItemValueReq;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LoanFeignClientProxyWrapper extends LoanFeignClientProxy {

    @Autowired
    private LcConfigs lcConfigs;

    @Override
    protected boolean getStageOrdersGray(String uid, String orderNo, List<String> businessTypes, String creationSerial, Boolean includePlan, String accountNo, String statuses, Boolean includeCardNo, String channel) {
        if (LEGraySwitchUtil.isSwitchOn(LELoanProxyMethodSwitchCode.GET_STAGE_ORDERS_SWITCH, uid, lcConfigs.getLoanServiceProxySwitch())) {
            return super.getStageOrdersGray(uid, orderNo, businessTypes, creationSerial, includePlan, accountNo, statuses, includeCardNo, channel);
        }
        return false;
    }

    @Override
    protected boolean getOrdersInfoGray(String uid, List<String> businessTypes, List<String> orderNo, List<String> statuses, Boolean includePlan, Boolean queryArchivedData) {
        if (LEGraySwitchUtil.isSwitchOn(LELoanProxyMethodSwitchCode.GET_ORDERS_INFO_SWITCH, uid, lcConfigs.getLoanServiceProxySwitch())) {
            return super.getOrdersInfoGray(uid, businessTypes, orderNo, statuses, includePlan, queryArchivedData);
        }
        return false;
    }

    @Override
    protected boolean getLendItemValuesGray(GetItemValueReq getItemValueReq) {
        if (LEGraySwitchUtil.isSwitchOn(LELoanProxyMethodSwitchCode.GET_LEND_ITEM_VALUES_SWITCH, getItemValueReq.getUid(), lcConfigs.getLoanServiceProxySwitch())) {
            return super.getLendItemValuesGray(getItemValueReq);
        }
        return false;
    }

    @Override
    protected boolean getPlanInfoGray(String orderNo) {
        if (LEGraySwitchUtil.isSwitchOn(LELoanProxyMethodSwitchCode.GET_PLAN_INFO_SWITCH, orderNo, lcConfigs.getLoanServiceProxySwitch())) {
            return super.getPlanInfoGray(orderNo);
        }
        return false;
    }
}
