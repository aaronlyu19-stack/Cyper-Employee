package cn.caijiajia.channelcoreapi.integration.vip;

import cn.caijiajia.channelcoreapi.domain.contract.ContractInfoBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquityInfoBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquityOrderInfoBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquityUserUrlInfoBO;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

import java.util.List;

/**
 * <pre>
 * VIP接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/6
 */
public interface IVipShipDelegator extends IDelegator {

    EquityInfoBO getEquityInfo(String channel, String uid, Integer amount);

    EquityOrderInfoBO getEquityOrderInfo(String equityOrderNo);

    List<ContractInfoBO> getEquityContractList(String channel, Integer amount, String uid);

    String getEquityUseUrl(EquityUserUrlInfoBO equityUserUrlInfoBO);
}
