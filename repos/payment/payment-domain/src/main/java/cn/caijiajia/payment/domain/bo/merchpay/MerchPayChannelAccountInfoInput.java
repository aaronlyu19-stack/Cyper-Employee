package cn.caijiajia.payment.domain.bo.merchpay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 代付账户余额同步
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MerchPayChannelAccountInfoInput {

    private String bizCode;

}
