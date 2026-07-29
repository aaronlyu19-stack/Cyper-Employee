package cn.caijiajia.channelcoreapi.integration.vip.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.convertor.EquityMapping;
import cn.caijiajia.channelcoreapi.domain.contract.ContractInfoBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquityInfoBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquityOrderInfoBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquityUserUrlInfoBO;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.vip.IVipShipDelegator;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.caijiajia.vipship.common.bo.EquityTyingSchemeBo;
import cn.caijiajia.vipship.common.operate.product.ProductProtocolInfo;
import cn.caijiajia.vipship.common.req.ApiTyingEntryReq;
import cn.caijiajia.vipship.common.req.VipTyingEntryReq;
import cn.caijiajia.vipship.common.resp.EquityOrderQueryResp;
import cn.caijiajia.vipship.feignclient.ApiTyingFeignClient;
import cn.caijiajia.vipship.feignclient.VipEquityCardOrderFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 调用VipShip应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@Component
public class HbVipShipDelegator extends BaseHbDelegator implements IVipShipDelegator {
    @Autowired
    private VipEquityCardOrderFeignClient vipEquityCardOrderFeignClient;

    @Autowired
    private ApiTyingFeignClient apiTyingFeignClient;

    @Override
    protected String callError() {
        return CallError.CALL_APPLY_CENTER_ERROR.getMsg();
    }


    @Override
    public EquityInfoBO getEquityInfo(String channel, String uid, Integer amount) {
        return super.apply(() -> {
            final ApiTyingEntryReq applyReq = EquityMapping.INSTANCE.toVipTyingEntryReq(channel, uid, amount);
            EquityTyingSchemeBo tyingEntry = apiTyingFeignClient.getTyingEntry(applyReq);
            return EquityMapping.INSTANCE.convertEquityInfoBO(tyingEntry);
        });
    }

    @Override
    public EquityOrderInfoBO getEquityOrderInfo(String equityOrderNo) {
        return super.apply(() -> {
            EquityOrderQueryResp equityOrderInfo = vipEquityCardOrderFeignClient.getEquityOrderInfo(equityOrderNo);
            return EquityMapping.INSTANCE.convertEquityOrderInfo(equityOrderInfo);
        });
    }

    @Override
    public List<ContractInfoBO> getEquityContractList(String channel, Integer amount, String uid) {
        return super.apply(() -> {
            ApiTyingEntryReq vipTyingEntryReq = new ApiTyingEntryReq();
            vipTyingEntryReq.setChannel(channel);
            vipTyingEntryReq.setLoanAmount(amount);
            vipTyingEntryReq.setUid(uid);
            List<ProductProtocolInfo> protocolInfo = apiTyingFeignClient.getProtocolInfo(vipTyingEntryReq);
            if (CollectionUtil.isNotEmpty(protocolInfo)) {
                return protocolInfo.stream().map(EquityMapping.INSTANCE::convertContractInfoBO).collect(Collectors.toList());
            }
            return Collections.emptyList();
        });
    }

    @Override
    public String getEquityUseUrl(EquityUserUrlInfoBO equityUserUrlInfoBO) {
        return super.apply(() -> vipEquityCardOrderFeignClient.getEquityUseUrl(equityUserUrlInfoBO.getEquityOrderNo(), equityUserUrlInfoBO.getEquityCode()));
    }
}
