package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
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
public class MerchPaySyncChannelAccountInfoInput {

    private ThirdPartyChannel thirdPartyChannel;

}
