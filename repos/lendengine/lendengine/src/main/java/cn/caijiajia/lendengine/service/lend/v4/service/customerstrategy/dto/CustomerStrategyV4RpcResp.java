package cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto;

import cn.caijiajia.campaignloan.common.resp.CommonResp;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.ServiceFuseInfo;
import lombok.Data;

/**
 * @author limingliang
 */
@Data
public class CustomerStrategyV4RpcResp {

    /**
     * RPC 响应
     */
    private CommonResp commonResp;

    /**
     * 熔断信息
     */
    private ServiceFuseInfo serviceFuseInfo;
}
