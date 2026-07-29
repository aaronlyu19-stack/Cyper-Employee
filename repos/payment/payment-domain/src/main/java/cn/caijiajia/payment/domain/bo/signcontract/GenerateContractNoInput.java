package cn.caijiajia.payment.domain.bo.signcontract;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GenerateContractNoInput {

    /**
     * 支付渠道
     */
    private PayChannelEnum payChannelEnum;

}
