package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GetContractInfoInput {

    private String bizCode;

    private PayChannelEnum payChannelEnum;

}
