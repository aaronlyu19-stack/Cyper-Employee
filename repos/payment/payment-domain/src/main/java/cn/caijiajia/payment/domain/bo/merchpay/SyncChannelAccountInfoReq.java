package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 同步账户余额请求
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SyncChannelAccountInfoReq {

    /**
     * 支付渠道
     */
    @NotNull(message = "thirdPartyChannel 渠道不能为空")
    private List<ThirdPartyChannel> thirdPartyChannelList;

}
