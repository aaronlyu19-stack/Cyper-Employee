package cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper;

import cn.caijiajia.lendengine.common.constant.LELoanProxyMethodSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.loan.common.req.OrderCountReq;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author zengxiaojie
 */
@Component
public class LoanOrderFeignClientProxyWrapper extends LoanOrderFeignClientProxy {

    @Autowired
    private LcConfigs lcConfigs;

    @Override
    protected boolean getOrdersCountGray(OrderCountReq orderCountForm) {
        if (LEGraySwitchUtil.isSwitchOn(LELoanProxyMethodSwitchCode.GET_ORDERS_COUNT_SWITCH, orderCountForm.getUid(), lcConfigs.getLoanServiceProxySwitch())) {
            return super.getOrdersCountGray(orderCountForm);
        }
        return false;
    }

    @Override
    protected boolean getLendInputParamsGray(String uid) {
        if (LEGraySwitchUtil.isSwitchOn(LELoanProxyMethodSwitchCode.GET_LEND_INPUT_PARAMS_SWITCH, uid, lcConfigs.getLoanServiceProxySwitch())) {
            return super.getLendInputParamsGray(uid);
        }
        return false;
    }

    @Override
    protected boolean getStageOrderGray(String orderNo) {
        if (LEGraySwitchUtil.isSwitchOn(LELoanProxyMethodSwitchCode.GET_STAGE_ORDER_BY_ORDER_NO_SWITCH, orderNo, lcConfigs.getLoanServiceProxySwitch())) {
            return super.getStageOrderGray(orderNo);
        }
        return false;
    }

    @Override
    protected boolean getStageOrderGray(String orderNo, String uid) {
        if (LEGraySwitchUtil.isSwitchOn(LELoanProxyMethodSwitchCode.GET_STAGE_ORDER_BY_UID_AND_ORDER_NO_SWITCH, orderNo, lcConfigs.getLoanServiceProxySwitch())) {
            return super.getStageOrderGray(orderNo, uid);
        }
        return false;
    }

    @Override
    protected boolean getStagePlansGray(String orderNo) {
        if (LEGraySwitchUtil.isSwitchOn(LELoanProxyMethodSwitchCode.GET_STAGE_PLANS_SWITCH, orderNo, lcConfigs.getLoanServiceProxySwitch())) {
            return super.getStagePlansGray(orderNo);
        }
        return false;
    }
}
