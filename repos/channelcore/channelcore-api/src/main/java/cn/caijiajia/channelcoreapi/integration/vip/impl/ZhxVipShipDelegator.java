package cn.caijiajia.channelcoreapi.integration.vip.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.domain.contract.ContractInfoBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquityInfoBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquityOrderInfoBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquityUserUrlInfoBO;
import cn.caijiajia.channelcoreapi.integration.BaseZhxDelegator;
import cn.caijiajia.channelcoreapi.integration.vip.IVipShipDelegator;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * <pre>
 * 调用VipShip应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@Component
public class ZhxVipShipDelegator extends BaseZhxDelegator implements IVipShipDelegator {


    @Override
    protected String callError() {
        return CallError.CALL_APPLY_CENTER_ERROR.getMsg();
    }

    @Override
    public EquityInfoBO getEquityInfo(String channel, String uid, Integer amount) {
        return null;
    }

    @Override
    public EquityOrderInfoBO getEquityOrderInfo(String equityOrderNo) {
        return null;
    }

    @Override
    public List<ContractInfoBO> getEquityContractList(String channel, Integer amount, String uid) {
        return Collections.emptyList();
    }

    @Override
    public String getEquityUseUrl(EquityUserUrlInfoBO equityUserUrlInfoBO) {
        return null;
    }
}
