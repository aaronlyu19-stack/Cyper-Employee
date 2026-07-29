package cn.caijiajia.payment.domain.bo.userpay;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 代扣渠道路由出参
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserPayChannelRouterOutput {

    /**
     * 可用渠道列表
     */
    private List<ThirdPartyChannel> thirdPartyChannelList;

    /**
     * 费率，key：渠道编码，value：费率
     */
    private Map<String, BigDecimal> channelCostMap;

}
